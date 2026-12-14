"use client";

import { useState } from "react";
import { fechaCorta, numero, type CandidatoResultado } from "@/lib/ordenMerito";
import Paginador from "./Paginador";
import styles from "./ordenMerito.module.css";

const FILAS_POR_PAGINA = 10;

type Props = {
  titulo: string;
  /** "orden": columna "#"; "resto": columna "Cuestionario" (Completo / Incompleto). */
  tipo: "orden" | "resto";
  candidatos: CandidatoResultado[];
  vacio: string;
  /** Muestra todas las filas sin paginar (para imprimir). */
  sinPaginar: boolean;
};

/** Tabla del reporte con su propio paginador (se pagina en el navegador: el reporte ya viene completo). */
export default function TablaCandidatos({ titulo, tipo, candidatos, vacio, sinPaginar }: Props) {
  const [pagina, setPagina] = useState(1);
  const totalPaginas = Math.max(1, Math.ceil(candidatos.length / FILAS_POR_PAGINA));
  const actual = Math.min(pagina, totalPaginas);
  const desde = sinPaginar ? 0 : (actual - 1) * FILAS_POR_PAGINA;
  const visibles = sinPaginar ? candidatos : candidatos.slice(desde, desde + FILAS_POR_PAGINA);

  return (
    <section>
      <h2 className={styles.subtitulo}>{titulo}</h2>
      <div className={styles.tablaWrap}>
        <table className={styles.tabla}>
          <thead>
            <tr>
              {tipo === "orden" && <th scope="col">#</th>}
              <th scope="col">Nombre</th>
              <th scope="col">Apellido</th>
              <th scope="col">Tipo documento</th>
              <th scope="col">Nro. documento</th>
              <th scope="col">Nro. candidato</th>
              {tipo === "resto" && <th scope="col">Cuestionario</th>}
              <th scope="col" className={styles.num}>Puntaje</th>
              <th scope="col">Fecha inicio</th>
              <th scope="col">Fecha fin</th>
              <th scope="col" className={styles.num}>Accesos</th>
            </tr>
          </thead>
          <tbody>
            {visibles.length === 0 ? (
              <tr><td colSpan={10} className={styles.vacia}>{vacio}</td></tr>
            ) : (
              visibles.map((c, i) => {
                const completo = c.estado === "COMPLETADO";
                return (
                  <tr key={`${c.nroCandidato}-${desde + i}`}>
                    {tipo === "orden" && <td>{desde + i + 1}</td>}
                    <td>{c.nombre}</td>
                    <td>{c.apellido}</td>
                    <td>{c.tipoDocumento}</td>
                    <td>{c.nroDocumento}</td>
                    <td>{c.nroCandidato}</td>
                    {tipo === "resto" && <td>{completo ? "Completo" : "Incompleto"}</td>}
                    <td className={styles.num}>{completo ? numero(c.puntaje) : "-"}</td>
                    <td>{fechaCorta(c.fechaInicio)}</td>
                    <td>{fechaCorta(c.fechaFin)}</td>
                    <td className={styles.num}>{c.cantidadAccesos}</td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
      {!sinPaginar && <Paginador pagina={actual} totalPaginas={totalPaginas} onCambiar={setPagina} />}
    </section>
  );
}
