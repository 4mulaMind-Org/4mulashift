import { clearFeedback, messageFor, showFeedback } from "./feedback.js";

export async function mountAuthForms(authService, onSessionChange) {
  const loginForm = document.querySelector("#login-form");
  const loginOutput = document.querySelector("#login-result");
  const registrationForm = document.querySelector("#registration-form");
  const registrationOutput = document.querySelector("#registration-result");
  const logoutButton = document.querySelector("#logout-button");
  const sessionStatus = document.querySelector("#session-status");

  const updateSession = async (user) => {
    sessionStatus.textContent = user ? `Signed in as ${user.name}` : "Not signed in";
    logoutButton.disabled = !authService.getToken();
    await onSessionChange(user);
  };

  loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const button = form.querySelector("button");
    const label = button.querySelector(".button-label");
    const credentials = Object.fromEntries(new FormData(form).entries());

    clearFeedback(loginOutput);
    button.disabled = true;
    label.textContent = "Signing in…";
    try {
      const user = await authService.login(credentials);
      form.reset();
      await updateSession(user);
      showFeedback(loginOutput, "You are signed in. Your move requests are ready.", "success");
    } catch (error) {
      showFeedback(loginOutput, messageFor(error), "error");
    } finally {
      button.disabled = false;
      label.textContent = "Sign in";
    }
  });

  registrationForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const form = event.currentTarget;
    const button = form.querySelector("button");
    const label = button.querySelector(".button-label");
    const profile = Object.fromEntries(new FormData(form).entries());

    clearFeedback(registrationOutput);
    button.disabled = true;
    label.textContent = "Creating account…";
    try {
      const user = await authService.register(profile);
      form.reset();
      showFeedback(registrationOutput, `Account created for ${user.name}. Sign in to continue.`, "success");
    } catch (error) {
      showFeedback(registrationOutput, messageFor(error), "error");
    } finally {
      button.disabled = false;
      label.textContent = "Create my account";
    }
  });

  logoutButton.addEventListener("click", async () => {
    authService.logout();
    clearFeedback(loginOutput);
    await updateSession(null);
    showFeedback(loginOutput, "You have signed out.", "success");
  });

  if (authService.getToken()) {
    try {
      await updateSession(await authService.getCurrentUser());
    } catch (error) {
      await updateSession(null);
      showFeedback(loginOutput, messageFor(error), "error");
    }
  } else {
    await updateSession(null);
  }
}
