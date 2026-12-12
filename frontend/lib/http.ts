// Cliente HTTP mínimo (tipado) para hablar con la API. Reemplaza a lib/http.js.

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

/** Error con el formato común de la API (common.ErrorDTO del backend). */
export class ApiError extends Error {
  readonly status: number;
  readonly codigo: string;
  readonly detalles: string[];

  constructor(status: number, codigo: string, mensaje: string, detalles: string[] = []) {
    super(mensaje);
    this.name = "ApiError";
    this.status = status;
    this.codigo = codigo;
    this.detalles = detalles;
  }
}

type CuerpoError = { codigo?: string; mensaje?: string; detalles?: string[] } | null;
type Metodo = "GET" | "POST";

/** Convierte cualquier valor capturado en un catch en un mensaje legible. */
export function mensajeDeError(error: unknown, alternativo = "Ocurrió un error inesperado"): string {
  return error instanceof Error && error.message ? error.message : alternativo;
}

async function pedir<T>(metodo: Metodo, ruta: string, cuerpo?: unknown): Promise<T> {
  let res: Response;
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
    return (res.status === 204 ? undefined : await res.json()) as T;
  }
  if (res.status === 401) {
    throw new ApiError(401, "NO_AUTENTICADO", "La sesión no está iniciada o expiró");
  }
  const error = (await res.json().catch(() => null)) as CuerpoError;
  throw new ApiError(
    res.status,
    error?.codigo ?? "ERROR",
    error?.mensaje ?? "Ocurrió un error inesperado",
    error?.detalles ?? [],
  );
}

export const apiGet = <T>(ruta: string) => pedir<T>("GET", ruta);
export const apiPost = <T>(ruta: string, cuerpo?: unknown) => pedir<T>("POST", ruta, cuerpo);
