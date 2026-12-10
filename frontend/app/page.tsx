import styles from "./page.module.css";
import Link from "next/link";
import BarraSuperior from "../components/BarraSuperior";

export default function Home() {
  return (
    <div className={styles.shell}>
      <aside className={styles.sidebar}>
        <Link className={styles.brand} href="/" aria-label="Capit@l Humano, inicio">
          <span className={styles.brandMark}>CH</span>
          <span><strong>Capit@l Humano</strong><small>Gestión de evaluaciones</small></span>
        </Link>
        <div className={styles.navCaption}>MENÚ PRINCIPAL</div>
        <nav className={styles.navigation} aria-label="Navegación principal">
          <Link href="/" aria-current="page" className={`${styles.navItem} ${styles.navActive}`}><span className={styles.navIcon}>⌂</span>Inicio</Link>
          <a href="/candidatos" className={styles.navItem}><span className={styles.navIcon}>♙</span>Candidatos</a>
          <Link href="/" className={styles.navItem}><span className={styles.navIcon}>▤</span>Evaluaciones</Link>
        </nav>
        <div className={styles.sidebarFoot}>Sistema de evaluación de perfiles</div>
      </aside>

      <main className={styles.main}>
        <BarraSuperior pagina="Inicio" />

        <div className={styles.content}>
          <p className={styles.eyebrow}>PANEL DE GESTIÓN</p>
          <h1>Bienvenido a Capit@l Humano</h1>
          <p className={styles.intro}>Administrá candidatos y procesos de evaluación desde un mismo lugar.</p>

          <section className={styles.section} aria-labelledby="candidates-title">
            <div className={styles.sectionHeading}>
              <div><h2 id="candidates-title">Candidatos</h2><p>Incorporá personas al sistema para que puedan participar de las evaluaciones.</p></div>
            </div>
            <a className={styles.actionCard} href="/candidatos/importar">
              <span className={styles.actionIcon}>↑</span>
              <span className={styles.actionCopy}><strong>Importar candidatos</strong><small>Cargá un archivo CSV y revisá el resultado de cada fila.</small></span>
              <span className={styles.actionArrow}>→</span>
            </a>
            <a className={styles.actionCard} href="/candidatos">
              <span className={styles.actionIcon}>☷</span>
              <span className={styles.actionCopy}><strong>Ver candidatos</strong><small>Consultá la ficha y los datos de cada candidato registrado.</small></span>
              <span className={styles.actionArrow}>→</span>
            </a>
            <a className={styles.actionCard} href="/preguntas/opciones">
              <span className={styles.actionIcon}>☷</span>
              <span className={styles.actionCopy}><strong>Administrar opciones de respuesta</strong><small>Consultá y agregá opciones para una pregunta activa.</small></span>
              <span className={styles.actionArrow}>→</span>
            </a>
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
