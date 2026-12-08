/* app.js: the browser side. It only talks to the Java server (see ApiHandler.java).
   Sections: helpers, state, views, events, router. */

/* ---- helpers ---- */
const money = v => new Intl.NumberFormat("en-CA", { style: "currency", currency: "CAD" }).format(Number(v));
const esc = s => String(s).replace(/[&<>"']/g, ch => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch]));

/** GET when no body is given, POST with JSON otherwise. Throws Error(message) on any failure. */
async function api(path, body) {
  const options = body === undefined ? {} : {
    method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body),
  };
  const res = await fetch("/api" + path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || "Something went wrong");
  return data;
}

/* ---- state ---- */
const PRIVATE = new Set(["book", "tickets", "account"]);    // pages that need a login
let me = null;                                              // set from /api/me on every render
let query = { from: "", to: "", date: "" };
let bookingFlight = null, selectedSeat = null, confirmCancel = null, flash = null, renderId = 0;

/* ---- views: each returns an HTML string (async because they load their own data) ---- */
const views = {
  async search() {
    const flights = await api("/flights?" + new URLSearchParams(query));
    return `<h1>Find a flight</h1>
      <form class="box row" data-form="search">
        <label>From<input name="from" value="${esc(query.from)}"></label>
        <label>To<input name="to" value="${esc(query.to)}"></label>
        <label>Date<input type="date" name="date" value="${esc(query.date)}"></label>
        <button class="btn">Search flights</button>
      </form>
      ${flights.length ? flights.map(f => `<div class="box split"><strong>${esc(f.description)}</strong>
        <button class="btn" data-act="select" data-id="${f.id}">Choose seat</button></div>`).join("")
        : `<p class="muted">No flights match. Change the search and try again.</p>`}`;
  },
  async book() {
    const data = await api("/seats?flight=" + bookingFlight);
    const chosen = data.seats.find(s => s.label === selectedSeat);
    const seats = data.seats.map(s => `<button type="button" class="seat${s.label === selectedSeat ? " sel" : ""}"
      data-act="pick" data-seat="${esc(s.label)}">${esc(s.label)}<br>${money(s.price)}</button>`).join("");
    return `<h1>${esc(data.flight)}</h1>
      ${data.seats.length ? `<div class="seats" role="group" aria-label="Available seats">${seats}</div>` : `<p class="muted">This flight is full.</p>`}
      <p>${chosen ? `${esc(chosen.label)}: ${money(chosen.price)}` : "Select a seat to see its price."}</p>
      <p class="muted">Your balance: ${money(me.balance)}</p>
      <button class="btn" data-act="book">Book this seat</button>
      <a class="btn alt" href="#search">Back to flights</a>`;
  },
  async tickets() {
    const tickets = await api("/tickets");
    if (!tickets.length) return `<h1>My tickets</h1><p class="muted">No tickets yet. <a href="#search">Find a flight</a>.</p>`;
    return `<h1>My tickets</h1>` + tickets.map(t => `<div class="box split">
      <div><strong>${esc(t.code)}</strong>: ${esc(t.flight)}<br>
        <span class="muted">Seat ${esc(t.seat)}. Paid ${money(t.paid)}. ${t.checkedIn ? "Checked in." : "Not checked in."}</span></div>
      <div class="row">
        ${t.checkedIn ? "" : `<button class="btn alt" data-act="checkin" data-code="${esc(t.code)}">Check in</button>`}
        ${confirmCancel === t.code
          ? `<button class="btn" data-act="cancel" data-code="${esc(t.code)}">Confirm cancel</button>`
          : `<button class="btn alt" data-act="askcancel" data-code="${esc(t.code)}">Cancel ticket</button>`}
      </div></div>`).join("");
  },
  async account() {
    return `<h1>${esc(me.name)}</h1>
      <div class="box">Balance: <strong>${money(me.balance)}</strong><br>
        <span class="muted">Customer ID ${me.customerId}. Passenger ID ${me.passengerId}.</span></div>
      <form class="row" data-form="deposit">
        <label>Add money<input name="amount" inputmode="decimal" placeholder="150.00"></label>
        <button class="btn">Deposit</button>
      </form>`;
  },
  async login() {
    return `<h1>Log in</h1>
      <form class="row" data-form="login">
        <label>Username<input name="username" autocomplete="username"></label>
        <label>Password<input name="password" type="password" autocomplete="current-password"></label>
        <button class="btn">Log in</button>
      </form>
      <p class="muted">New here? <a href="#register">Create an account</a>.</p>`;
  },
  async register() {
    return `<h1>Create an account</h1>
      <form class="row" data-form="register">
        <label>Full name<input name="name" autocomplete="name"></label>
        <label>Username<input name="username" autocomplete="username"></label>
        <label>Password (8+ characters)<input name="password" type="password" autocomplete="new-password"></label>
        <button class="btn">Register</button>
      </form>`;
  },
};

/* ---- events: buttons (data-act) and forms (data-form). Add a feature = one entry + one view/endpoint. ---- */
const go = name => { location.hash = name; };
const ok = text => { flash = { text, kind: "ok" }; };
const actions = {
  select: el => {
    bookingFlight = el.dataset.id; selectedSeat = null;
    if (me) go("book"); else { flash = { text: "Please log in first", kind: "err" }; go("login"); }
  },
  pick: el => { selectedSeat = selectedSeat === el.dataset.seat ? null : el.dataset.seat; },
  book: async () => {
    if (!selectedSeat) throw new Error("Pick a seat first");
    const t = await api("/book", { flightId: bookingFlight, seat: selectedSeat });
    selectedSeat = null; ok("Booked. Confirmation code " + t.code); go("tickets");
  },
  askcancel: el => { confirmCancel = el.dataset.code; },
  cancel: async el => { confirmCancel = null; const r = await api("/tickets/cancel", { code: el.dataset.code }); ok("Cancelled. Refunded " + money(r.refund)); },
  checkin: async el => { await api("/tickets/checkin", { code: el.dataset.code }); ok("Checked in."); },
  logout: async () => { await api("/logout", {}); ok("Logged out."); },
};
const forms = {
  search: async d => { query = { from: d.from, to: d.to, date: d.date }; },
  deposit: async d => { const p = await api("/deposit", { amount: d.amount }); ok("Balance is now " + money(p.balance)); },
  login: async d => { const p = await api("/login", d); ok("Welcome back, " + p.name + "."); go("search"); },
  register: async d => { const p = await api("/register", d); ok("Welcome, " + p.name + "."); go("search"); },
};
/** Runs one action, shows its error if it throws, then redraws. Any click or submit clears the old message. */
async function run(fn) {
  flash = null;
  try { await fn(); } catch (err) { flash = { text: err.message, kind: "err" }; }
  render();
}
document.addEventListener("click", e => {
  const el = e.target.closest("[data-act]");
  if (el) run(() => actions[el.dataset.act](el)); else flash = null;
});
document.addEventListener("submit", e => {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(e.target));
  run(() => forms[e.target.dataset.form](data));
});

/* ---- router and render ---- */
const viewEl = document.getElementById("view"), navEl = document.getElementById("nav");
async function render() {
  const id = ++renderId;                                    // a newer render makes this one stop early
  try { me = await api("/me"); } catch { me = null; }
  let name = location.hash.slice(1) || "search";
  if (!views[name]) name = "search";
  if (PRIVATE.has(name) && !me) { name = "login"; flash = flash || { text: "Please log in first", kind: "err" }; }
  if (name === "book" && !bookingFlight) name = "search";

  let html;
  try { html = await views[name](); } catch (err) { html = `<p class="msg err">${esc(err.message)}</p>`; }
  if (id !== renderId) return;

  const links = me ? [["search", "Flights"], ["tickets", "My tickets"], ["account", "Account"]]
                   : [["search", "Flights"], ["login", "Log in"], ["register", "Register"]];
  navEl.innerHTML = links.map(([n, t]) => `<a href="#${n}"${n === name ? ' aria-current="page"' : ""}>${t}</a>`).join("")
    + (me ? `<a href="#search" data-act="logout">Log out</a>` : "");
  viewEl.innerHTML = (flash ? `<p class="msg ${flash.kind}" role="status">${esc(flash.text)}</p>` : "") + html;
}
window.addEventListener("hashchange", render);
render();
