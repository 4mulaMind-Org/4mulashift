const API_ROOT = "/api/v1";

export class ApiRequestError extends Error {
  constructor(status, body) {
    const details = Array.isArray(body?.details) ? body.details.join(" ") : "";
    super([body?.message || `Request failed with status ${status}.`, details].filter(Boolean).join(" "));
    this.name = "ApiRequestError";
    this.status = status;
    this.code = body?.code;
  }
}

export class ApiClient {
  async request(path, { token, ...options } = {}) {
    const headers = new Headers(options.headers);
    if (options.body && !headers.has("Content-Type")) {
      headers.set("Content-Type", "application/json");
    }
    if (token) {
      headers.set("Authorization", `Bearer ${token}`);
    }

    const response = await fetch(`${API_ROOT}${path}`, { ...options, headers });
    const responseText = await response.text();
    let body = null;
    if (responseText) {
      try {
        body = JSON.parse(responseText);
      } catch {
        throw new Error("The API returned an unreadable response.");
      }
    }
    if (!response.ok) {
      throw new ApiRequestError(response.status, body);
    }
    return body;
  }

  get(path, token) {
    return this.request(path, { token });
  }

  post(path, body, { token, headers } = {}) {
    return this.request(path, {
      method: "POST",
      body: JSON.stringify(body),
      token,
      headers,
    });
  }
}
