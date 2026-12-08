import { messageFor } from "./feedback.js";

export async function mountCatalogUi(catalogService) {
  const citySummary = document.querySelector("#city-summary");
  const estimateCity = document.querySelector("#city");
  const requestCity = document.querySelector("#request-city");
  const vehicleList = document.querySelector("#vehicle-types");

  try {
    const cities = await catalogService.listCities();
    for (const select of [estimateCity, requestCity]) {
      select.replaceChildren(new Option("Choose a configured city", ""));
      for (const city of cities) {
        select.add(new Option(`${city.name}, ${city.state}`, String(city.id)));
      }
    }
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
