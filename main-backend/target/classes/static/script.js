// PetCare frontend: all data comes from / goes to the Spring Boot REST API (/api/...).
// The server stores English status codes; the page shows these Greek labels.
const STATUS = { PENDING: "Εκκρεμεί", CONFIRMED: "Επιβεβαιωμένο", CANCELLED: "Ακυρωμένο" };
const $ = (id) => document.getElementById(id);

// The ONE function that talks to the backend. async/await means "wait for the answer without freezing the page".
// On success it returns the parsed JSON (or null for 204 No Content).
// On an HTTP error (400/404/409...) it throws an Error carrying the server's "message",
// which the callers show to the user.
async function api(method, path, body) {
    const res = await fetch("/api" + path, {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: body === undefined ? undefined : JSON.stringify(body)
    });
    if (!res.ok) {
        let message = "Σφάλμα " + res.status;
        try { message = (await res.json()).message || message; } catch (e) { /* no JSON body */ }
        throw new Error(message);
    }
    return res.status === 204 ? null : res.json();
}

// Builds one card (div) with an optional title, text lines and buttons.
// buttons is a list of [label, function] pairs. textContent is used instead of innerHTML,
// so text coming from the database can never inject HTML.
function card(title, lines, buttons) {
    const div = document.createElement("div");
    div.className = "pet-card";
    if (title) { const h = document.createElement("h3"); h.textContent = title; div.appendChild(h); }
    lines.forEach(function (t) { const p = document.createElement("p"); p.textContent = t; div.appendChild(p); });
    (buttons || []).forEach(function (b) {
        const btn = document.createElement("button");
        btn.textContent = b[0];
        btn.addEventListener("click", b[1]);
        div.appendChild(btn);
    });
    return div;
}

// Clears a list on the page and refills it: one card per item (make builds the card),
// or a plain "empty" message when there are no items. It does nothing on pages without that list.
function fill(listId, items, emptyText, make) {
    const list = $(listId);
    if (!list) return;
    list.innerHTML = "";
    if (items.length === 0) { list.textContent = emptyText; return; }
    items.forEach(function (item) { list.appendChild(make(item)); });
}

function say(id, text) { const m = $(id); if (m) m.textContent = text; }

// Runs an action and, if the server answers with an error, prints the error message in the given element.
async function run(messageId, action) {
    try { await action(); } catch (e) { say(messageId, e.message); }
}

// Attaches a submit listener to a form if it exists on this page. preventDefault() stops the browser
// from reloading the page, so the data is sent with fetch instead.
function onSubmit(formId, handler) {
    const f = $(formId);
    if (f) f.addEventListener("submit", function (event) { event.preventDefault(); handler(f); });
}

// Fills a <select> with the pets stored in the database (option value = pet id, text = pet name).
// The pet id is what the backend needs to create the foreign key.
async function fillPetSelect(id, placeholder) {
    const select = $(id);
    if (!select) return;
    const pets = await api("GET", "/pets");
    if (placeholder) select.innerHTML = '<option value="">Επιλέξτε κατοικίδιο</option>';
    pets.forEach(function (p) {
        const o = document.createElement("option");
        o.value = p.id;
        o.textContent = p.name;
        select.appendChild(o);
    });
}

// The server sends times as "09:30:00"; keep only "09:30".
const hhmm = (t) => String(t).slice(0, 5);
const visitCard = (v) => card(v.pet.name + " | " + v.day,
    ["Σημειώσεις: " + (v.notes || "-"), "Θεραπεία: " + (v.treatment || "-")]);

// ---- pets ----
async function showPets() {
    fill("petList", await api("GET", "/pets"), "Δεν υπάρχουν καταχωρισμένα κατοικίδια.", function (p) {
        return card(p.name, ["Είδος: " + p.type + " | Ηλικία: " + p.age], [["Διαγραφή", function () {
            run("petMessage", async function () { await api("DELETE", "/pets/" + p.id); showPets(); });
        }]]);
    });
}
onSubmit("petForm", function (f) {
    run("petMessage", async function () {
        await api("POST", "/pets", { name: $("petName").value, type: $("petType").value, age: Number($("petAge").value) });
        f.reset();
        say("petMessage", "Το κατοικίδιο αποθηκεύτηκε.");
        showPets();
    });
});
if ($("petList")) showPets();

// ---- owner appointments ----
async function showAppointments() {
    fill("appointmentList", await api("GET", "/appointments"), "Δεν υπάρχουν καταχωρισμένα ραντεβού.", function (a) {
        return card(a.pet.name, [a.day + " | " + hhmm(a.startTime), "Λόγος: " + (a.reason || "Δεν έχει καταχωριστεί"),
            "Κατάσταση: " + STATUS[a.status]], [["Αφαίρεση", function () {
            run("appointmentMessage", async function () { await api("DELETE", "/appointments/" + a.id); showAppointments(); });
        }]]);
    });
}
onSubmit("appointmentForm", function (f) {
    run("appointmentMessage", async function () {
        const petId = $("appointmentPet").value;
        if (!petId) throw new Error("Παρακαλώ επιλέξτε κατοικίδιο.");
        await api("POST", "/appointments", { petId: Number(petId), day: $("appointmentDate").value,
            startTime: $("appointmentTime").value, reason: $("appointmentReason").value });
        f.reset();
        say("appointmentMessage", "Το ραντεβού καταχωρίστηκε και αναμένει επιβεβαίωση.");
        showAppointments();
    });
});
if ($("appointmentList")) showAppointments();

// ---- vet availability ----
async function showAvailability() {
    fill("availabilityList", await api("GET", "/availability"), "Δεν έχουν οριστεί διαθέσιμες ώρες.", function (a) {
        return card(null, [a.day + " | " + hhmm(a.startTime) + " - " + hhmm(a.endTime)], [["Διαγραφή", function () {
            run("availabilityMessage", async function () { await api("DELETE", "/availability/" + a.id); showAvailability(); });
        }]]);
    });
}
onSubmit("availabilityForm", function (f) {
    run("availabilityMessage", async function () {
        await api("POST", "/availability", { day: $("availableDate").value, startTime: $("startTime").value, endTime: $("endTime").value });
        f.reset();
        say("availabilityMessage", "Η διαθεσιμότητα προστέθηκε.");
        showAvailability();
    });
});
if ($("availabilityList")) showAvailability();

// ---- vet: appointment requests ----
// Vet buttons: send the new status to the server, then reload the list so it shows the saved state.
async function setStatus(id, status) {
    await run("appointmentMessage", async function () { await api("PATCH", "/appointments/" + id + "/status", { status: status }); });
    showVetAppointments();
}
// Loads all appointments from the server, then applies the status filter and the name search in the browser.
// Buttons depend on the status: only PENDING can be confirmed, anything not cancelled can be cancelled.
async function showVetAppointments() {
    if (!$("vetAppointments")) return;
    const f = $("appointmentFilter"), s = $("appointmentSearch");
    const wanted = f ? f.value : "all";
    const text = s ? s.value.trim().toLocaleLowerCase("el") : "";
    const items = (await api("GET", "/appointments")).filter(function (a) {
        return (wanted === "all" || STATUS[a.status] === wanted) && a.pet.name.toLocaleLowerCase("el").includes(text);
    });
    fill("vetAppointments", items, "Δεν υπάρχουν αιτήματα ραντεβού.", function (a) {
        const buttons = [];
        if (a.status === "PENDING") buttons.push(["Επιβεβαίωση", function () { setStatus(a.id, "CONFIRMED"); }]);
        if (a.status !== "CANCELLED") buttons.push(["Ακύρωση", function () { setStatus(a.id, "CANCELLED"); }]);
        return card(null, [a.pet.name + " | " + a.day + " | " + hhmm(a.startTime),
            "Λόγος επίσκεψης: " + (a.reason || "Δεν έχει καταχωριστεί"), "Κατάσταση: " + STATUS[a.status]], buttons);
    });
}
["appointmentFilter", "appointmentSearch"].forEach(function (id) {
    const el = $(id);
    if (el) el.addEventListener(id === "appointmentFilter" ? "change" : "input", showVetAppointments);
});
showVetAppointments();

// ---- visits and vaccines ----
async function showVetVisits() {
    if ($("vetVisitList")) fill("vetVisitList", await api("GET", "/visits"), "Δεν υπάρχουν καταχωρισμένες επισκέψεις.", visitCard);
}
onSubmit("visitForm", function (f) {
    run("visitMessage", async function () {
        const petId = $("visitPet").value;
        if (!petId) throw new Error("Παρακαλώ επιλέξτε κατοικίδιο.");
        await api("POST", "/visits", { petId: Number(petId), day: $("visitDate").value,
            notes: $("visitNotes").value, treatment: $("visitTreatment").value });
        f.reset();
        say("visitMessage", "Η επίσκεψη αποθηκεύτηκε.");
        showVetVisits();
    });
});
onSubmit("vaccineForm", function (f) {
    run("vaccineMessage", async function () {
        const petId = $("vaccinePet").value;
        if (!petId) throw new Error("Παρακαλώ επιλέξτε κατοικίδιο.");
        await api("POST", "/vaccines", { petId: Number(petId), name: $("vaccineName").value, day: $("vaccineDate").value });
        f.reset();
        say("vaccineMessage", "Ο εμβολιασμός αποθηκεύτηκε.");
    });
});
showVetVisits();

// ---- history page ----
// History page: fetches vaccines and visits at the same time (Promise.all runs both requests in parallel),
// keeps only the selected pet's rows (all pets if nothing is selected) and draws the three lists.
async function showPetHistory() {
    if (!$("vaccineList") && !$("visitList") && !$("treatmentList")) return;
    const select = $("historyPet");
    const id = select ? select.value : "";
    const mine = (x) => !id || String(x.pet.id) === id;
    const results = await Promise.all([api("GET", "/vaccines"), api("GET", "/visits")]);
    const vaccines = results[0].filter(mine), visits = results[1].filter(mine);
    fill("vaccineList", vaccines, "Δεν υπάρχουν καταχωρισμένα εμβόλια.", function (v) {
        return card(null, [v.pet.name + " | " + v.name + " | " + v.day]);
    });
    fill("visitList", visits, "Δεν υπάρχουν καταχωρισμένες επισκέψεις.", visitCard);
    fill("treatmentList", visits.filter(function (v) { return v.treatment && v.treatment.trim(); }),
        "Δεν υπάρχουν καταχωρισμένες θεραπείες.", function (v) {
            return card(null, [v.pet.name + " | " + v.treatment + " | " + v.day]);
        });
}
if ($("historyPet")) $("historyPet").addEventListener("change", showPetHistory);
showPetHistory();

// ---- selects, date limits ----
fillPetSelect("visitPet", true);
fillPetSelect("vaccinePet", true);
fillPetSelect("appointmentPet", true);
fillPetSelect("historyPet", false);

const today = new Date();
const todayText = today.getFullYear() + "-" + String(today.getMonth() + 1).padStart(2, "0") + "-" + String(today.getDate()).padStart(2, "0");
["appointmentDate", "availableDate"].forEach(function (id) { if ($(id)) $(id).min = todayText; });

// ---- login / register: not connected yet ----
onSubmit("loginForm", function () { say("loginMessage", "Η σύνδεση θα ενεργοποιηθεί όταν υλοποιηθεί η ταυτοποίηση στο Backend."); });
onSubmit("registerForm", function () {
    if ($("registerPassword").value !== $("confirmPassword").value) { say("registerMessage", "Οι κωδικοί δεν ταιριάζουν."); return; }
    say("registerMessage", "Η εγγραφή θα ολοκληρώνεται όταν υλοποιηθεί η ταυτοποίηση στο Backend.");
});

// ---- active nav link ----
const currentPage = window.location.pathname.split("/").pop();
document.querySelectorAll("nav a").forEach(function (link) {
    if (link.getAttribute("href") === currentPage) {
        link.classList.add("active");
        link.setAttribute("aria-current", "page");
    }
});
