import { messageFor } from "./feedback.js";

export class LeadHistoryUi {
  constructor(container, statusElement) {
    this.container = container;
    this.statusElement = statusElement;
  }

  async load(leadService) {
    this.container.replaceChildren();
    this.statusElement.textContent = "Loading your saved requests…";
    try {
      const leads = await leadService.list();
      this.statusElement.textContent = leads.length ? "" : "No saved move requests yet.";
      for (const lead of leads) {
        this.container.append(this.createCard(lead));
      }
    } catch (error) {
      this.statusElement.textContent = messageFor(error);
    }
  }

  clear(message) {
    this.container.replaceChildren();
    this.statusElement.textContent = message;
  }

  createCard(lead) {
    const card = document.createElement("article");
    card.className = "lead-history-card";
    const title = document.createElement("strong");
    title.textContent = `${lead.requiredVehicleType} · ${lead.status}`;
    const date = document.createElement("span");
    date.textContent = new Intl.DateTimeFormat(undefined, { dateStyle: "medium" })
      .format(new Date(`${lead.moveDate}T00:00:00`));
    const route = document.createElement("p");
    route.textContent = `${lead.pickupAddress} → ${lead.dropAddress}`;
    const details = document.createElement("small");
    details.textContent = `${lead.volumeCft} CFT · ${Number(lead.weightKg).toLocaleString()} kg`;
    card.append(title, date, route, details);
    return card;
  }
}
