const SITES = 8;
const DAYS = 7;
const TEMP_MIN = 15;
const TEMP_MAX = 38;
const HUM_MAX = 85;
const RAIN_LIMIT_MIN = 120;
const ESP_TIMEOUT_SEC = 30;

let api = localStorage.getItem("api") || window.API_URL || "http://localhost:8080";
let paused = true;
let online = false;
let sitesLoaded = false;

const el = function (id) { return document.getElementById(id); };
const badge = el("badge");
const reason = el("reason");
const espPill = el("esp");
const updated = el("updated");
const tempVal = el("tempVal");
const humVal = el("humVal");
const rainVal = el("rainVal");
const rainInfo = el("rainInfo");
const grid = el("grid");
const msg = el("msg");
const bookBtn = el("bookBtn");
const siteSelect = el("site");
const daySelect = el("day");
const apiBox = el("api");

apiBox.value = api;

function dayLabel(offset) {
  const d = new Date();
  d.setDate(d.getDate() + offset);
  return d.toDateString();
}

for (let s = 1; s <= SITES; s++) {
  siteSelect.add(new Option("Site " + s, s));
}
for (let d = 0; d < DAYS; d++) {
  daySelect.add(new Option(dayLabel(d), d + 1));
}

async function callServer(path) {
  const response = await fetch(api + path, {
    headers: { "ngrok-skip-browser-warning": "1" }
  });
  return response.json();
}

async function loadSites() {
  try {
    const data = await callServer("/sites");
    siteSelect.innerHTML = "";
    data.sites.forEach(function (site) {
      siteSelect.add(new Option("Site " + site.id + " (" + site.type + ")", site.id));
    });
    sitesLoaded = true;
  } catch (error) {
    sitesLoaded = false;
  }
}

function setPill(text, cls) {
  espPill.textContent = text;
  espPill.className = "pill " + cls;
}

function showStatus(data) {
  paused = data.status === "PAUSED";
  badge.textContent = data.status;
  badge.className = "badge " + (paused ? "paused" : "active");

  if (paused) reason.textContent = "Bookings paused: " + data.reason;
  else reason.textContent = "Bookings are open";

  if (data.age < 0) {
    setPill("NO DATA", "wait");
    updated.textContent = "waiting for the first reading";
  } else if (data.age <= ESP_TIMEOUT_SEC) {
    setPill("ONLINE", "on");
    updated.textContent = "last reading " + data.age + " s ago";
  } else {
    setPill("OFFLINE", "off");
    updated.textContent = "last reading " + data.age + " s ago";
  }

  if (data.age < 0) {
    tempVal.textContent = "--";
    humVal.textContent = "--";
    rainVal.textContent = "--";
    tempVal.className = "value";
    humVal.className = "value";
    rainVal.className = "value";
    return;
  }

  tempVal.textContent = data.temp.toFixed(1) + " \u00B0C";
  tempVal.className = "value " + (data.temp >= TEMP_MIN && data.temp <= TEMP_MAX ? "ok" : "bad");

  humVal.textContent = data.hum.toFixed(0) + " %";
  humVal.className = "value " + (data.hum < HUM_MAX ? "ok" : "bad");

  const wet = data.rain < 2500;
  rainVal.textContent = wet ? "Raining" : "Dry";
  rainVal.className = "value " + (wet ? "bad" : "ok");
  rainInfo.textContent = data.rainMin > 0
    ? "Raining for " + data.rainMin + " of " + RAIN_LIMIT_MIN + " min"
    : "Limit: " + RAIN_LIMIT_MIN + " min of rain";
}

function drawGrid(rows) {
  let html = "<tr><th>Site</th>";
  for (let d = 0; d < DAYS; d++) {
    const date = new Date();
    date.setDate(date.getDate() + d);
    html += "<th>" + date.getDate() + "/" + (date.getMonth() + 1) + "</th>";
  }
  html += "</tr>";
  for (let s = 0; s < rows.length; s++) {
    html += "<tr><th>" + (s + 1) + "</th>";
    for (let d = 0; d < rows[s].length; d++) {
      html += rows[s][d] === 0 ? "<td class='free'>Free</td>" : "<td class='taken'>Booked</td>";
    }
    html += "</tr>";
  }
  grid.innerHTML = html;
}

function showOffline() {
  badge.textContent = "OFFLINE";
  badge.className = "badge wait";
  reason.textContent = "Cannot reach the server. Check Docker and the server address.";
  setPill("UNKNOWN", "wait");
  updated.textContent = "";
  tempVal.textContent = "--";
  humVal.textContent = "--";
  rainVal.textContent = "--";
  tempVal.className = "value";
  humVal.className = "value";
  rainVal.className = "value";
}

async function refresh() {
  try {
    const status = await callServer("/status");
    const board = await callServer("/grid");
    online = true;
    if (!sitesLoaded) await loadSites();
    showStatus(status);
    drawGrid(board.grid);
  } catch (error) {
    online = false;
    showOffline();
  }
  bookBtn.disabled = !online || paused;
}

async function book() {
  const name = el("name").value.trim();
  const phone = el("phone").value.trim();
  if (name === "" || phone === "") {
    msg.textContent = "Enter your name and phone number.";
    return;
  }
  try {
    const result = await callServer("/book?name=" + encodeURIComponent(name) + "&phone=" + encodeURIComponent(phone) + "&site=" + siteSelect.value + "&day=" + daySelect.value);
    if (result.ok) msg.textContent = "Booking confirmed! Booking ID: #" + result.bookingId;
    else if (result.error === "PAUSED") msg.textContent = "Bookings are paused because of the weather.";
    else if (result.error === "INVALID_INPUT") msg.textContent = "Enter a valid name and phone number.";
    else if (result.error === "UNAVAILABLE") msg.textContent = "That site is already booked on that date.";
    else msg.textContent = "Booking failed.";
  } catch (error) {
    msg.textContent = "Cannot reach the server.";
  }
  refresh();
}

el("saveApi").onclick = function () {
  api = apiBox.value.trim().replace(/\/+$/, "");
  localStorage.setItem("api", api);
  sitesLoaded = false;
  refresh();
};

el("resetApi").onclick = function () {
  localStorage.removeItem("api");
  api = window.API_URL || "http://localhost:8080";
  apiBox.value = api;
  sitesLoaded = false;
  refresh();
};

bookBtn.onclick = book;

refresh();
setInterval(refresh, 3000);
