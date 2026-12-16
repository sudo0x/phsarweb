type Method = "POST" | "PUT" | "DELETE";
type Request = <T>(
  url: string,
  options?: {
    method: Method;
    body?: object;
    headers: Record<string, string>;
    retry: 0;
  },
) => Promise<T>;

// Obtain a fresh token for each write, including after login and logout.
export function createMutation(request: Request) {
  return async function mutate<T = void>(
    url: string,
    body?: object,
    method: Method = "POST",
  ) {
    const { csrf } = await request<{ csrf: string }>("/api/session");
    return request<T>(url, {
      method,
      body,
      headers: { "X-CSRF-TOKEN": csrf },
      retry: 0,
    });
  };
}
