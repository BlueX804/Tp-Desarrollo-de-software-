const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

export type TipoDocumento = 'DNI' | 'LE' | 'LC' | 'PP';
export type EstadoCuestionario = 'ACTIVO' | 'EN_PROCESO' | 'COMPLETADO' | 'INCOMPLETO' | 'SIN_CONTESTAR';
export type TipoPregunta = 'OPCION_SIMPLE' | 'OPCION_MULTIPLE';

export interface ErrorDTO {
  codigo: string;
  mensaje: string;
  detalles?: string[];
}

export interface CandidatoResumenDTO {
  id: number;
  nroCandidato: number;
  tipoDocumento: TipoDocumento;
  nroDocumento: string;
  nombre: string;
  apellido: string;
  email: string;
}

export interface PaginaCandidatosDTO {
  contenido: CandidatoResumenDTO[];
  pagina: number;
  tamanio: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface CompetenciaRequeridaDTO {
  idCompetencia: number;
  nombre: string;
  ponderacionRequerida: number;
}

export interface PuestoEvaluacionDTO {
  id: number;
  codigo: string;
  nombre: string;
  empresa: string;
  competencias: CompetenciaRequeridaDTO[];
}

export interface CandidatoClaveDTO {
  idCuestionario: number;
  idCandidato: number;
  nroCandidato: number;
  tipoDocumento: TipoDocumento;
  nroDocumento: string;
  nombre: string;
  apellido: string;
  claveIngreso: string;
}

export interface EvaluacionCreadaDTO {
  idEvaluacion: number;
  codigoEvaluacion: string;
  puesto: string;
  empresa: string;
  fechaCreacion: string;
  duracionEnMinutos: number;
  cantPreguntasPorBloque: number;
  candidatos: CandidatoClaveDTO[];
}

export class ApiError extends Error {
  codigo?: string;
  detalles: string[];

  constructor(mensaje: string, codigo?: string, detalles: string[] = []) {
    super(mensaje);
    this.codigo = codigo;
    this.detalles = detalles;
  }
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    ...options,
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
  });

  if (!res.ok) {
    let errorMsg = `Error HTTP ${res.status}`;
    let codigo: string | undefined;
    let detalles: string[] = [];
    try {
      const err: ErrorDTO = await res.json();
      codigo = err.codigo;
      detalles = err.detalles || [];
      errorMsg = err.mensaje || errorMsg;
    } catch {
      // respuesta no JSON
    }
    throw new ApiError(errorMsg, codigo, detalles);
  }

  if (res.status === 204) {
    return undefined as T;
  }

  const text = await res.text();
  return (text ? JSON.parse(text) : undefined) as T;
}

export async function descargarExcelEvaluacion(idEvaluacion: number): Promise<void> {
  const res = await fetch(`${API_URL}/api/evaluaciones/${idEvaluacion}/exportar`, {
    method: 'GET',
    credentials: 'include',
  });
  if (!res.ok) {
    throw new ApiError(`No se pudo exportar el archivo Excel (HTTP ${res.status})`);
  }
  const blob = await res.blob();
  const disposition = res.headers.get('Content-Disposition');
  let filename = `evaluacion_${idEvaluacion}_claves.xls`;
  if (disposition && disposition.includes('filename=')) {
    filename = disposition.split('filename=')[1].replace(/"/g, '').trim();
  }
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(url);
}