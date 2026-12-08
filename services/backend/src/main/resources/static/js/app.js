import { ApiClient } from "./api-client.js";
import { AuthService } from "./auth-service.js";
import { CatalogService } from "./catalog-service.js";
import { HealthService } from "./health-service.js";
import { LeadService } from "./lead-service.js";
import { SessionStore } from "./session-store.js";
import { mountAuthForms } from "./auth-ui.js";
import { mountCatalogUi } from "./catalog-ui.js";
import { mountLeadFlow } from "./lead-ui.js";
import { mountVehicleEstimator } from "./vehicle-estimator-ui.js";

async function showApiStatus(healthService) {
  const indicator = document.querySelector("#api-indicator");
  const label = document.querySelector("#api-status");
  try {
    const online = await healthService.check();
    indicator.classList.toggle("online", online);
    indicator.classList.toggle("offline", !online);
    label.textContent = online ? "Spring API connected" : "Spring API unavailable";
  } catch (error) {
    indicator.classList.add("offline");
    label.textContent = "Spring API unavailable";
    console.error("Could not check the Spring API health.", error);
  }
}

async function startApplication() {
  const apiClient = new ApiClient();
  const sessionStore = new SessionStore();
  const authService = new AuthService(apiClient, sessionStore);
  const catalogService = new CatalogService(apiClient);
  const healthService = new HealthService();
  const leadService = new LeadService(apiClient, authService);
  const leadFlow = mountLeadFlow(leadService, authService);
  mountVehicleEstimator(catalogService);

  await Promise.all([
    mountCatalogUi(catalogService),
    showApiStatus(healthService),
    mountAuthForms(authService, (user) => leadFlow.setUser(user)),
  ]);
}

startApplication().catch((error) => {
  console.error("Could not initialize the application.", error);
});
