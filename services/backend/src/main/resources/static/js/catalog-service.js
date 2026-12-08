export class CatalogService {
  constructor(apiClient) {
    this.apiClient = apiClient;
  }

  listCities() {
    return this.apiClient.get("/cities");
  }

  listVehicleTypes() {
    return this.apiClient.get("/vehicle-types");
  }

  matchVehicle(volumeCft, weightKg) {
    return this.apiClient.post("/vehicle-matches", { volumeCft, weightKg });
  }
}
