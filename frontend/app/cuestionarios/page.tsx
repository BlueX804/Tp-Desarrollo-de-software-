"use client";

import { FormEvent, useState } from "react";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import AvisoSistema from "@/components/AvisoSistema";
import styles from "./cuestionario.module.css";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function CuestionarioPage() {
  const [clave, setClave] = useState("");
  const [estado, setEstado] = useState("");
  const [info, setInfo] = useState<{duracionEnMinutos:number; cantPreguntasPorBloque:number; candidato:string}|null>(null);
  const [puntaje, setPuntaje] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [mensaje, setMensaje] = useState("");

  async function consultar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null); setMensaje("");
    if (!clave.trim()) { setError("No se pudo abrir el cuestionario. Completá la clave de acceso."); return; }
    const respuesta = await fetch(`${API_URL}/api/cuestionarios/acceso/${encodeURIComponent(clave.trim())}`);
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) { setError(cuerpo.mensaje ?? "No se encontró un cuestionario con esa clave."); return; }
    setEstado(cuerpo.estado);
    setInfo(cuerpo);
  }

  async function iniciar() {
    setError(null);
    const respuesta = await fetch(`${API_URL}/api/cuestionarios/${encodeURIComponent(clave.trim())}/iniciar`, { method:"POST" });
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) { setError(cuerpo.mensaje ?? "No se pudo iniciar el cuestionario."); return; }
    setEstado(cuerpo.estado); setInfo(cuerpo); setMensaje("El cuestionario fue iniciado.");
  }

  async function completar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    const valor = Number(puntaje);
    if (puntaje === "" || !Number.isFinite(valor) || valor < 0 || valor > 10) {
      setError("No se pudo completar el cuestionario. Indicá un puntaje entre 0 y 10.");
      return;
    }
    const respuesta = await fetch(`${API_URL}/api/cuestionarios/${encodeURIComponent(clave.trim())}/completar`, {
      method:"POST", headers:{ "Content-Type":"application/json" }, body:JSON.stringify({ puntajeTotal:valor }),
    });
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) { setError(cuerpo.mensaje ?? "No se pudo completar el cuestionario."); return; }
    setEstado(cuerpo.estado); setMensaje("El cuestionario fue completado correctamente.");
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/cuestionarios" />
      <main className={styles.main}>
        <BarraSuperior pagina="Cuestionario" />
        <section className={styles.content}>
          <h1>Completar cuestionario</h1>
          {error && <AvisoSistema mensaje={error} onClose={()=>setError(null)} />}
          {mensaje && <div className={styles.success} role="status">{mensaje}</div>}
          <form className={styles.form} onSubmit={consultar}>
            <label>Clave de acceso<input value={clave} onChange={(e)=>setClave(e.target.value)} placeholder="EV-..."/></label>
            <button type="submit">Consultar cuestionario</button>
          </form>
          {info && (
            <div className={styles.info}>
              <p><strong>Candidato:</strong> {info.candidato}</p>
              <p><strong>Estado:</strong> {estado}</p>
              <p><strong>Duración:</strong> {info.duracionEnMinutos} minutos</p>
              <p><strong>Preguntas por bloque:</strong> {info.cantPreguntasPorBloque}</p>
              {estado !== "COMPLETADO" && <button type="button" onClick={() => void iniciar()}>Iniciar cuestionario</button>}
              {estado === "EN_PROCESO" && (
                <form className={styles.form} onSubmit={completar}>
                  <label>Puntaje final (0 a 10)<input type="number" min="0" max="10" step="0.1" value={puntaje} onChange={(e)=>setPuntaje(e.target.value)} /></label>
                  <button type="submit">Completar</button>
                </form>
              )}
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
