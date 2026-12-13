"use client";

// CU 28 — Reporte de orden de mérito de un puesto (una evaluación o todas).

import { useParams, useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import { flushSync } from "react-dom";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import AvisoError from "@/components/orden-merito/AvisoError";
import styles from "@/components/orden-merito/ordenMerito.module.css";
import TablaCandidatos from "@/components/orden-merito/TablaCandidatos";
import { mensajeDeError } from "@/lib/http";
import { fechaHora, ordenMeritoApi, type ReporteOrdenMerito } from "@/lib/ordenMerito";

function Reporte() {
  const router = useRouter();
  const params = useParams<{ idPuesto: string }>();
  const evaluacion = useSearchParams().get("evaluacion");
  const idPuesto = Number(params.idPuesto);
  const idEvaluacion = evaluacion && evaluacion !== "todas" ? Number(evaluacion) : undefined;

  const parametrosValidos =
    Number.isInteger(idPuesto) && (idEvaluacion === undefined || Number.isInteger(idEvaluacion));
  // Cada respuesta guarda a qué puesto/evaluación pertenece: si cambian los parámetros,
  // la respuesta anterior deja de mostrarse sin tener que limpiar el estado dentro del efecto.
  const clave = `${idPuesto}-${idEvaluacion ?? "todas"}`;
  const [resultado, setResultado] = useState<{
    clave: string;
    reporte: ReporteOrdenMerito | null;
    error: { error: unknown; mensaje: string } | null;
  } | null>(null);
  const [imprimiendo, setImprimiendo] = useState(false);

  useEffect(() => {
    if (!parametrosValidos) return;
    let cancelado = false;
    ordenMeritoApi
      .reporte(idPuesto, idEvaluacion)
      .then((datos) => !cancelado && setResultado({ clave, reporte: datos, error: null }))
      .catch((e: unknown) => !cancelado
        && setResultado({ clave, reporte: null, error: { error: e, mensaje: mensajeDeError(e) } }));
    return () => {
      cancelado = true;
    };
  }, [parametrosValidos, idPuesto, idEvaluacion, clave]);

  const actual = resultado?.clave === clave ? resultado : null;
  const reporte = actual?.reporte ?? null;
  const error = parametrosValidos
    ? actual?.error ?? null
    : { error: null, mensaje: "El puesto o la evaluación indicados no son válidos." };

  // Al imprimir se muestran todas las filas, no sólo la página actual de cada tabla.
  useEffect(() => {
    const antes = () => flushSync(() => setImprimiendo(true));
    const despues = () => setImprimiendo(false);
    window.addEventListener("beforeprint", antes);
    window.addEventListener("afterprint", despues);
    return () => {
      window.removeEventListener("beforeprint", antes);
      window.removeEventListener("afterprint", despues);
    };
  }, []);

  const volver = () => router.push("/orden-meritos");

  if (error) {
    return (
      <>
        <h1 className={styles.titulo}>Orden de mérito</h1>
        <AvisoError error={error.error} mensaje={error.mensaje} />
        <div className={styles.pie}>
          <button type="button" className={`${styles.boton} ${styles.botonGris}`} onClick={volver}>Volver</button>
        </div>
      </>
    );
  }

  if (!reporte) {
    return (
      <>
        <h1 className={styles.titulo}>Orden de mérito</h1>
        <p className={styles.ayuda} aria-busy="true">Generando el orden de mérito…</p>
      </>
    );
  }

  const resto = [
    ...reporte.candidatosFueraDeOrden,
    ...reporte.candidatosIncompletos,
    ...reporte.candidatosEnProceso,
    ...reporte.candidatosActivos,
    ...reporte.candidatosSinContestar,
  ];

  return (
    <>
      <h1 className={styles.titulo}>Orden de mérito para {reporte.nombreEmpresa} - {reporte.nombrePuesto}</h1>

      <dl className={styles.datos}>
        <div><dt>Empresa:</dt><dd>{reporte.nombreEmpresa}</dd></div>
        <div><dt>Puesto:</dt><dd>{reporte.nombrePuesto}</dd></div>
        <div><dt>Emitido por:</dt><dd>{reporte.emitidoPor}</dd></div>
        <div><dt>Fecha/Hora de emisión:</dt><dd>{fechaHora(reporte.fechaEmision)}</dd></div>
      </dl>

      <TablaCandidatos
        titulo="Candidatos que completaron los cuestionarios y superaron el puntaje mínimo requerido"
        tipo="orden"
        candidatos={reporte.candidatosDentroDeOrden}
        vacio="Ningún candidato superó el puntaje mínimo requerido."
        sinPaginar={imprimiendo}
      />
      <TablaCandidatos
        titulo="Candidatos que no finalizaron los cuestionarios o no llegaron al mínimo requerido"
        tipo="resto"
        candidatos={resto}
        vacio="No hay candidatos en esta situación."
        sinPaginar={imprimiendo}
      />

      <div className={styles.pie}>
        <button type="button" className={`${styles.boton} ${styles.botonGris}`} onClick={volver}>Cancelar</button>
        <button type="button" className={`${styles.boton} ${styles.botonPrimario}`} onClick={() => window.print()}>Imprimir</button>
      </div>
    </>
  );
}

export default function ReporteOrdenMeritoPage() {
  return (
    <div className={styles.shell}>
      <div className={styles.noImprimir}><MenuPrincipal activePath="/orden-meritos" /></div>
      <main className={styles.main}>
        <div className={styles.noImprimir}><BarraSuperior pagina="Orden de mérito" /></div>
        <div className={styles.content}>
          <Suspense fallback={<p className={styles.ayuda}>Cargando…</p>}>
            <Reporte />
          </Suspense>
        </div>
      </main>
    </div>
  );
}
