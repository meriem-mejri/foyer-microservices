import { element, request, feedback, showEmpty, selectOptions } from "./interface-api.js";

const editor = element("editor");
const rows = element("rows");
const banner = element("feedback");
const pending = element("pending");
let students = [];
let rooms = [];
let reservations = [];
let loaded = false;

function studentName(id) {
  const student = students.find((item) => item.idEtudiant === id);
  return student ? `${student.prenomEtudiant} ${student.nomEtudiant}` : `Étudiant #${id}`;
}

function roomName(id) {
  const room = rooms.find((item) => item.idChambre === id);
  return room ? `Chambre ${room.numeroChambre} · ${room.typeChambre.toLowerCase()} · Bloc #${room.idBloc}` : `Chambre #${id}`;
}

function render() {
  const search = element("search").value.trim().toLowerCase();
  const year = element("year").value;
  const visible = reservations.filter((row) =>
    (!year || String(row.anneeUniversitaire) === year) &&
    [`#${row.idReservation}`, roomName(row.idChambre), ...row.idsEtudiants.map(studentName)].join(" ").toLowerCase().includes(search));
  rows.replaceChildren();
  for (const reservation of visible) {
    const tr = rows.insertRow();
    for (const value of [`#${reservation.idReservation}`, roomName(reservation.idChambre),
      reservation.anneeUniversitaire, reservation.idsEtudiants.map(studentName).join(", ")]) {
      tr.insertCell().textContent = value;
    }
  }
  if (!visible.length) showEmpty(rows, 4, loaded ? "Aucune réservation à afficher." : "Chargement des réservations.");
  element("count").textContent = loaded ? `${visible.length} sur ${reservations.length} réservation(s)` : "";
}

async function refresh(success) {
  const refreshButton = element("refresh");
  refreshButton.disabled = true;
  try {
    const [studentList, roomList, reservationList] = await Promise.allSettled([
      request("/etudiants"), request("/chambres"), request("/reservations")
    ]);
    students = studentList.status === "fulfilled" ? studentList.value.data : [];
    rooms = roomList.status === "fulfilled" ? roomList.value.data : [];
    if (reservationList.status === "rejected") throw reservationList.reason;
    reservations = reservationList.value.data;
    loaded = true;
    const year = element("year");
    const previous = year.value;
    const years = [...new Set(reservations.map((row) => row.anneeUniversitaire))].sort((a, b) => b - a);
    selectOptions(year, years.map((value) => [value, value]), "Toutes les années");
    if (years.some((value) => String(value) === previous)) year.value = previous;
    const canCreate = students.length > 0 && rooms.length > 0;
    element("create").disabled = !canCreate;
    feedback(banner, success || (canCreate ? "" : "La création nécessite une chambre et un étudiant disponibles."));
  } catch (error) {
    feedback(banner, error.message, true);
  } finally {
    refreshButton.disabled = false;
    render();
  }
}

function openEditor() {
  selectOptions(element("room"), rooms.map((room) => [room.idChambre, roomName(room.idChambre)]), "Choisir une chambre");
  element("reservation-year").value = new Date().getFullYear();
  const picks = element("student-picks");
  picks.replaceChildren();
  for (const student of students) {
    const checkbox = document.createElement("input");
    checkbox.type = "checkbox";
    checkbox.name = "student";
    checkbox.value = student.idEtudiant;
    const option = document.createElement("label");
    option.append(checkbox, studentName(student.idEtudiant));
    picks.append(option);
  }
  feedback(element("form-error"));
  editor.showModal();
}

async function follow(location) {
  const path = new URL(location, window.location.origin).pathname;
  for (let attempt = 0; attempt < 5; attempt++) {
    try {
      const { data } = await request(path);
      return data;
    } catch {
      await new Promise((resolve) => setTimeout(resolve, 1000));
    }
  }
  return null;
}

element("reservation-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const idsEtudiants = new FormData(event.currentTarget).getAll("student").map(Number);
  if (!idsEtudiants.length) {
    feedback(element("form-error"), "Sélectionner au moins un étudiant.", true);
    return;
  }
  event.submitter.disabled = true;
  element("create").disabled = true;
  try {
    const result = await request("/reservations", "POST", {
      idChambre: Number(element("room").value),
      anneeUniversitaire: Number(element("reservation-year").value),
      idsEtudiants
    });
    editor.close();
    if (result.status === 202) {
      feedback(pending, "Demande acceptée. Attente de la projection MySQL…");
      const reservation = result.location ? await follow(result.location) : null;
      if (!reservation) {
        feedback(pending, "Demande acceptée. Actualiser la liste pour retrouver la réservation.");
        return;
      }
      result.data = reservation;
    }
    feedback(pending);
    await refresh(`Réservation #${result.data.idReservation} créée.`);
  } catch (error) {
    feedback(editor.open ? element("form-error") : banner, error.message, true);
  } finally {
    event.submitter.disabled = false;
    element("create").disabled = !students.length || !rooms.length;
  }
});

element("create").addEventListener("click", openEditor);
element("cancel").addEventListener("click", () => editor.close());
element("refresh").addEventListener("click", () => refresh());
element("search").addEventListener("input", render);
element("year").addEventListener("change", render);
render();
await refresh();
