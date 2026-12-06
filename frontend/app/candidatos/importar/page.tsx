"use client";

import { ChangeEvent, FormEvent, useState } from "react";
import styles from "./page.module.css";

type FilaRechazada = { fila: number; motivo: string };
type ResumenImportacion = {
  cantidadImportados: number;
  filasRechazadas: FilaRechazada[];
};
type ErrorApi = { mensaje?: string };

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export default function ImportarCandidatosPage() {
  const [archivo, setArchivo] = useState<File | null>(null);
  const [resumen, setResumen] = useState<ResumenImportacion | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [cargando, setCargando] = useState(false);

  function seleccionarArchivo(event: ChangeEvent<HTMLInputElement>) {
    const seleccionado = event.target.files?.[0] ?? null;
    setResumen(null);
    setError(null);
    if (seleccionado && !seleccionado.name.toLowerCase().endsWith(".csv")) {
      setArchivo(null);
      event.target.value = "";
      setError("Seleccioná un archivo con extensión .csv.");
      return;
    }
    setArchivo(seleccionado);
  }

  async function importar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    setResumen(null);
    if (!archivo) {
      setError("Seleccioná un archivo CSV antes de importar.");
      return;
    }

    const datos = new FormData();
    datos.append("archivo", archivo);
    setCargando(true);
    try {
      const respuesta = await fetch(`${API_URL}/api/candidatos/importar`, {
        method: "POST",
        credentials: "include",
        body: datos,
      });
      const cuerpo = (await respuesta.json()) as ResumenImportacion & ErrorApi;
      if (!respuesta.ok) throw new Error(cuerpo.mensaje ?? "No se pudo procesar el archivo.");
      setResumen(cuerpo);
    } catch (e) {
      setError(e instanceof Error ? e.message : "No se pudo conectar con el servidor.");
    } finally {
      setCargando(false);
    }
  }

  return (
    <main className={styles.page}>
      <section className={styles.card}>
        <a className={styles.backLink} href="/">← Inicio</a>
        <h1>Importar candidatos</h1>
        <p className={styles.description}>
          Subí un CSV con los datos de candidatos. Las filas válidas se guardan y las rechazadas
          aparecen en el resumen.
        </p>

        <form onSubmit={importar} className={styles.form}>
          <label htmlFor="archivo">Archivo CSV</label>
          <input id="archivo" type="file" accept=".csv,text/csv" onChange={seleccionarArchivo} disabled={cargando} />
          {archivo && <p className={styles.fileName}>Seleccionado: {archivo.name}</p>}
          <button type="submit" disabled={cargando}>
            {cargando ? "Importando…" : "Importar archivo"}
          </button>
        </form>

        {error && <p className={styles.error} role="alert">{error}</p>}

        {resumen && (
          <section className={styles.results} aria-live="polite">
            <h2>Resultado de la importación</h2>
            <p>Importados: <strong>{resumen.cantidadImportados}</strong></p>
            <p>Rechazados: <strong>{resumen.filasRechazadas.length}</strong></p>
            {resumen.filasRechazadas.length > 0 && (
              <div className={styles.tableContainer}>
                <table>
                  <thead><tr><th>Fila</th><th>Motivo del rechazo</th></tr></thead>
                  <tbody>
                    {resumen.filasRechazadas.map((fila, index) => (
                      <tr key={`${fila.fila}-${index}`}>
                        <td>{fila.fila}</td><td>{fila.motivo}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )}
      </section>
    </main>
  );
}
