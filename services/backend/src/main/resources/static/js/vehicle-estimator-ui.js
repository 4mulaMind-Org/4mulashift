import { clearFeedback, messageFor, showFeedback } from "./feedback.js";

export function mountVehicleEstimator(catalogService) {
  document.querySelector("#estimate-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const button = form.querySelector("button");
    const label = button.querySelector(".button-label");
    const output = document.querySelector("#estimate-result");
    const values = new FormData(form);
    const volumeCft = Number(values.get("volume"));
    const weightKg = Number(values.get("weight"));

    clearFeedback(output);
    button.disabled = true;
    label.textContent = "Finding a match…";
    try {
      const vehicle = await catalogService.matchVehicle(volumeCft, weightKg);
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
}
