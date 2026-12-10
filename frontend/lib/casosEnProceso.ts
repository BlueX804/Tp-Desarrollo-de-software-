export const AREAS_CASOS = [
  { id: "evaluaciones", titulo: "Evaluaciones", descripcion: "Candidatos y cuestionarios." },
  { id: "reportes", titulo: "Reportes", descripcion: "Resultados y comparaciones." },
  { id: "parametros", titulo: "Parámetros del sistema", descripcion: "Puestos, competencias, factores y preguntas." },
] as const;

export type AreaCasoEnProceso = (typeof AREAS_CASOS)[number]["id"];

export const CASOS_EN_PROCESO = [
  { codigo: "CU007", slug: "cu007", area: "reportes", titulo: "Exportar resultados", descripcion: "Consulta y exportación de los resultados de las evaluaciones realizadas." },
  { codigo: "CU008", slug: "cu008", area: "parametros", titulo: "Gestionar puestos o funciones", descripcion: "Búsqueda, listado y administración de puestos por código, nombre y empresa." },
  { codigo: "CU009", slug: "cu009", area: "parametros", titulo: "Dar de alta puesto o función", descripcion: "Carga de los datos del puesto, empresa y competencias requeridas." },
  { codigo: "CU010", slug: "cu010", area: "parametros", titulo: "Modificar puesto o función", descripcion: "Edición de los datos y las competencias asociadas a un puesto." },
  { codigo: "CU011", slug: "cu011", area: "parametros", titulo: "Dar de baja un puesto o función", descripcion: "Confirmación de la baja de un puesto o función existente." },
  { codigo: "CU012", slug: "cu012", area: "parametros", titulo: "Gestión de competencias", descripcion: "Consulta y administración de las competencias del sistema." },
  { codigo: "CU014", slug: "cu014", area: "parametros", titulo: "Modificar competencia", descripcion: "Edición de los datos de una competencia existente." },
  { codigo: "CU015", slug: "cu015", area: "parametros", titulo: "Dar de baja una competencia", descripcion: "Confirmación de la baja de una competencia existente." },
  { codigo: "CU016", slug: "cu016", area: "parametros", titulo: "Gestión de factores", descripcion: "Consulta y administración de los factores asociados a competencias." },
  { codigo: "CU017", slug: "cu017", area: "parametros", titulo: "Dar de alta factor", descripcion: "Carga de un nuevo factor para una competencia." },
  { codigo: "CU018", slug: "cu018", area: "parametros", titulo: "Modificar factor", descripcion: "Edición de los datos de un factor existente." },
  { codigo: "CU019", slug: "cu019", area: "parametros", titulo: "Dar de baja un factor", descripcion: "Confirmación de la baja de un factor existente." },
  { codigo: "CU020", slug: "cu020", area: "parametros", titulo: "Gestionar preguntas", descripcion: "Búsqueda, listado y administración de las preguntas del sistema." },
  { codigo: "CU021", slug: "cu021", area: "parametros", titulo: "Dar de alta pregunta", descripcion: "Carga de una pregunta, su competencia, factor y opciones de respuesta." },
  { codigo: "CU022", slug: "cu022", area: "parametros", titulo: "Modificar pregunta", descripcion: "Edición de los datos y las opciones de una pregunta existente." },
  { codigo: "CU023", slug: "cu023", area: "parametros", titulo: "Dar de baja una pregunta", descripcion: "Confirmación de la baja de una pregunta existente." },
  { codigo: "CU025", slug: "cu025", area: "evaluaciones", titulo: "Evaluar a un candidato", descripcion: "Selección de candidatos y configuración de una evaluación para un puesto." },
  { codigo: "CU026", slug: "cu026", area: "evaluaciones", titulo: "Completar cuestionario", descripcion: "Cuestionario del candidato con instrucciones, tiempo y validación de respuestas." },
  { codigo: "CU027", slug: "cu027", area: "reportes", titulo: "Emitir reporte comparativo", descripcion: "Comparación de resultados por candidato, puesto y competencia." },
  { codigo: "CU028", slug: "cu028", area: "reportes", titulo: "Emitir orden de mérito", descripcion: "Búsqueda de puestos, selección de evaluaciones y emisión del orden de mérito." },
  { codigo: "CU030", slug: "cu030", area: "parametros", titulo: "Modificar opción de respuesta", descripcion: "Edición de una opción de respuesta existente." },
  { codigo: "CU031", slug: "cu031", area: "parametros", titulo: "Dar de baja una opción de respuesta", descripcion: "Confirmación de la baja de una opción de respuesta." },
  { codigo: "CU032", slug: "cu032", area: "evaluaciones", titulo: "Finalizar cuestionarios", descripcion: "Finalización de cuestionarios de candidatos según el proceso de evaluación." },
  { codigo: "CU033", slug: "cu033", area: "parametros", titulo: "Generar pregunta con inteligencia artificial", descripcion: "Asistencia para proponer preguntas nuevas durante su creación." },
] as const;

export type CasoEnProceso = (typeof CASOS_EN_PROCESO)[number];

export function buscarCasoEnProceso(slug: string): CasoEnProceso | undefined {
  return CASOS_EN_PROCESO.find((caso) => caso.slug === slug.toLowerCase());
}

export function rutaCasoEnProceso(caso: CasoEnProceso): string {
  return caso.codigo === "CU028" ? "/orden-meritos" : `/funcionalidades-en-proceso/${caso.slug}`;
}
