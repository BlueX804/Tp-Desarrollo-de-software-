// Cliente HTTP mínimo para hablar con la API.
// TODO: unificar con el cliente compartido que arme el integrante 1.

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Error con el formato común de la API (common.ErrorDTO del backend). */
export class ApiError extends Error {
  constructor(status, codigo, mensaje, detalles = []) {
    super(mensaje);
    this.status = status;
    this.codigo = codigo;
    this.detalles = detalles;
  }
}

async function pedir(metodo, ruta, cuerpo) {
  let res;
  try {
    res = await fetch(`${API_URL}${ruta}`, {
      method: metodo,
      credentials: "include", // manda la cookie de sesión (JSESSIONID)
      headers: cuerpo !== undefined ? { "Content-Type": "application/json" } : undefined,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined,
    });
  } catch {
    throw new ApiError(0, "SIN_CONEXION", "No se pudo conectar con el servidor");
  }

  if (res.ok) {
    return res.status === 204 ? undefined : await res.json();
  }
  if (res.status === 401) {
    throw new ApiError(401, "NO_AUTENTICADO", "La sesión no está iniciada o expiró");
  }
  const error = await res.json().catch(() => null);
  throw new ApiError(
    res.status,
    error?.codigo ?? "ERROR",
    error?.mensaje ?? "Ocurrió un error inesperado",
    error?.detalles ?? [],
  );
}

export const apiGet = (ruta) => pedir("GET", ruta);
export const apiPost = (ruta, cuerpo) => pedir("POST", ruta, cuerpo);
