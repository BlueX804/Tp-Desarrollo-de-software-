// Tipos y llamadas a la API del CU 28 (Emitir orden de mérito).
import { apiGet } from "./http";

export type EmpresaFiltro = { id: number; nombre: string };
export type PuestoFiltro = { id: number; codigo: string; nombre: string; idEmpresa: number };
export type FiltrosOrdenMerito = { empresas: EmpresaFiltro[]; puestos: PuestoFiltro[] };

export type PuestoOrdenMerito = {
  id: number;
  codigo: string;
  nombre: string;
  idEmpresa: number;
  empresa: string;
  candidatos: number;
  evaluacionesCompletadas: number;
};

export type Pagina<T> = {
  contenido: T[];
  /** Base 0. */
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
};

export type EvaluacionOrdenMerito = {
  id: number;
  codigo: string;
  fechaCreacion: string;
  candidatos: number;
  evaluacionesCompletadas: number;
};

export type EstadoCuestionario = "ACTIVO" | "EN_PROCESO" | "COMPLETADO" | "INCOMPLETO" | "SIN_CONTESTAR";

export type CandidatoResultado = {
  nombre: string;
  apellido: string;
  tipoDocumento: string;
  nroDocumento: string;
  nroCandidato: string;
  estado: EstadoCuestionario;
  puntaje: number | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  cantidadAccesos: number;
};

export type ReporteOrdenMerito = {
  idPuesto: number;
  codigoPuesto: string;
  nombreEmpresa: string;
  nombrePuesto: string;
  emitidoPor: string;
  fechaEmision: string;
  candidatosDentroDeOrden: CandidatoResultado[];
  candidatosFueraDeOrden: CandidatoResultado[];
  candidatosActivos: CandidatoResultado[];
  candidatosEnProceso: CandidatoResultado[];
  candidatosIncompletos: CandidatoResultado[];
  candidatosSinContestar: CandidatoResultado[];
};

export type FiltroBusqueda = { idEmpresa: string; idPuesto: string; codigo: string };

const BASE = "/api/reportes/orden-merito";

function consulta(parametros: Record<string, string | number | undefined>): string {
  const q = new URLSearchParams();
  Object.entries(parametros).forEach(([clave, valor]) => {
    if (valor !== undefined && valor !== "") q.set(clave, String(valor));
  });
  const texto = q.toString();
  return texto ? `?${texto}` : "";
}

export const ordenMeritoApi = {
  filtros: () => apiGet<FiltrosOrdenMerito>(`${BASE}/filtros`),

  puestos: (filtro: FiltroBusqueda, pagina: number, tamanio: number) =>
    apiGet<Pagina<PuestoOrdenMerito>>(
      `${BASE}/puestos${consulta({
        idEmpresa: filtro.idEmpresa,
        idPuesto: filtro.idPuesto,
        codigo: filtro.codigo.trim(),
        pagina,
        tamanio,
      })}`,
    ),

  evaluaciones: (idPuesto: number) => apiGet<EvaluacionOrdenMerito[]>(`${BASE}/puestos/${idPuesto}/evaluaciones`),

  reporte: (idPuesto: number, idEvaluacion?: number) =>
    apiGet<ReporteOrdenMerito>(`${BASE}/puestos/${idPuesto}/reporte${consulta({ idEvaluacion })}`),
};

// ---------- formatos (se trabaja sobre el texto ISO para que la zona horaria no corra la fecha) ----------

const FECHA = /^(\d{4})-(\d{2})-(\d{2})(?:T(\d{2}):(\d{2}))?/;

/** "2026-10-01" → "01/10/26". Sin dato devuelve "-". */
export function fechaCorta(iso: string | null | undefined): string {
  const m = iso ? FECHA.exec(iso) : null;
  return m ? `${m[3]}/${m[2]}/${m[1].slice(2)}` : "-";
}

/** "2026-06-05T16:31:00" → "05/06/2026 - 16:31". */
export function fechaHora(iso: string | null | undefined): string {
  const m = iso ? FECHA.exec(iso) : null;
  if (!m) return "-";
  return `${m[3]}/${m[2]}/${m[1]}${m[4] ? ` - ${m[4]}:${m[5]}` : ""}`;
}

const NUMERO = new Intl.NumberFormat("es-AR", { maximumFractionDigits: 2 });

/** 8.5 → "8,5"; null → "-". */
export function numero(valor: number | null | undefined): string {
  return valor === null || valor === undefined ? "-" : NUMERO.format(valor);
}
