"use client";

import { useCallback, useEffect, useState } from "react";
import Link from "next/link";
import styles from "./page.module.css";
import BarraSuperior from "../../components/BarraSuperior";
import MenuPrincipal from "../../components/MenuPrincipal";

type Candidato = {
  id: number;
  nroCandidato: number;
  tipoDocumento: string;
  nroDocumento: string;
  nombre: string;
  apellido: string;
  fechaNacimiento: string | null;
  genero: string | null;
  email: string | null;
  escolaridad: string | null;
  nacionalidad: string | null;
};
type PaginaCandidatos = { content: Candidato[]; totalPages: number; totalElements: number; number: number };

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const CAMPOS = [
  ["Número de candidato", "nroCandidato"],
  ["Tipo de documento", "tipoDocumento"],
  ["Número de documento", "nroDocumento"],
  ["Nombre", "nombre"],
  ["Apellido", "apellido"],
  ["Fecha de nacimiento", "fechaNacimiento"],
  ["Género", "genero"],
  ["Correo electrónico", "email"],
  ["Escolaridad", "escolaridad"],
  ["Nacionalidad", "nacionalidad"],
] as const;

export default function CandidatosPage() {
  const [pagina, setPagina] = useState<PaginaCandidatos | null>(null);
  const [numeroPagina, setNumeroPagina] = useState(0);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [requiereInicioSesion, setRequiereInicioSesion] = useState(false);
  const [seleccionado, setSeleccionado] = useState<Candidato | null>(null);

  const cargarCandidatos = useCallback(async () => {
    try {
      const respuesta = await fetch(`${API_URL}/api/candidatos?page=${numeroPagina}&size=15&sort=nroCandidato,asc`, { credentials: "include" });
      if (respuesta.status === 401) {
        setPagina(null);
        setError(null);
        setRequiereInicioSesion(true);
        return;
      }
      if (respuesta.status === 403) {
        setPagina(null);
        setRequiereInicioSesion(false);
        setError("No se pudo mostrar el listado de candidatos porque no hay una sesión activa. Iniciá sesión desde «Mi perfil» en la barra superior y luego reintentá.");
        return;
      }
      if (!respuesta.ok) throw new Error(`El servidor respondió con el estado ${respuesta.status}.`);
      setPagina((await respuesta.json()) as PaginaCandidatos);
      setError(null);
      setRequiereInicioSesion(false);
    } catch {
      setPagina(null);
      setRequiereInicioSesion(false);
      setError(`No se pudieron cargar los candidatos. Verificá que el backend esté iniciado en ${API_URL}.`);
    } finally {
      setCargando(false);
    }
  }, [numeroPagina]);

  // La función solo cambia estado después de completar fetch; la regla no infiere esa frontera asíncrona.
  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => { void cargarCandidatos(); }, [cargarCandidatos]);

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/candidatos" />

      <main className={styles.main}>
        <BarraSuperior pagina="Candidatos" />

        <div className={styles.content}>
          <div className={styles.heading}>
            <div><p className={styles.eyebrow}>GESTIÓN DE CANDIDATOS</p><h1>Candidatos registrados</h1><p className={styles.subtitle}>Consultá los datos de las personas cargadas en el sistema.</p></div>
            <Link href="/candidatos/importar" className={styles.primaryButton}>+ Importar candidatos</Link>
          </div>

          <section className={styles.panel} aria-labelledby="list-title">
            <div className={styles.panelHeading}>
              <div><h2 id="list-title">Directorio</h2><p>{pagina ? `${pagina.totalElements} candidatos registrados` : "Listado de candidatos"}</p></div>
              {!requiereInicioSesion && <button type="button" className={styles.secondaryButton} onClick={() => { setCargando(true); void cargarCandidatos(); }} disabled={cargando}>Actualizar</button>}
            </div>
            {error && <div className={styles.error} role="alert">{error}</div>}
            {cargando ? <div className={styles.loading}><span className={styles.spinner} />Cargando candidatos…</div> : null}
            {!cargando && requiereInicioSesion && (
              <div className={styles.loginPrompt} role="status">
                <span className={styles.loginPromptIcon} aria-hidden="true">i</span>
                <div>
                  <h3>No hay resultados disponibles</h3>
                  <p>Iniciá sesión para consultar los candidatos registrados en el sistema.</p>
                  <p>Usá la opción <strong>Mi perfil</strong> en la barra superior para iniciar sesión.</p>
                </div>
              </div>
            )}
            {!cargando && !requiereInicioSesion && pagina && pagina.content.length === 0 && <p className={styles.empty}>Todavía no hay candidatos para mostrar.</p>}
            {!cargando && pagina && pagina.content.length > 0 && (
              <>
                <div className={styles.tableWrap}>
                  <table>
                    <thead><tr><th>N.º candidato</th><th>Nombre y apellido</th><th>Documento</th><th>Correo</th><th>Datos</th></tr></thead>
                    <tbody>{pagina.content.map((candidato) => (
                      <tr key={candidato.id}>
                        <td>{candidato.nroCandidato}</td>
                        <td>{candidato.nombre} {candidato.apellido}</td>
                        <td>{candidato.tipoDocumento} {candidato.nroDocumento}</td>
                        <td>{candidato.email || "—"}</td>
                        <td><button className={styles.detailButton} type="button" onClick={() => setSeleccionado(candidato)}>Ver datos</button></td>
                      </tr>
                    ))}</tbody>
                  </table>
                </div>
                <div className={styles.pagination}>
                  <span>Página {pagina.number + 1} de {Math.max(pagina.totalPages, 1)}</span>
                  <div>
                    <button className={styles.secondaryButton} type="button" disabled={pagina.number <= 0} onClick={() => { setCargando(true); setNumeroPagina((actual) => Math.max(0, actual - 1)); }}>Anterior</button>
                    <button className={styles.secondaryButton} type="button" disabled={pagina.number + 1 >= pagina.totalPages} onClick={() => { setCargando(true); setNumeroPagina((actual) => actual + 1); }}>Siguiente</button>
                  </div>
                </div>
              </>
            )}
          </section>
        </div>
      </main>

      {seleccionado && (
        <div className={styles.modalBackdrop} onMouseDown={(event) => { if (event.target === event.currentTarget) setSeleccionado(null); }}>
          <section className={styles.modal} role="dialog" aria-modal="true" aria-labelledby="candidate-title">
            <div className={styles.modalHeading}><div><p className={styles.eyebrow}>FICHA DE CANDIDATO</p><h2 id="candidate-title">{seleccionado.nombre} {seleccionado.apellido}</h2></div><button className={styles.closeButton} type="button" onClick={() => setSeleccionado(null)} aria-label="Cerrar">×</button></div>
            <dl className={styles.detailsGrid}>
              {CAMPOS.map(([etiqueta, clave]) => <div key={clave}><dt>{etiqueta}</dt><dd>{seleccionado[clave] || "Sin información"}</dd></div>)}
            </dl>
            <button className={styles.primaryButton} type="button" onClick={() => setSeleccionado(null)}>Cerrar ficha</button>
          </section>
        </div>
      )}
    </div>
  );
}
