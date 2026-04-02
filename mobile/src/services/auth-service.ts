import { apiJson } from "./api-client";

export type AuthSession = {
  accessToken: string;
  tenantId: string;
  planCode: string;
};

export async function login(email: string, password: string) {
  return apiJson<AuthSession>("/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password })
  });
}
