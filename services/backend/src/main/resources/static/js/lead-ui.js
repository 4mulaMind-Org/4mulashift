import { clearFeedback, messageFor, showFeedback } from "./feedback.js";
import { LeadHistoryUi } from "./lead-history-ui.js";

export function mountLeadFlow(leadService, authService) {
  const form = document.querySelector("#lead-form");
  const fields = document.querySelector("#lead-fields");
  const formOutput = document.querySelector("#lead-result");
  const history = new LeadHistoryUi(
    document.querySelector("#lead-history"),
    document.querySelector("#lead-history-status"),
  );
  const submitButton = form.querySelector('button[type="submit"]');
  const submitLabel = submitButton.querySelector(".button-label");
  const locationButton = document.querySelector("#use-current-location");
  const pickupAddress = document.querySelector("#pickup-address");

  locationButton.addEventListener("click", () => {
    if (!navigator.geolocation) {
      showFeedback(formOutput, "This browser does not support location access.", "error");
      return;
    }

    clearFeedback(formOutput);
    locationButton.disabled = true;
    locationButton.textContent = "Getting your location…";
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => {
        pickupAddress.value = `Current location: ${coords.latitude.toFixed(6)}, ${coords.longitude.toFixed(6)}`;
        locationButton.disabled = false;
        locationButton.textContent = "Use my current location";
      },
      (error) => {
        const message = error.code === 1
          ? "Location permission was denied. Allow location access in your browser and try again."
          : error.code === 3
            ? "Location lookup timed out. Please try again."
            : "Your current location is unavailable. Please enter the pickup address manually.";
        showFeedback(formOutput, message, "error");
        locationButton.disabled = false;
        locationButton.textContent = "Use my current location";
      },
      { enableHighAccuracy: true, timeout: 10000, maximumAge: 60000 },
    );
  });

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const values = new FormData(form);
    const pickupCity = form.querySelector("#pickup-city").selectedOptions[0].textContent;
    const pickupState = form.querySelector("#pickup-state").value;
    const destinationCity = form.querySelector("#destination-city").selectedOptions[0].textContent;
    const destinationState = form.querySelector("#destination-state").value;
    const request = {
      cityId: Number(values.get("cityId")),
      pickupAddress: `${pickupCity}, ${pickupState} — ${values.get("pickupAddress").trim()}`,
      dropAddress: `${destinationCity}, ${destinationState} — ${values.get("dropAddress").trim()}`,
      moveDate: values.get("moveDate"),
      volumeCft: Number(values.get("volumeCft")),
      weightKg: Number(values.get("weightKg")),
    };

    clearFeedback(formOutput);
    submitButton.disabled = true;
    submitLabel.textContent = "Saving your request…";
    try {
      const lead = await leadService.create(request, crypto.randomUUID());
      form.reset();
      showFeedback(
        formOutput,
        `Request #${lead.id} saved as ${lead.status}; the suggested vehicle is ${lead.requiredVehicleType}.`,
        "success",
      );
      await history.load(leadService);
    } catch (error) {
      showFeedback(formOutput, messageFor(error), "error");
    } finally {
      submitButton.disabled = false;
      submitLabel.textContent = "Save move request";
    }
  });

  return {
    async setUser(user) {
      fields.disabled = !user;
      if (user?.role === "CUSTOMER") {
        await history.load(leadService);
      } else {
        history.clear(user
          ? "Move requests are available to customer accounts."
          : "Sign in as a customer to see saved requests.");
      }
    },
  };
}
