const API_ROOT = "/api/v1";

class ApiRequestError extends Error {
  constructor(status, body) {
    const details = Array.isArray(body?.details) ? body.details.join(" ") : "";
    super([body?.message || `Request failed with status ${status}.`, details].filter(Boolean).join(" "));
    this.name = "ApiRequestError";
    this.status = status;
    this.code = body?.code;
  }
}

async function requestJson(path, options = {}) {
  const response = await fetch(`${API_ROOT}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { "Content-Type": "application/json" } : {}),
      ...options.headers,
    },
  });

  let body = null;
  try {
    body = await response.json();
  } catch {
    if (response.ok) {
      throw new Error("The API returned an unreadable response.");
    }
  }

  if (!response.ok) {
    throw new ApiRequestError(response.status, body);
  }
  return body;
}

function messageFor(error) {
  if (error instanceof ApiRequestError) return error.message;
  if (error instanceof TypeError) {
    return "Could not reach the API. Check that the backend and database are running, then try again.";
  }
  return error instanceof Error ? error.message : "Something unexpected happened. Please try again.";
}

function showFeedback(element, message, kind) {
  element.className = `feedback feedback-${kind}`;
  element.textContent = message;
  element.hidden = false;
}

function clearFeedback(element) {
  element.className = "feedback";
  element.textContent = "";
  element.hidden = true;
}

async function loadCities() {
  const summary = document.querySelector("#city-summary");
  const select = document.querySelector("#city");
  try {
    const cities = await requestJson("/cities");
    select.replaceChildren(new Option("Choose a configured city", ""));
    cities.forEach((city) => {
      select.add(new Option(`${city.name}, ${city.state}`, String(city.id)));
    });
    summary.textContent = cities.length
      ? cities.map((city) => `${city.name}, ${city.state}`).join(" · ")
      : "No active cities configured yet";
  } catch (error) {
    summary.className = "feature-footer capacity-error";
    summary.textContent = messageFor(error);
  }
}

async function loadVehicleTypes() {
  const list = document.querySelector("#vehicle-types");
  try {
    const types = await requestJson("/vehicle-types");
    list.replaceChildren();
    types.forEach((vehicle) => {
      const row = document.createElement("div");
      row.className = "capacity-row";
      const name = document.createElement("span");
      const dot = document.createElement("i");
      dot.setAttribute("aria-hidden", "true");
      name.append(dot, document.createTextNode(vehicle.vehicleType));
      const limit = document.createElement("span");
      limit.textContent = `${vehicle.maxCft} CFT / ${Number(vehicle.maxKg).toLocaleString()} kg`;
      row.append(name, limit);
      list.append(row);
    });
    if (!types.length) {
      const empty = document.createElement("p");
      empty.className = "subtle";
      empty.textContent = "No vehicle types are configured.";
      list.append(empty);
    }
  } catch (error) {
    list.replaceChildren();
    const problem = document.createElement("p");
    problem.className = "capacity-error";
    problem.textContent = messageFor(error);
    list.append(problem);
  }
}

async function loadApiStatus() {
  const indicator = document.querySelector("#api-indicator");
  const label = document.querySelector("#api-status");
  try {
    const response = await fetch("/actuator/health");
    const health = response.ok ? await response.json() : null;
    const online = response.ok && health?.status === "UP";
    indicator.classList.toggle("online", online);
    indicator.classList.toggle("offline", !online);
    label.textContent = online ? "Spring API connected" : "Spring API unavailable";
  } catch {
    indicator.classList.add("offline");
    label.textContent = "Spring API unavailable";
  }
}

document.querySelector("#estimate-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector("button");
  const label = button.querySelector(".button-label");
  const output = document.querySelector("#estimate-result");
  const volumeCft = Number(new FormData(form).get("volume"));
  const weightKg = Number(new FormData(form).get("weight"));

  clearFeedback(output);
  button.disabled = true;
  label.textContent = "Finding a match…";
  try {
    const vehicle = await requestJson("/vehicle-matches", {
      method: "POST",
      body: JSON.stringify({ volumeCft, weightKg }),
    });
    output.className = "feedback feedback-success";
    output.replaceChildren();
    const title = document.createElement("span");
    title.className = "result-title";
    title.textContent = "YOUR MATCH";
    const result = document.createElement("strong");
    result.textContent = `${vehicle.vehicleType} — ${volumeCft} CFT · ${weightKg.toLocaleString()} kg`;
    const capacity = document.createElement("div");
    capacity.textContent = `Capacity: ${vehicle.maxCft} CFT and ${Number(vehicle.maxKg).toLocaleString()} kg`;
    output.append(title, result, capacity);
    output.hidden = false;
  } catch (error) {
    showFeedback(output, messageFor(error), "error");
  } finally {
    button.disabled = false;
    label.textContent = "Find my vehicle";
  }
});

document.querySelector("#registration-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const button = form.querySelector("button");
  const label = button.querySelector(".button-label");
  const output = document.querySelector("#registration-result");
  const values = Object.fromEntries(new FormData(form).entries());

  clearFeedback(output);
  button.disabled = true;
  label.textContent = "Creating account…";
  try {
    const user = await requestJson("/auth/register", {
      method: "POST",
      body: JSON.stringify(values),
    });
    form.reset();
    showFeedback(
      output,
      `Account created for ${user.name} (${user.role.toLowerCase()}). Sign-in is not available yet.`,
      "success",
    );
  } catch (error) {
    showFeedback(output, messageFor(error), "error");
  } finally {
    button.disabled = false;
    label.textContent = "Create my account";
  }
});

loadCities();
loadVehicleTypes();
loadApiStatus();
