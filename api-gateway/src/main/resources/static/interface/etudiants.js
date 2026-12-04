"use strict";

const element = (id) => document.getElementById(id);
const list = element("students");
const editor = element("editor");
const confirmation = element("confirmation");
const form = element("student-form");
const deleteForm = element("delete-form");
const fields = { nom: element("nom"), prenom: element("prenom"), cin: element("cin"), naissance: element("naissance") };
const dateFormat = new Intl.DateTimeFormat("fr-FR", { dateStyle: "medium", timeZone: "UTC" });

let students = [];
let editing = null;
let deleting = null;
let loaded = false;

async function api(path, method, payload) {
  const options = { method: method ?? "GET" };
  if (payload !== undefined) {
    options.headers = { "Content-Type": "application/json" };
    options.body = JSON.stringify(payload);
  }
  const response = await fetch(path, options);
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    const messages = {
      400: "Vérifier le nom, le prénom, le CIN et la date de naissance.",
      401: "La connexion à la Gateway est requise. Actualiser la page pour se connecter.",
      404: "Cet étudiant est introuvable.",
      409: "Un étudiant utilise déjà ce CIN.",
      502: "La Gateway ne peut pas joindre le service Étudiants.",
      503: "Le service Étudiants est indisponible."
    };
    throw new Error(messages[response.status] || problem.message || `Erreur HTTP ${response.status}.`);
  }
  if (response.headers.get("content-type")?.includes("application/json")) {
    return response.json();
  }
}

function feedback(target, message = "", error = false) {
  target.textContent = message;
  target.classList.toggle("error", error);
  target.hidden = !message;
}

function normalize(value) {
  return String(value).normalize("NFD").replace(/\p{Diacritic}/gu, "").toLowerCase();
}

function render() {
  const query = normalize(element("search").value.trim()).split(/\s+/);
  const year = element("year").value;
  const visible = students.filter((student) => {
    const searchable = normalize(`${student.prenomEtudiant} ${student.nomEtudiant} ${student.cinEtudiant}`);
    return query.every((part) => searchable.includes(part)) && (!year || student.dateNaissance.startsWith(year));
  });
  list.replaceChildren();
  if (!visible.length) {
    const empty = list.insertRow().insertCell();
    empty.colSpan = 4;
    empty.className = "empty";
    empty.textContent = loaded ? "Aucun étudiant ne correspond aux critères." : "La liste des étudiants est en attente.";
  }
  for (const student of visible) {
    const row = list.insertRow();
    const name = row.insertCell();
    name.className = "student-name";
    name.textContent = `${student.prenomEtudiant} ${student.nomEtudiant}`;
    row.insertCell().textContent = student.cinEtudiant;
    row.insertCell().textContent = dateFormat.format(new Date(student.dateNaissance));
    const actions = row.insertCell();
    actions.className = "actions";
    const edit = action("Modifier", name.textContent, () => openEditor(student));
    const remove = action("Supprimer", name.textContent, () => openDelete(student));
    remove.classList.add("delete-link");
    actions.append(edit, remove);
  }
  element("count").textContent = loaded ? `${visible.length} sur ${students.length} étudiant(s)` : "";
}

function action(label, name, callback) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = "quiet";
  button.textContent = label;
  button.setAttribute("aria-label", `${label} ${name}`);
  button.addEventListener("click", callback);
  return button;
}

function updateYears() {
  const select = element("year");
  const selected = select.value;
  const years = [...new Set(students.map((student) => student.dateNaissance.slice(0, 4)))].sort((a, b) => Number(b) - Number(a));
  select.replaceChildren(new Option("Toutes les années", ""), ...years.map((year) => new Option(year, year)));
  if (years.includes(selected)) select.value = selected;
}

async function refresh(success) {
  element("refresh").disabled = true;
  feedback(element("feedback"), "Chargement des étudiants…");
  try {
    students = await api("/etudiants");
    loaded = true;
    element("create").disabled = false;
    feedback(element("feedback"), success);
  } catch (error) {
    feedback(element("feedback"), error.message, true);
  } finally {
    element("refresh").disabled = false;
    updateYears();
    render();
  }
}

function openEditor(student = null) {
  editing = student?.idEtudiant ?? null;
  element("editor-title").textContent = editing === null ? "Ajouter un étudiant" : "Modifier l’étudiant";
  fields.nom.value = student?.nomEtudiant ?? "";
  fields.prenom.value = student?.prenomEtudiant ?? "";
  fields.cin.value = student?.cinEtudiant ?? "";
  fields.naissance.value = student?.dateNaissance ?? "";
  feedback(element("form-error"));
  editor.showModal();
  fields.nom.focus();
}

function openDelete(student) {
  deleting = student.idEtudiant;
  element("delete-name").textContent = `${student.prenomEtudiant} ${student.nomEtudiant} · CIN ${student.cinEtudiant}`;
  feedback(element("delete-error"));
  confirmation.showModal();
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const payload = {
    nomEtudiant: fields.nom.value.trim(),
    prenomEtudiant: fields.prenom.value.trim(),
    cinEtudiant: Number(fields.cin.value),
    dateNaissance: fields.naissance.value
  };
  if (!payload.nomEtudiant || !payload.prenomEtudiant || !Number.isSafeInteger(payload.cinEtudiant) ||
      payload.cinEtudiant <= 0 || new Date(payload.dateNaissance) >= new Date(new Date().toISOString().slice(0, 10))) {
    feedback(element("form-error"), "Saisir un nom, un prénom, un CIN positif et une date de naissance passée.", true);
    return;
  }
  const isNew = editing === null;
  event.submitter.disabled = true;
  try {
    await (isNew ? api("/etudiants", "POST", payload) :
      api("/api/etudiants/update", "PUT", { ...payload, idEtudiant: editing }));
    editor.close();
    await refresh(isNew ? "Étudiant ajouté." : "Étudiant modifié.");
  } catch (error) {
    feedback(element("form-error"), error.message, true);
  } finally {
    event.submitter.disabled = false;
  }
});

deleteForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  event.submitter.disabled = true;
  try {
    await api(`/api/etudiants/delete/${deleting}`, "DELETE");
    confirmation.close();
    await refresh("Étudiant supprimé.");
  } catch (error) {
    feedback(element("delete-error"), error.message, true);
  } finally {
    event.submitter.disabled = false;
  }
});

element("create").addEventListener("click", () => openEditor());
element("cancel-edit").addEventListener("click", () => editor.close());
element("cancel-delete").addEventListener("click", () => confirmation.close());
element("refresh").addEventListener("click", () => refresh());
element("search").addEventListener("input", render);
element("year").addEventListener("change", render);
element("reset").addEventListener("click", () => {
  element("search").value = "";
  element("year").value = "";
  render();
});
await refresh();
