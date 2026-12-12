"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { fechaCorta, type EvaluacionOrdenMerito, type PuestoOrdenMerito } from "@/lib/ordenMerito";
import styles from "./ordenMerito.module.css";

type Props = {
  puesto: PuestoOrdenMerito;
  evaluaciones: EvaluacionOrdenMerito[];
  onCerrar: () => void;
};

/** Modal "Seleccione una o todas las evaluaciones" del CU 28. */
export default function EmitirOrdenModal({ puesto, evaluaciones, onCerrar }: Props) {
  const router = useRouter();
  const [seleccion, setSeleccion] = useState("");
  const [intentado, setIntentado] = useState(false);
  const falta = intentado && seleccion === "";

  useEffect(() => {
    const alTeclear = (e: KeyboardEvent) => e.key === "Escape" && onCerrar();
    window.addEventListener("keydown", alTeclear);
    return () => window.removeEventListener("keydown", alTeclear);
  }, [onCerrar]);

  function generar() {
    setIntentado(true);
    if (seleccion === "") return;
    router.push(`/orden-meritos/${puesto.id}?evaluacion=${seleccion}`);
  }

  return (
    <div className={styles.fondoModal} onClick={onCerrar}>
      <div className={styles.modal} role="dialog" aria-modal="true" aria-labelledby="titulo-modal" onClick={(e) => e.stopPropagation()}>
        <h2 id="titulo-modal">{puesto.nombre}</h2>
        <p>Seleccione una o todas las evaluaciones</p>
        <div className={styles.campo}>
          <select
            id="evaluacion"
            className={`${styles.entrada} ${falta ? styles.invalido : ""}`}
            value={seleccion}
            onChange={(e) => setSeleccion(e.target.value)}
            aria-label="Evaluación"
            aria-invalid={falta}
            aria-describedby={falta ? "evaluacion-error" : undefined}
          >
            <option value="">Seleccione evaluación</option>
            <option value="todas" style={{ fontWeight: 700 }}>Todas</option>
            {evaluaciones.map((e) => (
              <option key={e.id} value={String(e.id)}>
                {`${fechaCorta(e.fechaCreacion)} - Candidatos:${e.candidatos} - Evaluaciones Completadas:${e.evaluacionesCompletadas}`}
              </option>
            ))}
          </select>
          {falta && <p id="evaluacion-error" className={styles.errorCampo}>* Campo obligatorio</p>}
        </div>
        <div className={styles.accionesModal}>
          <button type="button" className={`${styles.boton} ${styles.botonGris}`} onClick={onCerrar}>Cancelar</button>
          <button type="button" className={`${styles.boton} ${styles.botonPrimario}`} onClick={generar}>Generar</button>
        </div>
      </div>
    </div>
  );
}
