export const element = (id) => document.getElementById(id);

export async function request(path, method, payload) {
  const options = { method: method ?? "GET" };
  if (payload !== undefined) {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(payload);
  }
  const response = await fetch(path, options);
  const data = response.headers.get("content-type")?.includes("application/json")
    ? await response.json() : null;
  if (!response.ok) {
    const messages = {
      400: "Vérifier les champs du formulaire.",
      401: "Actualiser la page pour se reconnecter à la Gateway.",
      404: "Élément introuvable.",
      409: "Ce formulaire entre en conflit avec des données existantes.",
      422: "La chambre ou un étudiant sélectionné est introuvable.",
      429: "Trop de requêtes. Réessayer dans un instant.",
      502: "Réponse incorrecte du service distant.",
      503: "Le service est momentanément indisponible."
    };
    const error = new Error(data?.message || messages[response.status] || `Erreur HTTP ${response.status}.`);
    error.status = response.status;
    throw error;
  }
  return { data, status: response.status, location: response.headers.get("Location") };
}

export function feedback(target, message = "", error = false) {
  target.textContent = message;
  target.classList.toggle("error", error);
  target.hidden = !message;
}

export function button(label, callback, className = "quiet") {
  const item = document.createElement("button");
  item.type = "button";
  item.textContent = label;
  item.className = className;
  item.addEventListener("click", callback);
  return item;
}

export function showEmpty(tbody, columns, message) {
  const cell = tbody.insertRow().insertCell();
  cell.colSpan = columns;
  cell.className = "empty";
  cell.textContent = message;
}

export function selectOptions(select, entries, placeholder) {
  select.replaceChildren(new Option(placeholder, ""),
    ...entries.map(([value, label]) => new Option(label, value)));
}
