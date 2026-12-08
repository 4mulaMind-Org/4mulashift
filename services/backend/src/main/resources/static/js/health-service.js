export class HealthService {
  async check() {
    const response = await fetch("/actuator/health");
    const health = response.ok ? await response.json() : null;
    return response.ok && health?.status === "UP";
  }
}
