"use client";

// CU 28 — Emitir orden de mérito: búsqueda de puestos y selección de evaluaciones.

import { useCallback, useEffect, useMemo, useState } from "react";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import AvisoError from "@/components/orden-merito/AvisoError";
import EmitirOrdenModal from "@/components/orden-merito/EmitirOrdenModal";
import Paginador from "@/components/orden-merito/Paginador";
import styles from "@/components/orden-merito/ordenMerito.module.css";
import { mensajeDeError, ApiError } from "@/lib/http";
import {
  ordenMeritoApi,
  type EvaluacionOrdenMerito,
  type FiltroBusqueda,
  type FiltrosOrdenMerito,
  type Pagina,
  type PuestoOrdenMerito,
} from "@/lib/ordenMerito";

const TAMANIO_PAGINA = 10;
const FILTRO_VACIO: FiltroBusqueda = { idEmpresa: "", idPuesto: "", codigo: "" };

type Aviso = { error: unknown; mensaje: string; resaltado?: string };

export default function OrdenMeritoPage() {
  const [opciones, setOpciones] = useState<FiltrosOrdenMerito | null>(null);
  const [aviso, setAviso] = useState<Aviso | null>(null);

  const [filtro, setFiltro] = useState<FiltroBusqueda>(FILTRO_VACIO);
  const [aplicado, setAplicado] = useState<FiltroBusqueda | null>(null);
  const [faltaParametro, setFaltaParametro] = useState(false);
  const [resultado, setResultado] = useState<Pagina<PuestoOrdenMerito> | null>(null);
  const [buscando, setBuscando] = useState(false);

  const [verificando, setVerificando] = useState<number | null>(null);
  const [modal, setModal] = useState<{ puesto: PuestoOrdenMerito; evaluaciones: EvaluacionOrdenMerito[] } | null>(null);

  useEffect(() => {
    ordenMeritoApi
      .filtros()
      .then(setOpciones)
      .catch((error: unknown) => setAviso({ error, mensaje: mensajeDeError(error) }));
  }, []);

  const puestosDisponibles = useMemo(
    () => (opciones?.puestos ?? []).filter((p) => filtro.idEmpresa === "" || String(p.idEmpresa) === filtro.idEmpresa),
    [opciones, filtro.idEmpresa],
  );

  function cambiarEmpresa(idEmpresa: string) {
    const sigueValido = (opciones?.puestos ?? []).some(
      (p) => String(p.id) === filtro.idPuesto && (idEmpresa === "" || String(p.idEmpresa) === idEmpresa),
    );
    setFiltro({ ...filtro, idEmpresa, idPuesto: sigueValido ? filtro.idPuesto : "" });
  }

  const cargar = useCallback(async (criterio: FiltroBusqueda, pagina: number) => {
    setBuscando(true);
    setAviso(null);
    try {
      setResultado(await ordenMeritoApi.puestos(criterio, pagina, TAMANIO_PAGINA));
      setAplicado(criterio);
    } catch (error) {
      setAviso({ error, mensaje: mensajeDeError(error) });
    } finally {
      setBuscando(false);
    }
  }, []);

  function buscar() {
    const sinParametros = filtro.idEmpresa === "" && filtro.idPuesto === "" && filtro.codigo.trim() === "";
    setFaltaParametro(sinParametros);
    if (sinParametros) return;
    void cargar({ ...filtro }, 0);
  }

  async function emitir(puesto: PuestoOrdenMerito) {
    setAviso(null);
    setVerificando(puesto.id);
    try {
      const evaluaciones = await ordenMeritoApi.evaluaciones(puesto.id);
      setModal({ puesto, evaluaciones });
    } catch (error) {
      // 422: "El puesto X no tiene evaluaciones asignadas." / "No se ha completado ninguna evaluación para el puesto X."
      const esDeNegocio = error instanceof ApiError && error.status === 422;
      setAviso({ error, mensaje: mensajeDeError(error), resaltado: esDeNegocio ? puesto.nombre : undefined });
    } finally {
      setVerificando(null);
    }
  }

  return (
    <div className={styles.shell}>
      <div className={styles.noImprimir}><MenuPrincipal activePath="/orden-meritos" /></div>
      <main className={styles.main}>
        <div className={styles.noImprimir}><BarraSuperior pagina="Orden de mérito" /></div>
        <div className={styles.content}>
          <p className={styles.eyebrow}>REPORTES</p>
          <h1 className={styles.titulo}>Emitir orden de mérito</h1>

          {aviso && <AvisoError error={aviso.error} mensaje={aviso.mensaje} resaltado={aviso.resaltado} />}

          <form
            className={`${styles.panel} ${styles.filtros}`}
            onSubmit={(e) => {
              e.preventDefault();
              buscar();
            }}
          >
            <div className={styles.campo}>
              <label htmlFor="empresa">Empresa</label>
              <select id="empresa" className={styles.entrada} value={filtro.idEmpresa} disabled={!opciones} onChange={(e) => cambiarEmpresa(e.target.value)}>
                <option value="">Todas las empresas</option>
                {(opciones?.empresas ?? []).map((e) => (
                  <option key={e.id} value={String(e.id)}>{e.nombre}</option>
                ))}
              </select>
            </div>
            <div className={styles.campo}>
              <label htmlFor="puesto">Puesto</label>
              <select id="puesto" className={styles.entrada} value={filtro.idPuesto} disabled={!opciones} onChange={(e) => setFiltro({ ...filtro, idPuesto: e.target.value })}>
                <option value="">Todos los puestos</option>
                {puestosDisponibles.map((p) => (
                  <option key={p.id} value={String(p.id)}>{p.nombre}</option>
                ))}
              </select>
            </div>
            <div className={styles.campo}>
              <label htmlFor="codigo">Código</label>
              <input
                id="codigo"
                className={styles.entrada}
                type="text"
                maxLength={50}
                placeholder="Ingrese un código"
                value={filtro.codigo}
                onChange={(e) => setFiltro({ ...filtro, codigo: e.target.value })}
              />
            </div>
            <button type="submit" className={`${styles.boton} ${styles.botonPrimario}`} disabled={buscando}>
              {buscando ? "Buscando…" : "Buscar"}
            </button>
          </form>

          {(resultado === null || faltaParametro) && (
            <p className={`${styles.ayuda} ${faltaParametro ? styles.ayudaError : ""}`} role={faltaParametro ? "alert" : undefined}>
              Ingrese al menos un parámetro de búsqueda.
            </p>
          )}

          {resultado && (
            <>
              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  <thead>
                    <tr>
                      <th scope="col">Código</th>
                      <th scope="col">Nombre del puesto</th>
                      <th scope="col">Empresa</th>
                      <th scope="col" className={styles.num}>Candidatos</th>
                      <th scope="col" className={styles.num}>Evaluaciones completadas</th>
                      <th scope="col"><span className={styles.soloLectores}>Acción</span></th>
                    </tr>
                  </thead>
                  <tbody>
                    {resultado.contenido.length === 0 ? (
                      <tr><td colSpan={6} className={styles.vacia}>No se encontraron puestos con los filtros indicados.</td></tr>
                    ) : (
                      resultado.contenido.map((p) => (
                        <tr key={p.id}>
                          <td>{p.codigo}</td>
                          <td>{p.nombre}</td>
                          <td>{p.empresa}</td>
                          <td className={styles.num}>{p.candidatos}</td>
                          <td className={styles.num}>{p.evaluacionesCompletadas}</td>
                          <td className={styles.accion}>
                            <button type="button" className={`${styles.boton} ${styles.botonChico}`} disabled={verificando !== null} onClick={() => void emitir(p)}>
                              {verificando === p.id ? "Verificando…" : "Emitir orden de mérito"}
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
              <Paginador
                pagina={resultado.pagina + 1}
                totalPaginas={resultado.totalPaginas}
                onCambiar={(p) => aplicado && void cargar(aplicado, p - 1)}
              />
            </>
          )}
        </div>
      </main>

      {modal && <EmitirOrdenModal puesto={modal.puesto} evaluaciones={modal.evaluaciones} onCerrar={() => setModal(null)} />}
    </div>
  );
}
