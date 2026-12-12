"use client";

import { FormEvent, useCallback, useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import styles from "./page.module.css";
import BarraSuperior from "../../../../components/BarraSuperior";
import MenuPrincipal from "../../../../components/MenuPrincipal";
import AvisoSistema from "../../../../components/AvisoSistema";

type Opcion = { id: number; idPregunta: number; ordenVisualizacion: number; ponderacion: number; texto: string };
type ErrorApi = { codigo?: string; mensaje?: string; message?: string; detalles?: string[] };
const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function OpcionesPreguntaPage() {
  const { id } = useParams<{ id: string }>();
  const [opciones, setOpciones] = useState<Opcion[]>([]);
  const [ordenVisualizacion, setOrdenVisualizacion] = useState("");
  const [ponderacion, setPonderacion] = useState("");
  const [texto, setTexto] = useState("");
  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [mensaje, setMensaje] = useState<string | null>(null);
  const [direccion, setDireccion] = useState<"asc"|"desc">("asc");
  const [camposInvalidos, setCamposInvalidos] = useState<string[]>([]);
  const totalPonderacion = opciones.reduce((total, opcion) => total + opcion.ponderacion, 0);
  const siguienteOrden = opciones.length === 0 ? 1 : Math.max(...opciones.map((opcion) => opcion.ordenVisualizacion)) + 1;

  const cargarOpciones = useCallback(async () => {
    try {
      const respuesta = await fetch(`${API_URL}/api/preguntas/${id}/opciones?direccion=${direccion}`, { credentials: "include" });
      const cuerpo = await respuesta.json() as Opcion[] & ErrorApi;
      if (respuesta.status === 401) throw new Error("No se pudieron mostrar las opciones porque no hay una sesión activa. Iniciá sesión desde «Mi perfil» y reintentá.");
      if (respuesta.status === 403) throw new Error("No se pueden mostrar las opciones con el acceso actual. Iniciá sesión con una cuenta de consultor desde «Mi perfil».");
      if (!respuesta.ok) throw new Error(cuerpo.mensaje ?? cuerpo.message ?? "No se pudieron cargar las opciones.");
      setOpciones(cuerpo as Opcion[]);
      setError(null);
    } catch (e) {
      setError(e instanceof Error ? e.message : `No se pudo conectar con la API en ${API_URL}.`);
    } finally {
      setCargando(false);
    }
  }, [id, direccion]);

  // La función solo cambia estado después de completar fetch; la regla no infiere esa frontera asíncrona.
  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => { void cargarOpciones(); }, [cargarOpciones]);

  async function crearOpcion(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMensaje(null);
    const invalidos: string[] = [];
    const orden = Number(ordenVisualizacion);
    const puntos = Number(ponderacion);
    if (!ordenVisualizacion || !Number.isInteger(orden) || orden < 1) invalidos.push("Orden de visualización");
    if (ponderacion === "" || !Number.isInteger(puntos) || puntos < 0 || puntos > 10) invalidos.push("Ponderación");
    if (!texto.trim()) invalidos.push("Texto de la opción");
    if (invalidos.length > 0) {
      setCamposInvalidos(invalidos);
      setError("No se pudo agregar la opción. Revisá los datos marcados y completá la información solicitada.");
      document.getElementById(invalidos[0] === "Ponderación" ? "ponderacion-opcion" : invalidos[0] === "Orden de visualización" ? "orden-opcion" : "texto-opcion")?.focus();
      return;
    }
    if (totalPonderacion + puntos > 10) {
      setCamposInvalidos(["Ponderación"]);
      setError(`La ponderación actual suma ${totalPonderacion}/10. Ajustá el valor para que el total no supere 10; quedan ${10 - totalPonderacion} puntos disponibles.`);
      document.getElementById("ponderacion-opcion")?.focus();
      return;
    }
    setCamposInvalidos([]);
    setGuardando(true);
    try {
      const respuesta = await fetch(`${API_URL}/api/preguntas/${id}/opciones`, {
        method: "POST",
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          ordenVisualizacion: Number(ordenVisualizacion),
          ponderacion: Number(ponderacion),
          texto: texto.trim(),
        }),
      });
      const cuerpo = await respuesta.json() as Opcion & ErrorApi;
      if (!respuesta.ok) {
        const detalle = cuerpo.detalles?.join(" ");
        throw new Error(detalle || cuerpo.mensaje || cuerpo.message || "No se pudo guardar la opción.");
      }
      setMensaje("La opción se agregó correctamente.");
      setOrdenVisualizacion("");
      setPonderacion("");
      setTexto("");
      await cargarOpciones();
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo guardar la opción.");
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/preguntas/opciones" />
      <main className={styles.page}>
        <BarraSuperior pagina="Opciones de respuesta" mostrarCandidatos />
        <div className={styles.content}>
          <div className={styles.heading}>
            <div><p className={styles.eyebrow}>CATÁLOGO DE PREGUNTAS</p><h1>Opciones de respuesta</h1><p>Pregunta #{id}: consultá las opciones o agregá una nueva.</p></div>
            <Link className={styles.back} href="/">Volver al inicio</Link>
          </div>

          <div className={styles.columns}>
            <section className={styles.panel} aria-labelledby="options-title">
              <div className={styles.panelHeading}>
                <div><h2 id="options-title">Opciones configuradas</h2><p>Ordenadas según su visualización en el cuestionario.</p></div>
                <div className={styles.listActions}>
                  <label htmlFor="direccion-opciones">Orden
                    <select id="direccion-opciones" value={direccion} onChange={(event) => setDireccion(event.target.value as "asc"|"desc")}>
                      <option value="asc">De menor a mayor</option>
                      <option value="desc">De mayor a menor</option>
                    </select>
                  </label>
                  <button className={styles.secondaryButton} type="button" onClick={() => { setCargando(true); void cargarOpciones(); }} disabled={cargando}>Actualizar</button>
                </div>
              </div>
              <div className={styles.totalPonderacion}><strong>Total de ponderación: {totalPonderacion}/10</strong><span>{10 - totalPonderacion} puntos disponibles</span></div>
              {error && <AvisoSistema mensaje={error} campos={camposInvalidos} onClose={() => { setError(null); setCamposInvalidos([]); }} />}
              {mensaje && <div className={styles.success} role="status">{mensaje}</div>}
              {cargando ? <p className={styles.empty}>Cargando opciones…</p> : opciones.length === 0 ? <p className={styles.empty}>Esta pregunta todavía no tiene opciones.</p> : (
                <div className={styles.tableWrap}><table><thead><tr><th>Orden</th><th>Texto</th><th>Ponderación</th></tr></thead><tbody>
                  {opciones.map((opcion) => <tr key={opcion.id}><td>{opcion.ordenVisualizacion}</td><td>{opcion.texto}</td><td>{opcion.ponderacion}</td></tr>)}
                </tbody></table></div>
              )}
            </section>

            <section className={styles.panel} aria-labelledby="new-option-title">
              <div className={styles.panelHeading}><div><h2 id="new-option-title">Agregar opción</h2><p>El orden debe ser único dentro de esta pregunta.</p></div></div>
              <form className={styles.form} onSubmit={crearOpcion}>
                <label>Orden de visualización
                  <input id="orden-opcion" type="number" min="1" step="1" required value={ordenVisualizacion} placeholder={`Sugerido: ${siguienteOrden}`} onChange={(event) => setOrdenVisualizacion(event.target.value)} aria-invalid={camposInvalidos.includes("Orden de visualización")} />
                </label>
                <label>Ponderación (0 a 10)
                  <input id="ponderacion-opcion" type="number" min="0" max={10 - totalPonderacion} step="1" required value={ponderacion} onChange={(event) => setPonderacion(event.target.value)} aria-invalid={camposInvalidos.includes("Ponderación")} />
                  <small>Mínimo 0 · máximo permitido: {10 - totalPonderacion}</small>
                </label>
                <label>Texto de la opción
                  <textarea id="texto-opcion" required maxLength={500} rows={4} value={texto} onChange={(event) => setTexto(event.target.value)} aria-invalid={camposInvalidos.includes("Texto de la opción")} />
                  <small>{texto.length}/500 caracteres</small>
                </label>
                <button className={styles.primaryButton} type="submit" disabled={guardando}>{guardando ? "Guardando…" : "Guardar opción"}</button>
              </form>
            </section>
          </div>
        </div>
      </main>
    </div>
  );
}
