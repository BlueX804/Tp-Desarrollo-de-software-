import styles from "./page.module.css";
import Link from "next/link";
import BarraSuperior from "../components/BarraSuperior";
import MenuPrincipal from "../components/MenuPrincipal";

function TarjetaAcceso({ href, icono, titulo, descripcion }: { href: string; icono: string; titulo: string; descripcion: string }) {
  return (
    <Link className={styles.actionCard} href={href}>
      <span className={styles.actionIcon}>{icono}</span>
      <span className={styles.actionCopy}><strong>{titulo}</strong><small>{descripcion}</small></span>
      <span className={styles.actionArrow} aria-hidden="true">→</span>
    </Link>
  );
}

export default function Home() {
  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/" />

      <main className={styles.main}>
        <BarraSuperior pagina="Inicio" />

        <div className={styles.content}>
          <p className={styles.eyebrow}>PANEL DE GESTIÓN</p>
          <h1>Bienvenido a Capit@l Humano</h1>
          <p className={styles.intro}>Administrá candidatos y procesos de evaluación desde un mismo lugar.</p>

          <section className={styles.section} aria-labelledby="evaluations-title">
            <div className={styles.sectionHeading}>
              <div><h2 id="evaluations-title">Evaluaciones</h2><p>Administrá candidatos y recorridos de evaluación.</p></div>
            </div>
            <TarjetaAcceso href="/candidatos" icono="♙" titulo="Ver candidatos" descripcion="Consultá las fichas registradas." />
            <TarjetaAcceso href="/candidatos/importar" icono="↑" titulo="Importar candidatos" descripcion="Cargá archivos CSV para incorporar candidatos." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu025" icono="◷" titulo="Evaluar a un candidato" descripcion="Prepará una evaluación para un puesto." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu026" icono="▤" titulo="Completar cuestionario" descripcion="Vista prevista para el cuestionario del candidato." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu032" icono="✓" titulo="Finalizar cuestionarios" descripcion="Consultá el flujo previsto para finalizar cuestionarios." />
          </section>

          <section className={styles.section} aria-labelledby="reports-title">
            <div className={styles.sectionHeading}>
              <div><h2 id="reports-title">Reportes</h2><p>Accedé a resultados y comparaciones de evaluación.</p></div>
            </div>
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu007" icono="↓" titulo="Exportar resultados" descripcion="Vista prevista de exportación de resultados." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu027" icono="▥" titulo="Reporte comparativo" descripcion="Compará los resultados por candidato y competencia." />
            <TarjetaAcceso href="/orden-meritos" icono="☷" titulo="Orden de mérito" descripcion="Consultá la vista previa del orden de mérito." />
          </section>

          <section className={styles.section} aria-labelledby="parameters-title">
            <div className={styles.sectionHeading}>
              <div><h2 id="parameters-title">Parámetros del sistema</h2><p>Administrá la configuración necesaria para las evaluaciones.</p></div>
            </div>
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu008" icono="▣" titulo="Puestos o funciones" descripcion="Buscá y administrá puestos y sus competencias." />
            <TarjetaAcceso href="/puestos/nuevo" icono="+" titulo="Dar de alta puesto" descripcion="Registrá un puesto con sus competencias requeridas." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu012" icono="◇" titulo="Competencias" descripcion="Vista prevista de gestión de competencias." />
            <TarjetaAcceso href="/competencias/nueva" icono="+" titulo="Dar de alta competencia" descripcion="Registrá una competencia nueva." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu016" icono="◈" titulo="Factores" descripcion="Vista prevista de gestión de factores." />
            <TarjetaAcceso href="/factores/nuevo" icono="+" titulo="Dar de alta factor" descripcion="Registrá un factor nuevo para una competencia." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu020" icono="?" titulo="Preguntas" descripcion="Buscá y administrá preguntas del sistema." />
            <TarjetaAcceso href="/preguntas/opciones" icono="☷" titulo="Opciones de respuesta" descripcion="Consultá y agregá opciones a una pregunta." />
            <TarjetaAcceso href="/funcionalidades-en-proceso/cu033" icono="✧" titulo="Generar pregunta con IA" descripcion="Vista prevista de asistencia para crear preguntas." />
          </section>

          <section className={styles.infoBanner}>
            <span className={styles.infoMark}>i</span>
            <p>Podés descargar un archivo de muestra y consultar el formato admitido desde la pantalla de importación.</p>
            <a href="/candidatos/importar">Ir a importación <span aria-hidden="true">→</span></a>
          </section>
        </div>
      </main>
    </div>
  );
}
