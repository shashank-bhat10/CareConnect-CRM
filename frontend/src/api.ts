export type Row = { id: number; [key: string]: any };
export const flatten = (row: any): Row =>
  row.fields ? { id: row.id, ...row.fields } : row;
export async function api(path: string, options: RequestInit = {}) {
  const response = await fetch(
    `${import.meta.env.VITE_API_URL || ""}/api${path}`,
    {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(sessionStorage.getItem("token")
          ? { Authorization: `Bearer ${sessionStorage.getItem("token")}` }
          : {}),
        ...options.headers,
      },
    },
  );
  const contentType = response.headers.get("Content-Type") || "";
  const body = contentType.includes("application/json")
    ? await response.json()
    : {
        message: response.ok
          ? "Unexpected response format"
          : "The service could not process this request. Check the connection and allowed frontend origin.",
      };
  if (!response.ok) {
    if (response.status === 401) {
      sessionStorage.removeItem("token");
      window.dispatchEvent(new Event("auth-expired"));
    }
    throw new Error(
      body.message +
        (body.errors
          ? ": " +
            Object.entries(body.errors)
              .map(([k, v]) => `${k}: ${v}`)
              .join("; ")
          : ""),
    );
  }
  return body;
}
export const send = (method: string, body: any) => ({
  method,
  body: JSON.stringify(body),
});
