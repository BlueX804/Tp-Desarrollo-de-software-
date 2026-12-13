// Tipos y reglas compartidas por las pantallas de preguntas (CU 20, 21, 22 y 23).
// Reflejan los DTO del paquete com.capitalhumano.pregunta del backend.

export type CompetenciaItem = { id: number; codigo: string; nombre: string };
export type FactorItem = { id: number; codigo: string; nombre: string; nroOrden: number };

/** PreguntaResumenDTO: una fila de la grilla del CU 20. */
export type PreguntaResumen = {
  id: number;
  nombre: string;
  texto: string;
  nombreCompetencia: string;
  nombreFactor: string;
  fechaModificacion: string;
};

/** OpcionPreguntaDTO: una fila de la grilla de opciones del formulario. */
export type OpcionPregunta = { ordenVisualizacion: number; ponderacion: number; texto: string };

/** PreguntaDetalleDTO: lo que devuelven el alta, la modificación y GET /api/preguntas/{id}. */
export type PreguntaDetalle = {
  id: number;
  idCompetencia: number;
  nombreCompetencia: string;
  idFactor: number;
  nombreFactor: string;
  nombre: string;
  texto: string;
  descripcion: string | null;
  tipo: "OPCION_SIMPLE" | "OPCION_MULTIPLE";
  opciones: OpcionPregunta[];
};

/** Criterios de búsqueda del CU 20 (como texto, tal cual están en los campos). */
export type CriteriosBusqueda = { idCompetencia: string; idFactor: string; nombre: string };

/** Observación de los CU 21 y 22: las ponderaciones son 0 o positivas y suman 10. */
export const SUMA_PONDERACIONES = 10;

/** Mínimo de opciones por pregunta (diagrama de clases: Pregunta 1 *-- 2..* Opcion). */
export const MINIMO_OPCIONES = 2;

// Al volver de un alta, una modificación o una baja, el CU 20 "actualiza la grilla":
// se guardan los últimos criterios para repetir la búsqueda al volver a la pantalla.
const CLAVE_CRITERIOS = "preguntas:criterios";

export function guardarCriterios(criterios: CriteriosBusqueda) {
  sessionStorage.setItem(CLAVE_CRITERIOS, JSON.stringify(criterios));
}

export function leerCriterios(): CriteriosBusqueda | null {
  const guardado = sessionStorage.getItem(CLAVE_CRITERIOS);
  if (!guardado) return null;
  try {
    return JSON.parse(guardado) as CriteriosBusqueda;
  } catch {
    return null;
  }
}

export function hayCriterios(criterios: CriteriosBusqueda) {
  return criterios.idCompetencia !== "" || criterios.idFactor !== "" || criterios.nombre.trim() !== "";
}

export function rutaBusqueda(criterios: CriteriosBusqueda) {
  const parametros = new URLSearchParams();
  if (criterios.idCompetencia) parametros.set("idCompetencia", criterios.idCompetencia);
  if (criterios.idFactor) parametros.set("idFactor", criterios.idFactor);
  if (criterios.nombre.trim()) parametros.set("nombre", criterios.nombre.trim());
  return `/api/preguntas?${parametros}`;
}
