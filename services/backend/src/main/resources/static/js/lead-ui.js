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
  const submitButton = form.querySelector("button");
  const submitLabel = submitButton.querySelector(".button-label");

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    const values = new FormData(form);
    const request = {
      cityId: Number(values.get("cityId")),
      pickupAddress: values.get("pickupAddress").trim(),
      dropAddress: values.get("dropAddress").trim(),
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
