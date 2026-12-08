export class AuthService {
  constructor(apiClient, sessionStore) {
    this.apiClient = apiClient;
    this.sessionStore = sessionStore;
  }

  async register(profile) {
    return this.apiClient.post("/auth/register", profile);
  }

  async login(credentials) {
    const session = await this.apiClient.post("/auth/login", credentials);
    this.sessionStore.saveToken(session.accessToken);
    return session.user;
  }

  async getCurrentUser() {
    const token = this.sessionStore.getToken();
    if (!token) return null;
    try {
      return await this.apiClient.get("/users/me", token);
    } catch (error) {
      if (error.status === 401) {
        this.sessionStore.clear();
      }
      throw error;
    }
  }

  getToken() {
    return this.sessionStore.getToken();
  }

  logout() {
    this.sessionStore.clear();
  }
}
