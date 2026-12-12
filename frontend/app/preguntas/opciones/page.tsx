"use client";

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import styles from "./page.module.css";
import BarraSuperior from "../../../components/BarraSuperior";
import MenuPrincipal from "../../../components/MenuPrincipal";
import AvisoSistema from "../../../components/AvisoSistema";

type PreguntaActiva = { id: number; nombre: string };
type Opcion = { id: number; idPregunta: number; ordenVisualizacion: number; ponderacion: number; texto: string };
type ResultadoOpciones = { content: Opcion[]; last: boolean; number: number };
type ErrorApi = { mensaje?: string; message?: string };
const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function SeleccionarPreguntaPage() {
  const router = useRouter();
  const [idPregunta, setIdPregunta] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [preguntas, setPreguntas] = useState<PreguntaActiva[]>([]);
  const [cargandoPreguntas, setCargandoPreguntas] = useState(true);
  const [textoBusqueda, setTextoBusqueda] = useState("");
  const [opciones, setOpciones] = useState<Opcion[]>([]);
  const [pagina, setPagina] = useState(0);
  const [hayMas, setHayMas] = useState(false);
  const [buscando, setBuscando] = useState(false);

  useEffect(() => {
    void cargarPreguntas();
    void buscarOpciones(undefined, 0);
  }, []);

  async function cargarPreguntas() {
    try {
      const respuesta = await fetch(`${API_URL}/api/preguntas`, { credentials: "include" });
      const cuerpo = await respuesta.json() as PreguntaActiva[] & ErrorApi;
      if (respuesta.status === 401) throw new Error("No se pudo mostrar la lista de preguntas porque no hay una sesión activa. Iniciá sesión desde «Mi perfil» en la barra superior.");
      if (respuesta.status === 403) throw new Error("No se puede mostrar la lista de preguntas con el acceso actual. Iniciá sesión con una cuenta de consultor desde «Mi perfil».");
      if (!respuesta.ok) throw new Error("No se pudo completar la carga de preguntas. Verificá que el servidor esté disponible y reintentá.");
      setPreguntas(cuerpo as PreguntaActiva[]);
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo cargar la lista de preguntas.");
    } finally {
      setCargandoPreguntas(false);
    }
  }

  function abrirPregunta(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const id = Number(idPregunta);
    if (!Number.isSafeInteger(id) || id <= 0) {
      setError("No se pudo seleccionar la pregunta. Elegí una opción de la lista desplegable.");
      return;
    }
    router.push(`/preguntas/${id}/opciones`);
  }

  async function buscarOpciones(event?: FormEvent<HTMLFormElement>, paginaSolicitada = 0) {
    event?.preventDefault();
    setBuscando(true);
    setError(null);
    try {
      const parametros = new URLSearchParams({ texto: textoBusqueda, page: String(paginaSolicitada) });
      const respuesta = await fetch(`${API_URL}/api/opciones?${parametros}`, { credentials: "include" });
      const cuerpo = await respuesta.json() as ResultadoOpciones & ErrorApi;
      if (respuesta.status === 401) throw new Error("No se pudieron mostrar las opciones porque no hay una sesión activa. Iniciá sesión desde «Mi perfil» y luego reintentá.");
      if (respuesta.status === 403) throw new Error("No se pueden mostrar las opciones con el acceso actual. Iniciá sesión con una cuenta de consultor desde «Mi perfil».");
      if (!respuesta.ok) throw new Error(cuerpo.mensaje ?? cuerpo.message ?? "No se pudo completar la búsqueda de opciones.");
      setOpciones((actuales) => paginaSolicitada === 0 ? cuerpo.content : [...actuales, ...cuerpo.content]);
      setPagina(cuerpo.number);
      setHayMas(!cuerpo.last);
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo realizar la búsqueda.");
    } finally {
      setBuscando(false);
    }
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/preguntas/opciones" />
      <main className={styles.page}>
        <BarraSuperior pagina="Administrar opciones" />
        <section className={styles.panel}>
          <h1>Administrar opciones</h1>
          <p className={styles.description}>Elegí una pregunta activa para consultar sus opciones o agregar una nueva.</p>
          <form onSubmit={abrirPregunta}>
            <label htmlFor="id-pregunta">Pregunta</label>
            <select id="id-pregunta" required value={idPregunta} onChange={(event) => setIdPregunta(event.target.value)} disabled={cargandoPreguntas}>
              <option value="">{cargandoPreguntas ? "Cargando preguntas…" : "Seleccionar pregunta"}</option>
              {preguntas.map((pregunta) => <option key={pregunta.id} value={pregunta.id}>#{pregunta.id} - {pregunta.nombre}</option>)}
            </select>
            {error && <AvisoSistema mensaje={error} campos={["Pregunta"]} onClose={() => setError(null)} />}
            <button className={styles.button} type="submit">Ver opciones</button>
          </form>
        </section>

        <section className={styles.searchPanel}>
          <h2>Buscar opciones existentes</h2>
          <p className={styles.description}>Los resultados se muestran de a 5 opciones.</p>
          <form className={styles.searchForm} onSubmit={(event) => void buscarOpciones(event, 0)}>
            <label htmlFor="texto-opcion">Texto de la opción</label>
            <input id="texto-opcion" value={textoBusqueda} onChange={(event) => setTextoBusqueda(event.target.value)} placeholder="Ej.: Siempre" />
            <button className={styles.button} type="submit" disabled={buscando}>{buscando ? "Buscando…" : "Buscar"}</button>
          </form>
          {opciones.length > 0 ? (
            <>
              <div className={styles.results}>
                {opciones.map((opcion) => (
                  <article className={styles.result} key={opcion.id}>
                    <strong>{opcion.texto}</strong>
                    <span>Pregunta #{opcion.idPregunta} · Orden {opcion.ordenVisualizacion} · Ponderación {opcion.ponderacion}</span>
                  </article>
                ))}
              </div>
              {hayMas && <button className={styles.moreButton} type="button" onClick={() => void buscarOpciones(undefined, pagina + 1)} disabled={buscando}>Cargar 5 opciones más</button>}
            </>
          ) : !buscando ? <p className={styles.empty}>No hay opciones para mostrar.</p> : null}
        </section>
      </main>
    </div>
  );
}
