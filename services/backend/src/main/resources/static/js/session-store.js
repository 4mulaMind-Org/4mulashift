const TOKEN_KEY = "4mulashift.access-token";

export class SessionStore {
  getToken() {
    return sessionStorage.getItem(TOKEN_KEY);
  }

  saveToken(token) {
    sessionStorage.setItem(TOKEN_KEY, token);
  }

  clear() {
    sessionStorage.removeItem(TOKEN_KEY);
  }
}
