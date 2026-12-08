import { ApiRequestError } from "./api-client.js";

export function messageFor(error) {
  if (error instanceof ApiRequestError) {
    if (error.status === 401) return "Your session has expired. Sign in again to continue.";
    return error.message;
  }
  if (error instanceof TypeError) {
    return "Could not reach the API. Check that the backend and database are running, then try again.";
  }
  return error instanceof Error ? error.message : "Something unexpected happened. Please try again.";
}

export function showFeedback(element, message, kind) {
  element.className = `feedback feedback-${kind}`;
  element.textContent = message;
  element.hidden = false;
}

export function clearFeedback(element) {
  element.className = "feedback";
  element.textContent = "";
  element.hidden = true;
}
