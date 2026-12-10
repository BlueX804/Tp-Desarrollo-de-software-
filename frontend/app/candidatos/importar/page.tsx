"use client";

import { ChangeEvent, DragEvent, FormEvent, useEffect, useRef, useState } from "react";
import Link from "next/link";
import styles from "./page.module.css";
import BarraSuperior from "../../../components/BarraSuperior";

type FilaRechazada = { fila: number; motivo: string };
type ResumenImportacion = {
  cantidadImportados: number;
  filasRechazadas: FilaRechazada[];
};
type ErrorApi = { mensaje?: string; message?: string; detail?: string };
type VistaPrevia = { encabezados: string[]; filas: string[][]; total: number };
type EstadoArchivo = "listo" | "importando" | "completado" | "error";
type ArchivoCsv = {
  id: string;
  archivo: File;
  vistaPrevia: VistaPrevia;
  estado: EstadoArchivo;
  resumen?: ResumenImportacion;
  error?: string;
};

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const COLUMNAS_REQUERIDAS = [
  "nroCandidato",
  "tipoDocumento",
  "nroDocumento",
  "nombre",
  "apellido",
  "fechaNacimiento",
  "genero",
  "email",
  "escolaridad",
  "nacionalidad",
];

function parsearCsv(texto: string): string[][] {
  const filas: string[][] = [];
  let fila: string[] = [];
  let campo = "";
  let entreComillas = false;
  let comillaCerrada = false;

  for (let i = 0; i < texto.length; i += 1) {
    const caracter = texto[i];
    if (caracter === '"') {
      if (entreComillas && texto[i + 1] === '"') {
        campo += '"';
        i += 1;
      } else if (entreComillas) {
        entreComillas = false;
        comillaCerrada = true;
      } else if (campo === "" && !comillaCerrada) {
        entreComillas = true;
      } else {
        throw new Error("El CSV contiene comillas fuera de lugar.");
      }
    } else if (caracter === "," && !entreComillas) {
      fila.push(campo);
      campo = "";
      comillaCerrada = false;
    } else if ((caracter === "\n" || caracter === "\r") && !entreComillas) {
      if (caracter === "\r" && texto[i + 1] === "\n") i += 1;
      fila.push(campo);
      if (fila.some((valor) => valor.trim() !== "")) filas.push(fila);
      fila = [];
      campo = "";
      comillaCerrada = false;
    } else if (comillaCerrada) {
      throw new Error("El CSV contiene texto después de cerrar una comilla.");
    } else {
      campo += caracter;
    }
  }

  if (entreComillas) throw new Error("El CSV tiene comillas sin cerrar.");
  fila.push(campo);
  if (fila.some((valor) => valor.trim() !== "")) filas.push(fila);
  return filas;
}

function leerArchivo(archivo: File, informarProgreso: (porcentaje: number) => void) {
  return new Promise<string>((resolve, reject) => {
    const lector = new FileReader();
    lector.onprogress = (evento) => {
      if (evento.lengthComputable) informarProgreso(Math.round((evento.loaded / evento.total) * 100));
    };
    lector.onerror = () => reject(new Error("No se pudo leer el archivo seleccionado."));
    lector.onload = () => resolve(String(lector.result ?? ""));
    lector.readAsText(archivo, "UTF-8");
  });
}

function validarCsv(archivo: File, texto: string): VistaPrevia {
  if (archivo.size === 0) throw new Error("El archivo está vacío.");

  const registros = parsearCsv(texto);
  if (registros.length < 2) throw new Error("El CSV debe tener encabezados y al menos una fila de datos.");

  const encabezados = registros[0].map((valor, indice) =>
    (indice === 0 ? valor.replace(/^\uFEFF/, "") : valor).trim(),
  );
  const columnasNormalizadas = encabezados.map((valor) => valor.replace(/[^a-z0-9]/gi, "").toLowerCase());
  if (columnasNormalizadas.some((valor) => !valor)
      || new Set(columnasNormalizadas).size !== columnasNormalizadas.length) {
    throw new Error("El encabezado contiene columnas vacías o duplicadas.");
  }

  const requeridas = COLUMNAS_REQUERIDAS.map((valor) => valor.toLowerCase());
  const faltantes = requeridas.filter((valor) => !columnasNormalizadas.includes(valor));
  if (faltantes.length > 0) {
    throw new Error("Faltan columnas requeridas: " + faltantes.join(", ") + ".");
  }

  const filaInconsistente = registros.slice(1).findIndex((registro) => registro.length !== encabezados.length);
  if (filaInconsistente >= 0) {
    throw new Error(`La fila ${filaInconsistente + 2} tiene una cantidad de columnas distinta al encabezado.`);
  }

  return { encabezados, filas: registros.slice(1, 11), total: registros.length - 1 };
}

function importarArchivo(archivo: File, informarProgreso: (porcentaje: number) => void) {
  const datos = new FormData();
  datos.append("archivo", archivo);

  return new Promise<ResumenImportacion>((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open("POST", API_URL + "/api/candidatos/importar");
    xhr.withCredentials = true;
    xhr.upload.onprogress = (evento) => {
      if (evento.lengthComputable) informarProgreso(Math.round((evento.loaded / evento.total) * 100));
    };
    xhr.onerror = () => reject(new Error("No se pudo conectar con la API en " + API_URL + ". Verificá que el backend esté iniciado."));
    xhr.onload = () => {
      let cuerpo: Partial<ResumenImportacion> & ErrorApi = {};
      try {
        cuerpo = JSON.parse(xhr.responseText) as Partial<ResumenImportacion> & ErrorApi;
      } catch {
        // El servidor puede responder sin JSON ante un error HTTP.
      }
      if (xhr.status >= 200 && xhr.status < 300
          && typeof cuerpo.cantidadImportados === "number"
          && Array.isArray(cuerpo.filasRechazadas)) {
        informarProgreso(100);
        resolve(cuerpo as ResumenImportacion);
      } else if (xhr.status === 401 || xhr.status === 403) {
        reject(new Error("No tenés autorización para importar candidatos."));
      } else {
        reject(new Error(cuerpo.mensaje ?? cuerpo.message ?? cuerpo.detail ?? "No se pudo procesar el archivo."));
      }
    };
    xhr.send(datos);
  });
}

export default function ImportarCandidatosPage() {
  const inputRef = useRef<HTMLInputElement>(null);
  const [archivos, setArchivos] = useState<ArchivoCsv[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [cargando, setCargando] = useState(false);
  const [faseCarga, setFaseCarga] = useState<"lectura" | "subida" | null>(null);
  const [arrastrando, setArrastrando] = useState(false);
  const [progreso, setProgreso] = useState(0);

  useEffect(() => {
    if (!error) return;
    const timeout = window.setTimeout(() => setError(null), 5 * 60 * 1000);
    return () => window.clearTimeout(timeout);
  }, [error]);

  async function agregarArchivos(seleccionados: FileList | File[]) {
    const nuevos = Array.from(seleccionados);
    if (nuevos.length === 0) return;

    setError(null);
    setFaseCarga("lectura");
    setProgreso(0);
    const validos: ArchivoCsv[] = [];
    const rechazados: string[] = [];

    for (const [indice, archivo] of nuevos.entries()) {
      if (!archivo.name.toLowerCase().endsWith(".csv")) {
        rechazados.push(`${archivo.name}: el archivo debe tener formato CSV (.csv).`);
        setProgreso(Math.round(((indice + 1) / nuevos.length) * 100));
        continue;
      }
      try {
        const texto = await leerArchivo(archivo, (avance) => {
          setProgreso(Math.round(((indice + avance / 100) / nuevos.length) * 100));
        });
        const vistaPrevia = validarCsv(archivo, texto);
        validos.push({
          id: crypto.randomUUID(),
          archivo,
          vistaPrevia,
          estado: "listo",
        });
      } catch (e) {
        rechazados.push(`${archivo.name}: ${e instanceof Error ? e.message : "No se pudo interpretar el CSV."}`);
      }
      setProgreso(Math.round(((indice + 1) / nuevos.length) * 100));
    }

    if (validos.length > 0) setArchivos((actuales) => [...actuales, ...validos]);
    if (rechazados.length > 0) setError(rechazados.join(" "));
    setFaseCarga(null);
    if (inputRef.current) inputRef.current.value = "";
  }

  function alSeleccionar(event: ChangeEvent<HTMLInputElement>) {
    void agregarArchivos(event.target.files ?? []);
  }

  function alSoltar(event: DragEvent<HTMLDivElement>) {
    event.preventDefault();
    setArrastrando(false);
    void agregarArchivos(event.dataTransfer.files);
  }

  async function importar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const pendientes = archivos.filter((archivo) => archivo.estado === "listo" || archivo.estado === "error");
    if (pendientes.length === 0) {
      setError("Agregá y revisá al menos un archivo CSV antes de importarlo.");
      return;
    }

    setError(null);
    setCargando(true);
    setFaseCarga("subida");
    setProgreso(0);
    const erroresImportacion: string[] = [];

    for (const [indice, seleccionado] of pendientes.entries()) {
      setArchivos((actuales) => actuales.map((archivo) =>
        archivo.id === seleccionado.id ? { ...archivo, estado: "importando", error: undefined } : archivo,
      ));
      try {
        const resumen = await importarArchivo(seleccionado.archivo, (avance) => {
          setProgreso(Math.round(((indice + avance / 100) / pendientes.length) * 100));
        });
        setArchivos((actuales) => actuales.map((archivo) =>
          archivo.id === seleccionado.id ? { ...archivo, estado: "completado", resumen } : archivo,
        ));
      } catch (e) {
        const mensaje = e instanceof Error ? e.message : "No se pudo procesar la importación.";
        erroresImportacion.push(`${seleccionado.archivo.name}: ${mensaje}`);
        setArchivos((actuales) => actuales.map((archivo) =>
          archivo.id === seleccionado.id ? { ...archivo, estado: "error", error: mensaje } : archivo,
        ));
      }
    }

    if (erroresImportacion.length > 0) setError(erroresImportacion.join(" "));
    setCargando(false);
    setFaseCarga(null);
  }

  const pendientes = archivos.filter((archivo) => archivo.estado === "listo" || archivo.estado === "error").length;

  return (
    <div className={styles.shell}>
      <aside className={styles.sidebar}>
        <Link className={styles.brand} href="/" aria-label="Capit@l Humano, inicio">
          <span className={styles.brandMark}>CH</span>
          <span><strong>Capit@l Humano</strong><small>Gestión de evaluaciones</small></span>
        </Link>
        <div className={styles.navCaption}>MENÚ PRINCIPAL</div>
        <nav className={styles.navigation} aria-label="Navegación principal">
          <Link href="/" className={styles.navItem}><span className={styles.navIcon}>⌂</span>Inicio</Link>
          <Link href="/candidatos" className={styles.navItem}>
            <span className={styles.navIcon}>♙</span>Ver candidatos
          </Link>
          <Link href="/candidatos/importar" aria-current="page" className={`${styles.navItem} ${styles.navActive}`}>
            <span className={styles.navIcon}>↑</span>Importar CSV
          </Link>
          <Link href="/" className={styles.navItem}><span className={styles.navIcon}>▤</span>Evaluaciones</Link>
        </nav>
        <div className={styles.sidebarFoot}>Sistema de evaluación de perfiles</div>
      </aside>

      <main className={styles.main}>
        <BarraSuperior pagina="Candidatos" />

        <div className={styles.content}>
          <div className={styles.pageHeading}>
            <div>
              <p className={styles.eyebrow}>GESTIÓN DE CANDIDATOS</p>
              <h1>Importar candidatos</h1>
              <p className={styles.intro}>Incorporá candidatos al sistema cargando uno o varios archivos CSV.</p>
            </div>
            <Link className={styles.backLink} href="/">← Volver al inicio</Link>
          </div>

          <div className={styles.columns}>
            <section className={styles.panel} aria-labelledby="upload-title">
              <div className={styles.panelHeading}>
                <span className={styles.step}>1</span>
                <div><h2 id="upload-title">Seleccioná los archivos</h2><p>Elegí uno o varios CSV con los datos a importar.</p></div>
              </div>

              <form onSubmit={importar}>
                <div
                  className={`${styles.dropzone} ${arrastrando ? styles.dropzoneActive : ""} ${archivos.length > 0 ? styles.dropzoneSelected : ""}`}
                  onDragOver={(event) => { event.preventDefault(); setArrastrando(true); }}
                  onDragLeave={() => setArrastrando(false)}
                  onDrop={alSoltar}
                >
                  <input
                    ref={inputRef}
                    id="archivos"
                    className={styles.fileInput}
                    type="file"
                    accept=".csv,text/csv"
                    multiple
                    onChange={alSeleccionar}
                    disabled={cargando || faseCarga === "lectura"}
                  />
                  <span className={styles.uploadIcon} aria-hidden="true">↑</span>
                  <strong>Arrastrá tus archivos acá</strong>
                  <span>o <label htmlFor="archivos" className={styles.chooseLink}>buscalos en tu equipo</label></span>
                  <span className={styles.fileHint}>Formato admitido: .csv · Podés seleccionar varios</span>
                </div>

                {faseCarga && (
                  <div className={styles.progressRegion} aria-live="polite">
                    <div className={styles.progressLabels}>
                      <span>{faseCarga === "lectura" ? "Validando archivos…" : "Importando archivos…"}</span>
                      <strong>{progreso}%</strong>
                    </div>
                    <div className={styles.progressTrack} role="progressbar" aria-label={faseCarga === "lectura" ? "Validación de los archivos" : "Importación de los archivos"} aria-valuemin={0} aria-valuemax={100} aria-valuenow={progreso}>
                      <span style={{ width: `${progreso}%` }} />
                    </div>
                  </div>
                )}

                {archivos.length > 0 && (
                  <section className={styles.fileList} aria-label="Archivos CSV válidos">
                    <div className={styles.fileListHeading}>
                      <strong>Archivos válidos ({archivos.length})</strong>
                      <button className={styles.changeFile} type="button" onClick={() => inputRef.current?.click()} disabled={cargando || faseCarga === "lectura"}>
                        Agregar archivos
                      </button>
                    </div>
                    {archivos.map((seleccionado) => (
                      <article className={styles.fileCard} key={seleccionado.id}>
                        <div className={styles.fileCardHeading}>
                          <div className={styles.fileCardName}>
                            <strong>{seleccionado.archivo.name}</strong>
                            <span>{(seleccionado.archivo.size / 1024).toFixed(1)} KB · {seleccionado.vistaPrevia.total} filas de datos</span>
                          </div>
                          {seleccionado.estado !== "importando" && (
                            <button
                              className={styles.removeFile}
                              type="button"
                              onClick={() => setArchivos((actuales) => actuales.filter((archivo) => archivo.id !== seleccionado.id))}
                              disabled={cargando}
                              aria-label={`Quitar ${seleccionado.archivo.name}`}
                            >
                              ×
                            </button>
                          )}
                        </div>
                        <p className={`${styles.fileStatus} ${seleccionado.estado === "error" ? styles.fileStatusError : ""}`}>
                          {seleccionado.estado === "listo" && "Listo para importar"}
                          {seleccionado.estado === "importando" && "Importando…"}
                          {seleccionado.estado === "completado" && "Importación procesada"}
                          {seleccionado.estado === "error" && seleccionado.error}
                        </p>
                        {seleccionado.resumen && (
                          <div className={styles.fileResult}>
                            <span>Importados: <strong>{seleccionado.resumen.cantidadImportados}</strong></span>
                            <span>Rechazados: <strong>{seleccionado.resumen.filasRechazadas.length}</strong></span>
                            {seleccionado.resumen.filasRechazadas.length > 0 && (
                              <div className={styles.tableWrap}>
                                <table>
                                  <thead><tr><th>Fila</th><th>Motivo del rechazo</th></tr></thead>
                                  <tbody>{seleccionado.resumen.filasRechazadas.map((fila, index) => (
                                    <tr key={`${fila.fila}-${index}`}><td>{fila.fila}</td><td>{fila.motivo}</td></tr>
                                  ))}</tbody>
                                </table>
                              </div>
                            )}
                          </div>
                        )}
                        <details className={styles.previewDetails}>
                          <summary>Vista previa: {seleccionado.vistaPrevia.filas.length} de {seleccionado.vistaPrevia.total} filas</summary>
                          <div className={styles.previewTableWrap}>
                            <table className={styles.previewTable}>
                              <thead><tr><th>#</th>{seleccionado.vistaPrevia.encabezados.map((encabezado, indice) => <th key={`${encabezado}-${indice}`}>{encabezado}</th>)}</tr></thead>
                              <tbody>{seleccionado.vistaPrevia.filas.map((fila, filaIndice) => (
                                <tr key={filaIndice}><td>{filaIndice + 2}</td>{seleccionado.vistaPrevia.encabezados.map((_, columnaIndice) => <td key={columnaIndice}>{fila[columnaIndice] ?? "—"}</td>)}</tr>
                              ))}</tbody>
                            </table>
                          </div>
                        </details>
                      </article>
                    ))}
                  </section>
                )}

                {error && (
                  <div className={styles.error} role="alert">
                    <span aria-hidden="true">!</span>
                    {error}
                    <button className={styles.errorDismiss} type="button" onClick={() => setError(null)} aria-label="Cerrar aviso">×</button>
                  </div>
                )}

                <button className={styles.submitButton} type="submit" disabled={cargando || faseCarga === "lectura" || pendientes === 0}>
                  {cargando ? <><span className={styles.spinner} />Importando…</> : `Importar ${pendientes} archivo${pendientes === 1 ? "" : "s"}`}
                </button>
                <p className={styles.privacyNote}>Cada archivo se valida por separado. Un error no impide importar los demás CSV válidos.</p>
              </form>
            </section>

            <aside className={styles.helpPanel}>
              <div className={styles.helpIcon}>i</div>
              <h2>Formato del archivo</h2>
              <p>Cada CSV debe incluir estas columnas en la primera fila:</p>
              <div className={styles.codeBlock}>nro_candidato, tipo_documento,<br />nro_documento, nombre, apellido,<br />fecha_nacimiento, genero, email,<br />escolaridad, nacionalidad</div>
              <ul>
                <li>Tipo de documento: DNI, LE, LC o PP.</li>
                <li>Género: H o M.</li>
                <li>Fecha: AAAA-MM-DD o DD/MM/AAAA.</li>
                <li>Se aceptan encabezados con guion bajo o camelCase.</li>
              </ul>
              <a className={styles.exampleLink} href="/candidatos_ejemplo.csv" download>↓ Descargar CSV de ejemplo</a>
            </aside>
          </div>
        </div>
      </main>
    </div>
  );
}
