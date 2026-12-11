import Link from "next/link";
import BarraSuperior from "./BarraSuperior";
import MenuPrincipal from "./MenuPrincipal";
import { AREAS_CASOS, CASOS_EN_PROCESO, rutaCasoEnProceso, type CasoEnProceso } from "../lib/casosEnProceso";
import styles from "./PantallasEnProceso.module.css";

function Catalogo() {
  return (
    <>
      <p className={styles.eyebrow}>ESTADO DEL SISTEMA</p>
      <h1>Funcionalidades en desarrollo</h1>
      <p className={styles.intro}>Estas pantallas anticipan funcionalidades que todavía no están disponibles. Los enlaces muestran su estado y el diseño previsto; no ejecutan operaciones.</p>
      <div className={styles.catalog}>
        {AREAS_CASOS.map((area) => {
          const casos = CASOS_EN_PROCESO.filter((caso) => caso.area === area.id);
          return (
            <section className={styles.catalogSection} aria-labelledby={`area-${area.id}`} key={area.id}>
              <div className={styles.catalogHeading}>
                <h2 id={`area-${area.id}`}>{area.titulo}</h2>
                <p>{area.descripcion}</p>
              </div>
              <div className={styles.caseList}>
                {casos.map((caso) => (
                  <Link className={styles.caseCard} href={rutaCasoEnProceso(caso)} key={caso.codigo}>
                    <span className={styles.caseCopy}>
                      <strong>{caso.titulo}</strong>
                      <small>{caso.descripcion}</small>
                    </span>
                    <span className={styles.status}>En desarrollo</span>
                    <span className={styles.cardArrow} aria-hidden="true">→</span>
                  </Link>
                ))}
              </div>
            </section>
          );
        })}
      </div>
    </>
  );
}

function AvisoEnProceso() {
  return (
    <div className={styles.notice} role="status">
      <span className={styles.noticeIcon} aria-hidden="true">i</span>
      <div>
        <strong>Funcionalidad en proceso</strong>
        <p>La pantalla es una vista previa del flujo previsto. Todavía no consulta ni modifica información del sistema.</p>
      </div>
    </div>
  );
}

function VistaOrdenMerito() {
  return (
    <section className={styles.preview} aria-label="Vista previa del orden de mérito">
      <div className={styles.previewHeading}>
        <div><h2>Búsqueda de puestos</h2><p>Seleccioná un puesto para preparar su orden de mérito.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Filtros de búsqueda previstos">
        <div className={styles.filters}>
          <label>Código<input placeholder="Código del puesto" /></label>
          <label>Nombre del puesto<input placeholder="Nombre del puesto" /></label>
          <label>Empresa<input placeholder="Nombre de la empresa" /></label>
        </div>
        <div className={styles.buttons}>
          <button className={styles.primaryButton} type="button">Buscar</button>
          <button className={styles.secondaryButton} type="button">Cancelar</button>
        </div>
      </fieldset>

      <div className={styles.tableHeading}>
        <div><h3>Puestos coincidentes</h3><p>Los resultados aparecerán al habilitarse la búsqueda.</p></div>
      </div>
      <div className={styles.tableWrap}>
        <table>
          <thead><tr><th>Código</th><th>Nombre del puesto</th><th>Empresa</th><th>Candidatos</th><th>Evaluaciones completas</th><th>Acción</th></tr></thead>
          <tbody><tr><td className={styles.emptyCell} colSpan={6}>La lista de puestos estará disponible cuando se implemente esta funcionalidad.</td></tr></tbody>
        </table>
      </div>

      <div className={styles.reportPreview}>
        <h3>El reporte previsto incluirá</h3>
        <div className={styles.reportColumns}>
          <div><strong>Orden de mérito</strong><span>Candidatos con cuestionarios completos que alcanzaron las ponderaciones mínimas, ordenados por puntaje.</span></div>
          <div><strong>Otros estados</strong><span>Candidatos incompletos o que no alcanzaron las ponderaciones mínimas.</span></div>
        </div>
        <div className={styles.reportFields}>Tipo de documento · N.º de documento · Apellido · Nombre · Puntaje obtenido · Datos adicionales</div>
        <button className={styles.secondaryButton} type="button" disabled>Imprimir reporte</button>
      </div>
    </section>
  );
}

function VistaGestionPuestos() {
  return (
    <section className={styles.preview} aria-label="Vista previa de gestión de puestos">
      <div className={styles.previewHeading}>
        <div><h2>Puestos o funciones</h2><p>Buscá y administrá los puestos registrados.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Filtros de puestos previstos">
        <div className={styles.filters}>
          <label>Empresa<input placeholder="Nombre de la empresa" /></label>
          <label>Puesto<input placeholder="Nombre del puesto" /></label>
          <label>Código<input placeholder="Código" /></label>
        </div>
        <div className={styles.buttons}>
          <button className={styles.primaryButton} type="button">Buscar</button>
          <button className={styles.secondaryButton} type="button">Limpiar</button>
          <button className={styles.secondaryButton} type="button">Nuevo puesto</button>
        </div>
      </fieldset>
      <div className={styles.tableWrap}>
        <table>
          <thead><tr><th>Código</th><th>Puesto o función</th><th>Empresa</th><th>Acciones</th></tr></thead>
          <tbody><tr><td className={styles.emptyCell} colSpan={4}>Los puestos aparecerán al habilitarse la búsqueda.</td></tr></tbody>
        </table>
      </div>
      <p className={styles.previewFootnote}>Las acciones para modificar o dar de baja y la paginación estarán disponibles en la versión funcional.</p>
    </section>
  );
}

function VistaAltaPuesto() {
  return (
    <section className={styles.preview} aria-label="Vista previa de alta de puesto">
      <div className={styles.previewHeading}>
        <div><h2>Datos del puesto o función</h2><p>Completá la información y asociá al menos una competencia.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Formulario de puesto previsto">
        <div className={styles.filters}>
          <label>Código<input placeholder="Código del puesto" /></label>
          <label>Nombre<input placeholder="Nombre del puesto" /></label>
          <label>Empresa<input placeholder="Seleccionar empresa" /></label>
          <label className={styles.fullWidth}>Descripción<textarea rows={3} placeholder="Descripción de la función" /></label>
        </div>
        <div className={styles.tableHeading}>
          <div><h3>Competencias requeridas</h3><p>La ponderación de cada competencia se define entre 0 y 10.</p></div>
          <button className={styles.secondaryButton} type="button">Agregar competencia</button>
        </div>
        <div className={styles.tableWrap}>
          <table><thead><tr><th>Competencia</th><th>Ponderación</th><th>Acción</th></tr></thead>
            <tbody><tr><td className={styles.emptyCell} colSpan={3}>Todavía no se agregaron competencias.</td></tr></tbody>
          </table>
        </div>
        <div className={styles.buttons}>
          <button className={styles.secondaryButton} type="button">Cancelar</button>
          <button className={styles.primaryButton} type="button">Aceptar</button>
        </div>
      </fieldset>
    </section>
  );
}

function VistaGestionPreguntas() {
  return (
    <section className={styles.preview} aria-label="Vista previa de gestión de preguntas">
      <div className={styles.previewHeading}>
        <div><h2>Preguntas</h2><p>Filtrá las preguntas por competencia, factor o nombre.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Filtros de preguntas previstos">
        <div className={styles.filters}>
          <label>Competencia<input placeholder="Seleccionar competencia" /></label>
          <label>Factor<input placeholder="Seleccionar factor" /></label>
          <label>Pregunta<input placeholder="Nombre de la pregunta" /></label>
        </div>
        <div className={styles.buttons}>
          <button className={styles.primaryButton} type="button">Buscar</button>
          <button className={styles.secondaryButton} type="button">Limpiar</button>
          <button className={styles.secondaryButton} type="button">Nueva pregunta</button>
        </div>
      </fieldset>
      <div className={styles.tableWrap}>
        <table><thead><tr><th>Pregunta</th><th>Competencia</th><th>Factor</th><th>Acciones</th></tr></thead>
          <tbody><tr><td className={styles.emptyCell} colSpan={4}>Las preguntas aparecerán al habilitarse la búsqueda.</td></tr></tbody>
        </table>
      </div>
      <p className={styles.previewFootnote}>La edición, la baja y la paginación forman parte del flujo previsto.</p>
    </section>
  );
}

function VistaAltaPregunta() {
  return (
    <section className={styles.preview} aria-label="Vista previa de alta de pregunta">
      <div className={styles.previewHeading}>
        <div><h2>Nueva pregunta</h2><p>Asociá la pregunta a una competencia y a un factor.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Formulario de pregunta previsto">
        <div className={styles.filters}>
          <label>Competencia<input placeholder="Seleccionar competencia" /></label>
          <label>Factor<input placeholder="Seleccionar factor" /></label>
          <label>Nombre<input placeholder="Nombre de la pregunta" /></label>
          <label className={styles.fullWidth}>Enunciado<textarea rows={3} placeholder="Escribí el texto de la pregunta" /></label>
          <label className={styles.fullWidth}>Descripción<textarea rows={2} placeholder="Descripción opcional" /></label>
          <label>Tipo de respuesta<input placeholder="Seleccionar tipo" /></label>
        </div>
        <div className={styles.tableHeading}>
          <div><h3>Opciones de respuesta</h3><p>Para opción simple, las ponderaciones deben sumar 10.</p></div>
          <button className={styles.secondaryButton} type="button">Agregar opción</button>
        </div>
        <div className={styles.tableWrap}>
          <table><thead><tr><th>Opción</th><th>Ponderación</th><th>Acción</th></tr></thead>
            <tbody><tr><td className={styles.emptyCell} colSpan={3}>Agregá las opciones que correspondan.</td></tr></tbody>
          </table>
        </div>
        <div className={styles.buttons}>
          <button className={styles.secondaryButton} type="button">Cancelar</button>
          <button className={styles.primaryButton} type="button">Aceptar</button>
        </div>
      </fieldset>
    </section>
  );
}

function VistaBajaPregunta() {
  return (
    <section className={`${styles.preview} ${styles.confirmationPreview}`} aria-label="Vista previa de confirmación de baja">
      <span className={styles.confirmationIcon} aria-hidden="true">!</span>
      <span className={styles.previewTag}>Vista previa</span>
      <h2>Dar de baja pregunta</h2>
      <p>Se mostrará una confirmación antes de dar de baja la pregunta seleccionada.</p>
      <div className={styles.confirmationBox}>¿Confirmás que querés dar de baja esta pregunta?</div>
      <div className={styles.buttons}>
        <button className={styles.secondaryButton} type="button" disabled>Cancelar</button>
        <button className={styles.dangerButton} type="button" disabled>Confirmar baja</button>
      </div>
    </section>
  );
}

function VistaEvaluarCandidato() {
  return (
    <section className={styles.preview} aria-label="Vista previa de evaluación de candidato">
      <div className={styles.previewHeading}>
        <div><h2>Preparar evaluación</h2><p>Seleccioná el puesto y los candidatos que participarán.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Configuración de evaluación prevista">
        <div className={styles.filters}>
          <label>Empresa<input placeholder="Seleccionar empresa" /></label>
          <label>Puesto o función<input placeholder="Seleccionar puesto" /></label>
          <label>Evaluación<input placeholder="Nombre de la evaluación" /></label>
        </div>
        <div className={styles.evaluationColumns}>
          <div className={styles.selectionPanel}>
            <h3>Candidatos disponibles</h3>
            <div className={styles.placeholderRow}>Buscar y seleccionar candidatos</div>
            <div className={styles.placeholderRow}>Los candidatos disponibles aparecerán acá.</div>
          </div>
          <div className={styles.selectionPanel}>
            <h3>Datos del puesto</h3>
            <div className={styles.placeholderRow}>Empresa y competencias requeridas</div>
            <p className={styles.previewFootnote}>Se informarán las condiciones para iniciar la evaluación.</p>
          </div>
        </div>
        <div className={styles.buttons}>
          <button className={styles.secondaryButton} type="button">Cancelar</button>
          <button className={styles.primaryButton} type="button">Iniciar evaluación</button>
        </div>
      </fieldset>
      <p className={styles.previewFootnote}>El flujo podrá informar cuestionarios activos o competencias que no cumplan las condiciones de evaluación.</p>
    </section>
  );
}

function VistaCompletarCuestionario() {
  return (
    <section className={styles.preview} aria-label="Vista previa del cuestionario">
      <div className={styles.previewHeading}>
        <div><h2>Cuestionario de evaluación</h2><p>Vista prevista para el candidato.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <div className={styles.questionnaireIntro}>
        <h3>Antes de comenzar</h3>
        <p>Leé las instrucciones de la evaluación. El cuestionario tendrá tiempo limitado y las respuestas requeridas deberán completarse.</p>
        <div className={styles.timer}>Tiempo disponible: --:--</div>
        <button className={styles.primaryButton} type="button" disabled>Comenzar cuestionario</button>
      </div>
      <div className={styles.questionBlock}>
        <div className={styles.tableHeading}><div><h3>Bloque de preguntas</h3><p>Pregunta de ejemplo · respuesta obligatoria</p></div><span className={styles.status}>No iniciado</span></div>
        <div className={styles.placeholderRow}>El enunciado y las opciones de respuesta aparecerán durante la evaluación.</div>
        <div className={styles.buttons}>
          <button className={styles.secondaryButton} type="button" disabled>Anterior</button>
          <button className={styles.primaryButton} type="button" disabled>Siguiente</button>
        </div>
      </div>
      <p className={styles.previewFootnote}>El cierre y los avisos por tiempo agotado o respuestas incompletas estarán disponibles en la versión funcional.</p>
    </section>
  );
}

function VistaReporteComparativo() {
  return (
    <section className={styles.preview} aria-label="Vista previa del reporte comparativo">
      <div className={styles.previewHeading}>
        <div><h2>Reporte comparativo</h2><p>Elegí una empresa y un puesto para consultar las evaluaciones.</p></div>
        <span className={styles.previewTag}>Vista previa</span>
      </div>
      <fieldset className={styles.disabledForm} disabled aria-label="Filtros del reporte previstos">
        <div className={styles.filters}>
          <label>Empresa<input placeholder="Seleccionar empresa" /></label>
          <label>Puesto o función<input placeholder="Seleccionar puesto" /></label>
          <label>Candidato<input placeholder="Seleccionar candidato" /></label>
        </div>
        <div className={styles.buttons}>
          <button className={styles.primaryButton} type="button">Buscar</button>
          <button className={styles.secondaryButton} type="button">Cancelar</button>
        </div>
      </fieldset>
      <div className={styles.evaluationColumns}>
        <div className={styles.selectionPanel}>
          <h3>Candidatos evaluados</h3>
          <div className={styles.placeholderRow}>Los candidatos del puesto aparecerán acá.</div>
        </div>
        <div className={styles.selectionPanel}>
          <h3>Comparación por competencia</h3>
          <div className={styles.comparisonLegend}><span>Requerido</span><span>Obtenido</span><span>Diferencia</span></div>
          <div className={styles.chartPlaceholder} aria-label="Gráfico comparativo previsto"><span /><span /><span /></div>
        </div>
      </div>
      <div className={styles.tableWrap}>
        <table><thead><tr><th>Competencia</th><th>Requerido</th><th>Obtenido</th><th>Diferencia</th></tr></thead>
          <tbody><tr><td className={styles.emptyCell} colSpan={4}>Seleccioná un candidato para ver sus resultados.</td></tr></tbody>
        </table>
      </div>
      <div className={styles.buttons}>
        <button className={styles.secondaryButton} type="button" disabled>Imprimir</button>
        <button className={styles.secondaryButton} type="button" disabled>Cancelar</button>
      </div>
    </section>
  );
}

function DetalleCaso({ caso }: { caso: CasoEnProceso }) {
  return (
    <>
      <div className={styles.detailHeading}>
        <div>
          <p className={styles.eyebrow}>FUNCIONALIDAD EN PROCESO</p>
          <h1>{caso.titulo}</h1>
          <p className={styles.intro}>{caso.descripcion}</p>
        </div>
        <Link className={styles.backLink} href="/funcionalidades-en-proceso">← Ver todos los casos</Link>
      </div>
      <AvisoEnProceso />
      {caso.codigo === "CU028" && <VistaOrdenMerito />}
      {caso.codigo === "CU008" && <VistaGestionPuestos />}
      {caso.codigo === "CU009" && <VistaAltaPuesto />}
      {caso.codigo === "CU020" && <VistaGestionPreguntas />}
      {caso.codigo === "CU021" && <VistaAltaPregunta />}
      {caso.codigo === "CU023" && <VistaBajaPregunta />}
      {caso.codigo === "CU025" && <VistaEvaluarCandidato />}
      {caso.codigo === "CU026" && <VistaCompletarCuestionario />}
      {caso.codigo === "CU027" && <VistaReporteComparativo />}
      {!["CU008", "CU009", "CU020", "CU021", "CU023", "CU025", "CU026", "CU027", "CU028"].includes(caso.codigo) && (
        <section className={styles.genericPreview}>
          <span className={styles.genericIcon} aria-hidden="true">◷</span>
          <div>
            <h2>Pantalla en preparación</h2>
            <p>El diseño y las acciones de este caso de uso se habilitarán en una próxima versión.</p>
            <p className={styles.scope}>{caso.descripcion}</p>
          </div>
        </section>
      )}
    </>
  );
}

export default function PantallasEnProceso({ caso }: { caso?: CasoEnProceso }) {
  const pagina = caso ? caso.titulo : "Casos en desarrollo";

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath={caso ? rutaCasoEnProceso(caso) : "/funcionalidades-en-proceso"} />
      <main className={styles.main}>
        <BarraSuperior pagina={pagina} />
        <div className={styles.content}>
          {caso ? <DetalleCaso caso={caso} /> : <Catalogo />}
        </div>
      </main>
    </div>
  );
}
