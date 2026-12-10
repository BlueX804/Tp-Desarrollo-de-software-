"use client";

import { FormEvent, useState } from "react";
import { useRouter } from "next/navigation";
import styles from "./page.module.css";
import BarraSuperior from "../../../components/BarraSuperior";
import MenuPrincipal from "../../../components/MenuPrincipal";

export default function SeleccionarPreguntaPage() {
  const router = useRouter();
  const [idPregunta, setIdPregunta] = useState("");
  const [error, setError] = useState<string | null>(null);

  function abrirPregunta(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const id = Number(idPregunta);
    if (!Number.isSafeInteger(id) || id <= 0) {
      setError("Ingresá un identificador numérico válido.");
      return;
    }
    router.push(`/preguntas/${id}/opciones`);
  }

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/preguntas/opciones" />
      <main className={styles.page}>
        <BarraSuperior pagina="Administrar opciones" />
        <section className={styles.panel}>
          <h1>Administrar opciones</h1>
          <p className={styles.description}>Ingresá el identificador de una pregunta activa para consultar y agregar sus opciones de respuesta.</p>
          <form onSubmit={abrirPregunta}>
            <label htmlFor="id-pregunta">ID de pregunta</label>
            <input id="id-pregunta" type="number" min="1" step="1" required value={idPregunta} onChange={(event) => setIdPregunta(event.target.value)} placeholder="Ej.: 1" />
            {error && <p className={styles.error} role="alert">{error}</p>}
            <button className={styles.button} type="submit">Ver opciones</button>
          </form>
          <p className={styles.hint}>Para ver IDs disponibles en desarrollo: <code>SELECT id, nombre FROM pregunta WHERE fecha_baja IS NULL;</code></p>
        </section>
      </main>
    </div>
  );
}
