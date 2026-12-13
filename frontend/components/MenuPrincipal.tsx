import Link from "next/link";
import {
  AREAS_CASOS,
  CASOS_EN_PROCESO,
  rutaCasoEnProceso,
  type AreaCasoEnProceso,
} from "../lib/casosEnProceso";
import styles from "./MenuPrincipal.module.css";

type Props = { activePath?: string };
type EnlaceMenu = { href: string; etiqueta: string };

const ENLACES_EVALUACIONES: EnlaceMenu[] = [
  { href: "/candidatos", etiqueta: "Ver candidatos" },
  { href: "/candidatos/importar", etiqueta: "Importar candidatos" },
  { href: "/evaluaciones/nueva", etiqueta: "Evaluar candidato" },
  { href: "/cuestionarios", etiqueta: "Completar cuestionario" },
];

const ENLACES_PARAMETROS: EnlaceMenu[] = [
  { href: "/puestos/nuevo", etiqueta: "Puestos" },
  { href: "/competencias/nueva", etiqueta: "Competencias" },
  { href: "/factores/nuevo", etiqueta: "Factores" },
  { href: "/preguntas", etiqueta: "Preguntas" },
  { href: "/preguntas/opciones", etiqueta: "Opciones de respuesta" },
];

function enlacesFijos(area: AreaCasoEnProceso): EnlaceMenu[] {
  if (area === "evaluaciones") return ENLACES_EVALUACIONES;
  if (area === "parametros") return ENLACES_PARAMETROS;
  return [];
}

function rutaActiva(activePath: string | undefined, href: string) {
  if (!activePath) return false;
  if (activePath === href) return true;
  return href === "/orden-meritos" && activePath === "/funcionalidades-en-proceso/cu028";
}

function areaActiva(activePath: string | undefined): AreaCasoEnProceso | undefined {
  if (!activePath) return undefined;
  if (activePath.startsWith("/candidatos")) return "evaluaciones";
  if (activePath.startsWith("/evaluaciones") || activePath.startsWith("/cuestionarios")) return "evaluaciones";
  if (activePath === "/puestos/nuevo" || activePath === "/competencias/nueva" || activePath === "/factores/nuevo" || activePath.startsWith("/preguntas")) return "parametros";

  const caso = CASOS_EN_PROCESO.find((item) =>
    rutaActiva(activePath, rutaCasoEnProceso(item))
    || activePath === `/funcionalidades-en-proceso/${item.slug}`,
  );
  return caso?.area;
}

export default function MenuPrincipal({ activePath }: Props) {
  const areaActual = areaActiva(activePath);

  return (
    <aside className={styles.sidebar}>
      <Link className={styles.brand} href="/" aria-label="Capit@l Humano, inicio">
        <span className={styles.brandMark}>CH</span>
        <span><strong>Capit@l Humano</strong><small>Gestión de evaluaciones</small></span>
      </Link>
      <div className={styles.navCaption}>MENÚ PRINCIPAL</div>
      <nav className={styles.navigation} aria-label="Navegación principal">
        <Link className={`${styles.navItem} ${rutaActiva(activePath, "/") ? styles.navActive : ""}`} href="/" aria-current={rutaActiva(activePath, "/") ? "page" : undefined}>
          <span className={styles.navIcon}>⌂</span><span className={styles.navLabel}>Inicio</span>
        </Link>
        <Link
          className={`${styles.navItem} ${rutaActiva(activePath, "/funcionalidades-en-proceso") ? styles.navActive : ""}`}
          href="/funcionalidades-en-proceso"
          aria-current={rutaActiva(activePath, "/funcionalidades-en-proceso") ? "page" : undefined}
        >
          <span className={styles.navIcon}>◷</span><span className={styles.navLabel}>Casos en desarrollo</span>
        </Link>

        {AREAS_CASOS.map((area) => {
          const enlaces = [
            ...enlacesFijos(area.id),
            ...CASOS_EN_PROCESO.filter((caso) => caso.area === area.id).map((caso) => ({
              href: rutaCasoEnProceso(caso),
              etiqueta: caso.titulo,
            })),
          ];
          const abierta = areaActual === area.id;

          return (
            <details className={styles.areaGroup} key={area.id} open={abierta} name="menu-principal">
              <summary className={`${styles.areaSummary} ${abierta ? styles.areaActive : ""}`}>
                <span className={styles.navIcon} aria-hidden="true">
                  {area.id === "evaluaciones" ? "◉" : area.id === "reportes" ? "▤" : "⚙"}
                </span>
                <span className={styles.areaLabel}>{area.titulo}</span>
                <span className={styles.chevron} aria-hidden="true">⌄</span>
              </summary>
              <div className={styles.subNavigation}>
                {enlaces.map((enlace) => {
                  const activo = rutaActiva(activePath, enlace.href);
                  return (
                    <Link
                      className={styles.subNavItem}
                      href={enlace.href}
                      key={`${enlace.href}-${enlace.etiqueta}`}
                      aria-current={activo ? "page" : undefined}
                    >
                      <span>{enlace.etiqueta}</span>
                    </Link>
                  );
                })}
              </div>
            </details>
          );
        })}
      </nav>
      <div className={styles.sidebarFoot}>
        <span>Sistema de evaluación de perfiles</span>
        <Link className={styles.logoutLink} href="/salir"><span aria-hidden="true">↪</span>Cerrar sesión</Link>
      </div>
    </aside>
  );
}
