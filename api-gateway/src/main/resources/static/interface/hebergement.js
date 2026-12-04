import { element, request, feedback, button, showEmpty, selectOptions } from "./interface-api.js";

const types = [["SIMPLE", "Simple"], ["DOUBLE", "Double"], ["TRIPLE", "Triple"]];
const definitions = {
  foyers: {
    id: "idFoyer", label: "foyer", add: "Ajouter un foyer",
    fields: [["nomFoyer", "Nom du foyer", "text"], ["capaciteFoyer", "Capacité", "number"]],
    headers: ["Foyer", "Capacité"],
    cells: (row) => [row.nomFoyer, row.capaciteFoyer]
  },
  blocs: {
    id: "idBloc", label: "bloc", add: "Ajouter un bloc", parent: "idFoyer",
    fields: [["nomBloc", "Nom du bloc", "text"], ["capaciteBloc", "Capacité", "number"], ["idFoyer", "Foyer", "number", () => data.foyers.map(row => [row.idFoyer, row.nomFoyer])]],
    headers: ["Bloc", "Capacité", "Foyer"],
    cells: (row) => [row.nomBloc, row.capaciteBloc, nameOf("foyers", "idFoyer", row.idFoyer, "nomFoyer")]
  },
  chambres: {
    id: "idChambre", label: "chambre", add: "Ajouter une chambre", parent: "idBloc",
    fields: [["numeroChambre", "Numéro", "number"], ["typeChambre", "Type", "text", () => types], ["idBloc", "Bloc", "number", blockOptions]],
    headers: ["Chambre", "Type", "Bloc", "Foyer"],
    cells: (row) => [row.numeroChambre, row.typeChambre,
      nameOf("blocs", "idBloc", row.idBloc, "nomBloc"), nameOf("foyers", "idFoyer", row.idFoyer, "nomFoyer")]
  }
};
const data = { foyers: [], blocs: [], chambres: [] };
const filters = { idFoyer: "", idBloc: "", typeChambre: "" };
let section = "foyers";
let editing = null;
let removal = null;
let ready = false;
const rows = element("rows");
const banner = element("feedback");
const editor = element("editor");
const confirmation = element("confirmation");

function nameOf(collection, key, id, display) {
  return data[collection].find((row) => row[key] === id)?.[display] ?? `#${id}`;
}

function blockOptions() {
  return data.blocs.map((row) => [row.idBloc, `${row.nomBloc} · ${nameOf("foyers", "idFoyer", row.idFoyer, "nomFoyer")}`]);
}

function renderFilters() {
  const toolbar = element("filters");
  toolbar.replaceChildren();
  toolbar.hidden = section === "foyers";
  if (toolbar.hidden) return;
  filter("idFoyer", "Foyer", data.foyers.map(row => [row.idFoyer, row.nomFoyer]), "Tous les foyers");
  if (section === "chambres") {
    const allowed = new Set(data.blocs.filter(row => !filters.idFoyer || String(row.idFoyer) === filters.idFoyer).map(row => row.idBloc));
    filter("idBloc", "Bloc", blockOptions().filter(([id]) => allowed.has(id)), "Tous les blocs");
    filter("typeChambre", "Type", types, "Tous les types");
  }
}

function filter(key, label, options, placeholder) {
  const wrapper = document.createElement("label");
  wrapper.className = "field";
  wrapper.textContent = label;
  const select = document.createElement("select");
  select.setAttribute("aria-label", label);
  selectOptions(select, options, placeholder);
  select.value = filters[key];
  filters[key] = select.value;
  select.addEventListener("change", () => {
    filters[key] = select.value;
    if (key === "idFoyer") filters.idBloc = "";
    render();
  });
  wrapper.append(select);
  element("filters").append(wrapper);
}

function changeSection(next, parent = "") {
  section = next;
  filters.idFoyer = next === "blocs" ? String(parent) : "";
  filters.idBloc = next === "chambres" ? String(parent) : "";
  filters.typeChambre = "";
  feedback(banner);
  render();
}

function render() {
  const config = definitions[section];
  document.querySelectorAll("[data-section]").forEach((tab) =>
    tab.setAttribute("aria-pressed", String(tab.dataset.section === section)));
  element("create").textContent = config.add;
  element("create").disabled = !ready || config.fields.some(([, , , options]) => options && !options().length);
  renderFilters();
  const header = document.createElement("tr");
  for (const label of [...config.headers, "Actions"]) {
    const cell = document.createElement("th");
    cell.scope = "col";
    cell.textContent = label;
    if (label === "Actions") cell.className = "actions";
    header.append(cell);
  }
  element("columns").replaceChildren(header);
  rows.replaceChildren();
  const filtered = data[section].filter((row) =>
    Object.entries(filters).every(([key, value]) => !value || String(row[key]) === value));
  for (const row of filtered) {
    const tr = rows.insertRow();
    const cellData = config.cells(row);
    for (const value of cellData) tr.insertCell().textContent = value;
    const actions = tr.insertCell();
    actions.className = "actions";
    if (section === "foyers") actions.append(button("Voir les blocs", () => changeSection("blocs", row.idFoyer)));
    if (section === "blocs") actions.append(button("Voir les chambres", () => changeSection("chambres", row.idBloc)));
    actions.append(button("Modifier", () => openEditor(row)), button("Supprimer", () => openDelete(row), "quiet delete-link"));
  }
  if (!filtered.length) showEmpty(rows, config.headers.length + 1, ready ? "Aucun élément à afficher." : "Chargement du répertoire.");
  element("count").textContent = ready ? `${filtered.length} résultat(s)` : "";
}

async function refresh(message) {
  element("refresh").disabled = true;
  feedback(banner, "Chargement de l’hébergement…");
  try {
    await Promise.all(Object.keys(data).map(async (key) => { data[key] = (await request("/" + key)).data; }));
    ready = true;
    feedback(banner, message);
  } catch (error) {
    feedback(banner, error.message, true);
  } finally {
    element("refresh").disabled = false;
    render();
  }
}

function openEditor(row) {
  editing = row ?? null;
  const config = definitions[section];
  element("editor-title").textContent = editing ? `Modifier · ${config.cells(editing)[0]}` : config.add;
  element("fields").replaceChildren();
  for (const [key, label, type, options] of config.fields) {
    const field = document.createElement("label");
    field.className = "field";
    field.textContent = label;
    const control = document.createElement(options ? "select" : "input");
    control.name = key;
    control.setAttribute("aria-label", label);
    control.required = true;
    if (options) selectOptions(control, options(), "Sélectionner");
    else {
      control.type = type;
      if (type === "number") control.min = "1";
    }
    control.value = editing?.[key] ?? filters[key] ?? "";
    field.append(control);
    element("fields").append(field);
  }
  feedback(element("edit-error"));
  editor.showModal();
}

function openDelete(row) {
  removal = row;
  element("delete-name").textContent = `${definitions[section].label} · ${definitions[section].cells(row)[0]}`;
  feedback(element("delete-error"));
  confirmation.showModal();
}

element("edit-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const config = definitions[section];
  const form = new FormData(event.currentTarget);
  const payload = Object.fromEntries(config.fields.map(([key, , type]) =>
    [key, type === "number" ? Number(form.get(key)) : form.get(key).trim()]));
  event.submitter.disabled = true;
  try {
    await request(editing ? `/${section}/${editing[config.id]}` : `/${section}`, editing ? "PUT" : "POST", payload);
    editor.close();
    await refresh(editing ? "Modification enregistrée." : "Création enregistrée.");
  } catch (error) {
    feedback(element("edit-error"), error.message, true);
  } finally {
    event.submitter.disabled = false;
  }
});

element("delete-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  event.submitter.disabled = true;
  try {
    await request(`/${section}/${removal[definitions[section].id]}`, "DELETE");
    confirmation.close();
    await refresh("Suppression enregistrée.");
  } catch (error) {
    const dependent = { foyers: "Ce foyer contient encore des blocs.", blocs: "Ce bloc contient encore des chambres." };
    const message = error.status === 409 ? dependent[section] ?? error.message : error.message;
    feedback(element("delete-error"), message, true);
  } finally {
    event.submitter.disabled = false;
  }
});

document.querySelectorAll("[data-section]").forEach((tab) => tab.addEventListener("click", () => changeSection(tab.dataset.section)));
element("create").addEventListener("click", () => openEditor());
element("refresh").addEventListener("click", () => refresh());
element("cancel-edit").addEventListener("click", () => editor.close());
element("cancel-delete").addEventListener("click", () => confirmation.close());
render();
await refresh();
