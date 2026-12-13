"use client";

import { FormEvent, useEffect, useState } from "react";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import AvisoSistema from "@/components/AvisoSistema";
import styles from "./preguntas.module.css";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

type Pregunta = { id:number; idFactor:number|null; nombre:string; texto:string; descripcion:string|null; tipo:"OPCION_SIMPLE"|"OPCION_MULTIPLE"; version:number };
type Factor = { id: number; nombre: string };
type Opcion = { id:number; idPregunta:number; ordenVisualizacion:number; ponderacion:number; texto:string };

export default function PreguntasPage() {
  const [nombre, setNombre] = useState("");
  const [preguntas, setPreguntas] = useState<Pregunta[]>([]);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [idFactor, setIdFactor] = useState("");
  const [texto, setTexto] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [tipo, setTipo] = useState("OPCION_SIMPLE");
  const [error, setError] = useState<string | null>(null);
  const [mensaje, setMensaje] = useState<string | null>(null);
  const [cargando, setCargando] = useState(true); // la lista se carga al entrar
  const [editandoId, setEditandoId] = useState<number | null>(null);
  const [opciones, setOpciones] = useState<Opcion[]>([]);
  const [opcionTexto, setOpcionTexto] = useState("");
  const [opcionPonderacion, setOpcionPonderacion] = useState("0");
  const [opcionOrden, setOpcionOrden] = useState("1");
  const [editandoOpcionId, setEditandoOpcionId] = useState<number | null>(null);
  const [direccionOpciones, setDireccionOpciones] = useState("asc");

  /** Pide la lista al backend; devuelve las preguntas o lanza un Error con el mensaje a mostrar. */
  async function pedirPreguntas(filtro = "") {
    const respuesta = await fetch(`${API_URL}/api/preguntas${filtro ? `?nombre=${encodeURIComponent(filtro)}` : ""}`, { credentials: "include" });
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) throw new Error(cuerpo.mensaje ?? "No se pudo completar la consulta de preguntas.");
    return cuerpo;
  }

  function mensajeErrorPreguntas(e: unknown) {
    return e instanceof Error ? e.message : "No se pudo cargar la lista de preguntas.";
  }

  async function cargarPreguntas(filtro = "") {
    setCargando(true);
    try {
      setPreguntas(await pedirPreguntas(filtro));
    } catch (e) {
      setError(mensajeErrorPreguntas(e));
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    // Primera carga: "cargando" ya arranca en true y el estado sólo cambia cuando llega la
    // respuesta (dentro de .then/.catch), no de forma sincrónica dentro del efecto.
    pedirPreguntas()
      .then(setPreguntas)
      .catch((e: unknown) => setError(mensajeErrorPreguntas(e)))
      .finally(() => setCargando(false));
    void fetch(`${API_URL}/api/factores`, { credentials: "include" })
      .then(async (respuesta) => {
        const cuerpo = await respuesta.json();
        if (respuesta.ok) setFactores(cuerpo);
      });
  }, []);

  async function crear(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setMensaje(null);
    if (!idFactor || !nombre.trim() || !texto.trim()) {
      setError("No se pudo crear la pregunta. Completá factor, nombre y texto antes de continuar.");
      return;
    }
    const respuesta = await fetch(editandoId ? `${API_URL}/api/preguntas/${editandoId}` : `${API_URL}/api/preguntas`, {
      method: editandoId ? "PUT" : "POST",
      credentials: "include",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ idFactor: Number(idFactor), nombre: nombre.trim(), texto: texto.trim(), descripcion: descripcion.trim(), tipo }),
    });
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) {
      setError(cuerpo.mensaje ?? "No se pudo crear la pregunta. Revisá los datos cargados.");
      return;
    }
    setMensaje(editandoId ? "La pregunta fue modificada correctamente." : "La pregunta fue creada correctamente.");
    setEditandoId(null);
    setNombre("");
    setTexto("");
    setDescripcion("");
    await cargarPreguntas();
  }

  async function darDeBaja(id: number) {
    const respuesta = await fetch(`${API_URL}/api/preguntas/${id}`, { method: "DELETE", credentials: "include" });
    if (!respuesta.ok) {
      setError("No se pudo dar de baja la pregunta. Revisá su estado y reintentá.");
      return;
    }
    setMensaje("La pregunta fue dada de baja.");
    await cargarPreguntas();
  }

  function editar(pregunta: Pregunta) {
    setEditandoId(pregunta.id);
    setIdFactor(pregunta.idFactor == null ? "" : String(pregunta.idFactor));
    setNombre(pregunta.nombre);
    setTexto(pregunta.texto);
    setDescripcion(pregunta.descripcion ?? "");
    setTipo(pregunta.tipo);
    void cargarOpciones(pregunta.id);
  }

  async function cargarOpciones(idPregunta: number, direccion = direccionOpciones) {
    try {
      const respuesta = await fetch(`${API_URL}/api/preguntas/${idPregunta}/opciones?direccion=${direccion}`, { credentials: "include" });
      const cuerpo = await respuesta.json();
      if (!respuesta.ok) throw new Error(cuerpo.mensaje ?? "No se pudieron cargar las opciones de respuesta.");
      setOpciones(cuerpo);
      const siguiente = cuerpo.length > 0
        ? Math.max(...cuerpo.map((opcion: Opcion) => opcion.ordenVisualizacion)) + 1
        : 1;
      setOpcionOrden(String(siguiente));
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudieron cargar las opciones de respuesta.");
    }
  }

  async function guardarOpcion(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (editandoId == null) {
      setError("Seleccioná una pregunta antes de modificar sus opciones de respuesta.");
      return;
    }
    const ponderacionSolicitada = Number(opcionPonderacion);
    const ponderacion = Number.isInteger(ponderacionSolicitada) && ponderacionSolicitada >= 0 && ponderacionSolicitada <= 10
      ? ponderacionSolicitada
      : 0;
    const totalActual = opciones
      .filter((opcion) => opcion.id !== editandoOpcionId)
      .reduce((total, opcion) => total + opcion.ponderacion, 0);
    if (ponderacion + totalActual > 10) {
      setOpcionPonderacion("0");
      setError(`La ponderación solicitada supera el máximo disponible. Se aplicó 0 para esta opción; ajustá las demás respuestas para conservar el total en 10.`);
      return;
    }
    if (!editandoOpcionId && ponderacion + totalActual !== 10) {
      setError(`La suma actual sería ${ponderacion + totalActual} de 10. Ajustá la ponderación para que todas las opciones sumen exactamente 10.`);
      return;
    }
    if (!opcionTexto.trim()) {
      setError("No se pudo guardar la opción. Completá el texto de la respuesta.");
      return;
    }
    const respuesta = await fetch(
      editandoOpcionId
        ? `${API_URL}/api/preguntas/${editandoId}/opciones/${editandoOpcionId}`
        : `${API_URL}/api/preguntas/${editandoId}/opciones`,
      {
        method: editandoOpcionId ? "PUT" : "POST",
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          ordenVisualizacion: Number(opcionOrden),
          ponderacion,
          texto: opcionTexto.trim(),
        }),
      },
    );
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) {
      setError(cuerpo.mensaje ?? "No se pudo guardar la opción. Revisá la ponderación y el orden.");
      return;
    }
    setMensaje(editandoOpcionId ? "La opción fue modificada correctamente." : "La opción fue agregada correctamente.");
    setEditandoOpcionId(null);
    setOpcionTexto("");
    setOpcionPonderacion("0");
    await cargarOpciones(editandoId);
  }

  function editarOpcion(opcion: Opcion) {
    setEditandoOpcionId(opcion.id);
    setOpcionTexto(opcion.texto);
    setOpcionPonderacion(String(opcion.ponderacion));
    setOpcionOrden(String(opcion.ordenVisualizacion));
  }

  async function eliminarOpcion(idOpcion: number) {
    if (editandoId == null) return;
    const respuesta = await fetch(`${API_URL}/api/preguntas/${editandoId}/opciones/${idOpcion}`, {
      method: "DELETE",
      credentials: "include",
    });
    if (!respuesta.ok) {
      const cuerpo = await respuesta.json();
      setError(cuerpo.mensaje ?? "No se pudo eliminar la opción. Revisá las ponderaciones restantes.");
      return;
    }
    setMensaje("La opción fue eliminada.");
    await cargarOpciones(editandoId);
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/preguntas" />
      <main className={styles.main}>
        <BarraSuperior pagina="Preguntas" mostrarCandidatos />
        <div className={styles.content}>
          <h1>Gestionar preguntas</h1>
          {error && <AvisoSistema mensaje={error} onClose={() => setError(null)} />}
          {mensaje && <div className={styles.success}>{mensaje}</div>}
          <section className={styles.panel}>
            <h2>Buscar preguntas</h2>
            <form className={styles.search} onSubmit={(event) => { event.preventDefault(); void cargarPreguntas(nombre); }}>
              <input value={nombre} onChange={(event) => setNombre(event.target.value)} placeholder="Nombre de la pregunta" />
              <button type="submit" disabled={cargando}>{cargando ? "Buscando…" : "Buscar"}</button>
            </form>
            <table className={styles.table}>
              <thead><tr><th>ID</th><th>Nombre</th><th>Acciones</th></tr></thead>
              <tbody>{preguntas.map((pregunta) => (
                <tr key={pregunta.id}><td>{pregunta.id}</td><td>{pregunta.nombre}</td><td><button type="button" onClick={() => editar(pregunta)}>Modificar</button>{" "}<button type="button" onClick={() => void darDeBaja(pregunta.id)}>Dar de baja</button></td></tr>
              ))}</tbody>
            </table>
          </section>
          <section className={styles.panel}>
            <h2>{editandoId ? "Modificar pregunta" : "Dar de alta pregunta"}</h2>
            <form className={styles.form} onSubmit={crear}>
              <label>Factor<select value={idFactor} onChange={(event) => setIdFactor(event.target.value)}><option value="">Seleccionar factor</option>{factores.map((factor) => <option key={factor.id} value={factor.id}>{factor.nombre}</option>)}</select></label>
              <label>Nombre<input value={nombre} onChange={(event) => setNombre(event.target.value)} maxLength={100} /></label>
              <label>Texto<textarea value={texto} onChange={(event) => setTexto(event.target.value)} maxLength={1000} /></label>
              <label>Descripción<textarea value={descripcion} onChange={(event) => setDescripcion(event.target.value)} maxLength={500} /></label>
              <label>Tipo<select value={tipo} onChange={(event) => setTipo(event.target.value)}><option value="OPCION_SIMPLE">Opción simple</option><option value="OPCION_MULTIPLE">Opción múltiple</option></select></label>
              <button type="submit">{editandoId ? "Guardar cambios" : "Crear pregunta"}</button>
              {editandoId && <button type="button" onClick={() => { setEditandoId(null); setNombre(""); setTexto(""); setDescripcion(""); setIdFactor(""); }}>Cancelar edición</button>}
            </form>
          </section>
          {editandoId && (
            <section className={styles.panel}>
              <h2>Opciones de respuesta</h2>
              <div className={styles.optionSummary}>
                <strong>Sumatoria:</strong> {opciones.reduce((total, opcion) => total + opcion.ponderacion, 0)} / 10
              </div>
              <div className={styles.optionToolbar}>
                <label>Orden
                  <select value={direccionOpciones} onChange={(event) => {
                    const direccion = event.target.value;
                    setDireccionOpciones(direccion);
                    void cargarOpciones(editandoId, direccion);
                  }}>
                    <option value="asc">De menor a mayor</option>
                    <option value="desc">De mayor a menor</option>
                  </select>
                </label>
              </div>
              {opciones.length > 0 ? (
                <table className={styles.table}>
                  <thead><tr><th>Orden</th><th>Texto</th><th>Ponderación</th><th>Acciones</th></tr></thead>
                  <tbody>{opciones.map((opcion) => (
                    <tr key={opcion.id}>
                      <td>{opcion.ordenVisualizacion}</td>
                      <td>{opcion.texto}</td>
                      <td>{opcion.ponderacion}</td>
                      <td>
                        <button type="button" onClick={() => editarOpcion(opcion)}>Modificar</button>{" "}
                        <button type="button" onClick={() => void eliminarOpcion(opcion.id)}>Eliminar</button>
                      </td>
                    </tr>
                  ))}</tbody>
                </table>
              ) : (
                <p className={styles.empty}>Todavía no hay opciones de respuesta cargadas.</p>
              )}
              <form className={styles.optionForm} onSubmit={guardarOpcion}>
                <label>Orden de visualización
                  <input type="number" min="1" step="1" value={opcionOrden} onChange={(event) => setOpcionOrden(event.target.value)} />
                </label>
                <label>Ponderación (0 a 10)
                  <input type="number" min="0" max="10" step="1" value={opcionPonderacion} onChange={(event) => setOpcionPonderacion(event.target.value)} />
                </label>
                <label className={styles.optionText}>Texto de la opción
                  <input value={opcionTexto} onChange={(event) => setOpcionTexto(event.target.value)} maxLength={500} />
                </label>
                <button type="submit">{editandoOpcionId ? "Guardar opción" : "Agregar opción"}</button>
                {editandoOpcionId && (
                  <button type="button" onClick={() => {
                    setEditandoOpcionId(null);
                    setOpcionTexto("");
                    setOpcionPonderacion("0");
                  }}>Cancelar modificación</button>
                )}
              </form>
            </section>
          )}
        </div>
      </main>
    </div>
  );
}
