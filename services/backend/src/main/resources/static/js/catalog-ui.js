import { messageFor } from "./feedback.js";

export async function mountCatalogUi(catalogService) {
  const citySummary = document.querySelector("#city-summary");
  const estimateState = document.querySelector("#estimate-state");
  const estimateCity = document.querySelector("#city");
  const pickupState = document.querySelector("#pickup-state");
  const pickupCity = document.querySelector("#pickup-city");
  const destinationState = document.querySelector("#destination-state");
  const destinationCity = document.querySelector("#destination-city");
  const vehicleList = document.querySelector("#vehicle-types");

  try {
    const cities = await catalogService.listCities();
    configureLocationFields(estimateState, estimateCity, cities);
    configureLocationFields(pickupState, pickupCity, cities);
    configureLocationFields(destinationState, destinationCity, cities);
    citySummary.textContent = cities.length
      ? cities.map((city) => `${city.name}, ${city.state}`).join(" · ")
      : "No active cities configured yet";
  } catch (error) {
    citySummary.className = "feature-footer capacity-error";
    citySummary.textContent = messageFor(error);
  }

  try {
    const types = await catalogService.listVehicleTypes();
    vehicleList.replaceChildren();
    for (const vehicle of types) {
      const row = document.createElement("div");
      row.className = "capacity-row";
      const name = document.createElement("span");
      const dot = document.createElement("i");
      dot.setAttribute("aria-hidden", "true");
      name.append(dot, document.createTextNode(vehicle.vehicleType));
      const limit = document.createElement("span");
      limit.textContent = `${vehicle.maxCft} CFT / ${Number(vehicle.maxKg).toLocaleString()} kg`;
      row.append(name, limit);
      vehicleList.append(row);
    }
    if (!types.length) {
      const empty = document.createElement("p");
      empty.className = "subtle";
      empty.textContent = "No vehicle types are configured.";
      vehicleList.append(empty);
    }
  } catch (error) {
    vehicleList.replaceChildren();
    const problem = document.createElement("p");
    problem.className = "capacity-error";
    problem.textContent = messageFor(error);
    vehicleList.append(problem);
  }

}

function configureLocationFields(stateSelect, citySelect, cities) {
  const states = [...new Set(cities.map((city) => city.state))].sort((a, b) => a.localeCompare(b));
  stateSelect.replaceChildren(new Option("Choose a state", ""));
  for (const state of states) {
    stateSelect.add(new Option(state, state));
  }

  const populateCities = (state = "", selectedCityId = "") => {
    const stateCities = state ? cities.filter((city) => city.state === state) : cities;
    citySelect.replaceChildren(new Option(
      state ? "Choose a city" : "Choose a service city",
      "",
    ));
    for (const city of stateCities) {
      const label = state ? city.name : `${city.name}, ${city.state}`;
      citySelect.add(new Option(label, String(city.id)));
    }
    citySelect.disabled = stateCities.length === 0;
    citySelect.value = selectedCityId;
  };

  populateCities();
  stateSelect.addEventListener("change", () => {
    populateCities(stateSelect.value);
  });
  citySelect.addEventListener("change", () => {
    const city = cities.find((item) => String(item.id) === citySelect.value);
    if (city && stateSelect.value !== city.state) {
      stateSelect.value = city.state;
      populateCities(city.state, String(city.id));
    }
  });
}
