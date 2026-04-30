const apiBase = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api";
export const defaultUserEmail = "demo@local.dev";

export async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${apiBase}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      "X-User-Email": defaultUserEmail,
      ...(init?.headers ?? {})
    }
  });
  if (!response.ok) {
    throw new Error(`Request failed: ${response.status}`);
  }
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T);
}

export function shareLink(path: string) {
  const absolute = `${window.location.origin}${path}`;
  navigator.clipboard.writeText(absolute);
  return absolute;
}
