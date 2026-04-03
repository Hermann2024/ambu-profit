import * as SecureStore from "expo-secure-store";
import { AuthSession } from "./auth-service";

const SESSION_KEY = "profitambu.mobile.session";

export async function loadStoredSession() {
  try {
    const rawValue = await SecureStore.getItemAsync(SESSION_KEY);
    if (!rawValue) {
      return null;
    }

    const parsed = JSON.parse(rawValue) as Partial<AuthSession>;
    if (!parsed.accessToken || !parsed.tenantId || !parsed.planCode) {
      return null;
    }

    return parsed as AuthSession;
  } catch {
    return null;
  }
}

export async function saveStoredSession(session: AuthSession) {
  await SecureStore.setItemAsync(SESSION_KEY, JSON.stringify(session));
}

export async function clearStoredSession() {
  await SecureStore.deleteItemAsync(SESSION_KEY);
}
