export class LeadService {
  constructor(apiClient, authService) {
    this.apiClient = apiClient;
    this.authService = authService;
  }

  create(request, idempotencyKey) {
    return this.apiClient.post("/leads", request, {
      token: this.authService.getToken(),
      headers: { "Idempotency-Key": idempotencyKey },
    });
  }

  list() {
    return this.apiClient.get("/leads", this.authService.getToken());
  }
}
