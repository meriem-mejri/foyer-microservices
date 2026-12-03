"""Exécuter les cinq scénarios dans des conteneurs dédiés et produire un rapport HTML."""
import argparse
import html
import json
import os
from pathlib import Path
import shutil
import socket
import subprocess
import threading
import time
from contextlib import ExitStack
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
from uuid import UUID

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
COMPOSE = ["docker", "compose", "-p", "foyer-resilience-demo", "-f", str(HERE / "compose.yml")]
LOG = HERE / "reservation.log"
BODY = {"idChambre": 1, "anneeUniversitaire": 2099, "idsEtudiants": [1]}


def request(url, payload=None):
    data = None if payload is None else json.dumps(payload).encode()
    req = Request(url, data, {"Content-Type": "application/json"})
    try:
        with urlopen(req, timeout=30) as response:
            return read_response(response)
    except HTTPError as error:
        with error:
            return read_response(error)


def read_response(response):
    body = response.read()
    if not body.strip():
        return response.status, None, response.headers.get("Location")
    try:
        payload = json.loads(body)
    except ValueError as error:
        raise ValueError(f"HTTP {response.status} : réponse non JSON sur {response.url}") from error
    return response.status, payload, response.headers.get("Location")


def wait_for(check, seconds=100):
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        try:
            result = check()
            if result:
                return result
        except (URLError, TimeoutError, OSError):
            pass
        time.sleep(1)
    raise RuntimeError("Le résultat attendu n’a pas été obtenu avant le délai.")


class Dependency(BaseHTTPRequestHandler):
    mode = "valid"
    calls = 0

    def log_message(self, *_args):
        pass

    def do_GET(self):
        field = "idChambre" if self.path.startswith("/chambres/") else "idEtudiant"
        is_student = field == "idEtudiant"
        mode = type(self).mode if is_student else "valid"
        if is_student:
            type(self).calls += 1
        if mode == "slow":
            time.sleep(6)
        identifier = int(self.path.rsplit("/", 1)[-1])
        body = json.dumps({field: identifier + (mode == "incorrect")}).encode()
        self.send_response(503 if mode == "unavailable" else 200)
        self.send_header("Content-Type", "application/json")
        self.end_headers()
        try:
            self.wfile.write(body)
        except OSError:
            pass  # Le client a déjà atteint son délai de lecture.


def compose(*args, check=True):
    return subprocess.run(COMPOSE + list(args), cwd=ROOT, check=check)


def stop_process(process):
    if process.poll() is not None:
        return
    if os.name == "nt":
        subprocess.run(["taskkill", "/PID", str(process.pid), "/T", "/F"],
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    else:
        import signal
        os.killpg(process.pid, signal.SIGTERM)
    process.wait(timeout=15)


def start_app(stack, dependency_port, closed_port):
    env = os.environ.copy()
    env.update({
        "SPRING_CONFIG_IMPORT": "configserver:http://127.0.0.1:8888",
        "SERVER_PORT": "0",
        "SERVER_ADDRESS": "127.0.0.1",
        "EUREKA_CLIENT_ENABLED": "false",
        "AXON_SERVER_SERVERS": "127.0.0.1:18124",
        "RESERVATION_DB_USER": "demo",
        "RESERVATION_DB_PASSWORD": "demo-local",
        "SPRING_DATASOURCE_URL": "jdbc:mysql://127.0.0.1:13316/reservation_db?connectTimeout=1000&socketTimeout=2000",
        "SPRING_DATASOURCE_HIKARI_CONNECTION_TIMEOUT": "1500",
        "SPRING_APPLICATION_JSON": json.dumps({"spring": {"cloud": {"openfeign": {"client": {"config": {
            "hebergement-service": {"url": f"http://127.0.0.1:{dependency_port}"},
            "etudiant-service": {"url": f"http://127.0.0.1:{closed_port or dependency_port}"},
        }}}}}}),
    })
    executable = shutil.which("mvn.cmd" if os.name == "nt" else "mvn")
    if not executable:
        raise RuntimeError("Maven est introuvable.")
    log = stack.enter_context(LOG.open("w", encoding="utf-8"))
    process = subprocess.Popen([executable, "-B", "-pl", "reservation-service", "spring-boot:run"],
                               cwd=ROOT, env=env, stdout=log, stderr=subprocess.STDOUT,
                               start_new_session=os.name != "nt")
    stack.callback(stop_process, process)

    def ready():
        import re
        output = LOG.read_text(encoding="utf-8", errors="replace")
        if process.poll() is not None:
            raise RuntimeError(f"Démarrage de Réservations échoué. Voir {LOG}")
        port = re.search(r"Tomcat started on port\(s\): (\d+)", output)
        if port and "Started ReservationApplication" in output:
            return f"http://127.0.0.1:{port[1]}/reservations"
        return None

    url = wait_for(ready)
    wait_for(lambda: request(url)[0] == 200)
    return url


def verify_fault(url, mode, expected):
    Dependency.mode = mode
    calls_before = Dependency.calls
    before = request(url)[1]
    status, result, _ = request(url, BODY)
    after = request(url)[1]
    calls = Dependency.calls - calls_before
    valid = status == expected and before == after
    if mode in {"slow", "unavailable"}:
        valid = valid and calls == 4
    if mode == "incorrect":
        valid = valid and calls == 1
    return valid, f"HTTP {status} · {calls} appel(s) reçu(s) · {result.get('message', '')}"


def verify_database(url):
    Dependency.mode = "valid"
    before = request(url)[1]
    try:
        compose("stop", "mysql")
        read_status, _, _ = request(url)
        write_status, _, location = request(url, BODY)
    finally:
        compose("start", "mysql")

    def read_reservations():
        status, payload, _ = request(url)
        return (payload,) if status == 200 else None

    (recovered,) = wait_for(read_reservations)
    if read_status != 503:
        return False, f"Pendant la panne : GET {read_status}, attendu 503."
    if write_status == 503:
        if recovered != before:
            return False, "POST 503 pendant la panne, mais la liste a changé après la reprise."
        retry_status, reservation, retry_location = request(url, BODY)
        if retry_status == 202 and retry_location:
            reservation = wait_for_projection(url, retry_location)
        elif retry_status != 201:
            return False, f"Nouveau POST après rétablissement : HTTP {retry_status}."
        detail = f"POST 503 pendant la panne · nouveau POST {retry_status} après rétablissement"
    elif write_status == 202 and location:
        reservation = wait_for_projection(url, location)
        detail = "POST 202 pendant la panne · événement projeté après rétablissement"
    else:
        return False, f"Pendant la panne : POST {write_status}, attendu 503 ou 202 avec suivi."

    after = request(url)[1]
    identifier = reservation["idReservation"]
    matching = sum(row["idReservation"] == identifier for row in after)
    return matching == 1 and len(after) == len(before) + 1, (
        f"GET 503 puis 200 · {detail} · réservation {identifier} projetée une fois")


def wait_for_projection(url, location):
    aggregate = UUID(location.rsplit("/", 1)[-1])

    def projected():
        status, payload, _ = request(f"{url}/projection/{aggregate}")
        return payload if status == 200 else None

    return wait_for(projected)


def save_report(rows):
    rendered = "".join(
        f"<tr><th scope='row'>{html.escape(name)}</th><td>{html.escape(expected)}</td>"
        f"<td>{html.escape(observed)}</td><td>{seconds:.1f} s</td>"
        f"<td class={'ok' if passed else 'fail'}>{'Réussi' if passed else 'Échoué'}</td></tr>"
        for name, expected, observed, seconds, passed in rows
    )
    path = HERE / "rapport.html"
    path.write_text(f"""<!doctype html><html lang="fr"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1"><title>Tests de résilience</title>
<style>
body{{font:16px system-ui;color:#172a3a;background:#f2f6f8;margin:0}}
main{{max-width:1100px;margin:3rem auto;padding:0 1rem}}
table{{width:100%;border-collapse:collapse;background:white}}
th,td{{padding:1rem;text-align:left;border-bottom:1px solid #dae4ea}}
thead{{background:#193849;color:white}} .ok{{color:#08734f;font-weight:700}}
.fail{{color:#a12626;font-weight:700}} .scroll{{overflow:auto}}
</style><main><h1>Tests de résilience du foyer</h1>
<p>{sum(row[-1] for row in rows)} / {len(rows)} scénarios réussis</p>
<div class="scroll"><table><thead><tr><th>Scénario</th><th>Attendu</th><th>Observé</th>
<th>Durée</th><th>Verdict</th></tr></thead><tbody>{rendered}</tbody></table></div></main></html>""",
                    encoding="utf-8")
    return path


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--scenario", choices=("tous", "mysql", "reponse", "indisponibilite", "latence", "reseau"),
                        default="tous", help="Choisir une seule panne à rejouer (par défaut, toutes).")
    selection = parser.parse_args().scenario
    rows = []
    with ExitStack() as stack:
        stack.callback(compose, "stop", check=False)
        compose("up", "-d")
        wait_for(lambda: request("http://127.0.0.1:18024/actuator/health")[0] == 200)
        wait_for(lambda: subprocess.run(COMPOSE + ["exec", "-T", "mysql", "mysqladmin",
                                                   "ping", "-h", "127.0.0.1", "--silent"],
                                        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL).returncode == 0)
        dependency = ThreadingHTTPServer(("127.0.0.1", 0), Dependency)
        threading.Thread(target=dependency.serve_forever, daemon=True).start()
        stack.callback(dependency.server_close)
        stack.callback(dependency.shutdown)
        closed = stack.enter_context(socket.socket())
        closed.bind(("127.0.0.1", 0))  # Réserver un port qui refuse les connexions.
        if selection in {"tous", "mysql"}:
            with ExitStack() as runtime:
                url = start_app(runtime, dependency.server_port, None)
                run_scenario(rows, "MySQL inaccessible", "GET 503 puis 200, puis vérifier une projection unique",
                             lambda: verify_database(url))

        feign_scenarios = [
            ("reponse", "Réponse incorrecte", "HTTP 502 sans création", "incorrect", 502),
            ("indisponibilite", "Service indisponible", "HTTP 503 et trois relances", "unavailable", 503),
            ("latence", "Réponse lente (6 s)", "HTTP 503 et trois relances", "slow", 503),
        ]
        selected = [scenario for scenario in feign_scenarios if selection in {"tous", scenario[0]}]
        if selected:
            with ExitStack() as runtime:
                url = start_app(runtime, dependency.server_port, None)
                for _, name, expected, mode, status in selected:
                    run_scenario(rows, name, expected, lambda: verify_fault(url, mode, status))

        if selection in {"tous", "reseau"}:
            with ExitStack() as runtime:
                url = start_app(runtime, dependency.server_port, closed.getsockname()[1])
                run_scenario(rows, "Erreur réseau", "HTTP 503 sans création",
                             lambda: verify_fault(url, "valid", 503))
    print(f"Rapport : {save_report(rows)}")
    return 0 if all(row[-1] for row in rows) else 1


def run_scenario(rows, name, expected, scenario):
    start = time.monotonic()
    try:
        passed, observed = scenario()
    except (RuntimeError, OSError, ValueError) as error:
        passed, observed = False, str(error)
    rows.append((name, expected, observed, time.monotonic() - start, passed))
    print(f"{name}: {'OK' if passed else 'ÉCHEC'} — {observed}", flush=True)
    save_report(rows)


if __name__ == "__main__":
    raise SystemExit(main())
