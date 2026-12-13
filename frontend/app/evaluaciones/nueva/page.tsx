"use client";

import { FormEvent, useEffect, useState } from "react";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import AvisoSistema from "@/components/AvisoSistema";
import styles from "./evaluacion.module.css";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function EvaluarCandidatoPage() {
  const [puestos, setPuestos] = useState<Array<{id:number; nombre:string}>>([]);
  const [candidatos, setCandidatos] = useState<Array<{id:number; nroCandidato:number; nombre:string; apellido:string}>>([]);
  const [idPuesto, setIdPuesto] = useState("");
  const [idCandidato, setIdCandidato] = useState("");
  const [codigo, setCodigo] = useState("");
  const [duracion, setDuracion] = useState("60");
  const [cantidad, setCantidad] = useState("10");
  const [mensaje, setMensaje] = useState("");
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    void fetch(`${API_URL}/api/puestos`, { credentials:"include" }).then(async r => { if(r.ok) setPuestos(await r.json()); });
    void fetch(`${API_URL}/api/candidatos?page=0&size=100`, { credentials:"include" }).then(async r => { if(r.ok) { const p=await r.json(); setCandidatos(p.content ?? []); } });
  }, []);

  async function crear(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null); setMensaje("");
    if (!idPuesto || !idCandidato || !codigo.trim()) {
      setError("No se pudo crear la evaluación. Completá puesto, candidato y código.");
      return;
    }
    const respuesta = await fetch(`${API_URL}/api/evaluaciones`, {
      method:"POST", credentials:"include", headers:{ "Content-Type":"application/json" },
      body:JSON.stringify({ idPuesto:Number(idPuesto), idCandidato:Number(idCandidato), codigo:codigo.trim(),
        duracionEnMinutos:Number(duracion), cantPreguntasPorBloque:Number(cantidad) }),
    });
    const cuerpo = await respuesta.json();
    if (!respuesta.ok) {
      setError(cuerpo.mensaje ?? "No se pudo crear la evaluación. Revisá los datos cargados.");
      return;
    }
    setMensaje(`Evaluación creada. Clave de acceso: ${cuerpo.claveIngreso}`);
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/evaluaciones/nueva" />
      <main className={styles.main}>
        <BarraSuperior pagina="Evaluar candidato" mostrarCandidatos />
        <section className={styles.content}>
          <h1>Evaluar a un candidato</h1>
          {error && <AvisoSistema mensaje={error} onClose={()=>setError(null)} />}
          {mensaje && <div className={styles.success} role="status">{mensaje}</div>}
          <form className={styles.form} onSubmit={crear}>
            <label>Puesto<select value={idPuesto} onChange={(e)=>setIdPuesto(e.target.value)}><option value="">Seleccionar puesto</option>{puestos.map(p=><option key={p.id} value={p.id}>{p.nombre}</option>)}</select></label>
            <label>Candidato<select value={idCandidato} onChange={(e)=>setIdCandidato(e.target.value)}><option value="">Seleccionar candidato</option>{candidatos.map(c=><option key={c.id} value={c.id}>#{c.nroCandidato} - {c.nombre} {c.apellido}</option>)}</select></label>
            <label>Código<input value={codigo} onChange={(e)=>setCodigo(e.target.value.toUpperCase())} maxLength={20} /></label>
            <label>Duración en minutos<input type="number" min="1" value={duracion} onChange={(e)=>setDuracion(e.target.value)} /></label>
            <label>Preguntas por bloque<input type="number" min="1" value={cantidad} onChange={(e)=>setCantidad(e.target.value)} /></label>
            <button type="submit">Crear evaluación</button>
          </form>
        </section>
      </main>
    </div>
  );
}
