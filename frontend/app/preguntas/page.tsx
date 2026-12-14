"use client";

// CU 20 — Gestionar Preguntas. Desde acá se invocan el CU 21 (Nuevo), el CU 22 (Modificar)
// y el CU 23 (Eliminar, con su confirmación en esta misma pantalla).

import { useEffect, useRef, useState, type ChangeEvent, type FormEvent, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import propios from "@/components/preguntas.module.css";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { apiDelete, apiGet, mensajeDeError } from "@/lib/http";
import {
  guardarCriterios,
  hayCriterios,
  leerCriterios,
  rutaBusqueda,
  type CompetenciaItem,
  type CriteriosBusqueda,
  type FactorItem,
  type PreguntaResumen,
} from "@/lib/preguntas";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";

const SIN_CRITERIOS: CriteriosBusqueda = { idCompetencia: "", idFactor: "", nombre: "" };

/** Estado de la baja (CU 23): primero se confirma y después se informa el resultado. */
type Baja = { pregunta: PreguntaResumen; paso: "confirmar" | "eliminando" | "eliminada" };

function MarcoAplicacion({ children }: { children: ReactNode }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/preguntas" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Gestionar preguntas" />
        {children}
      </main>
    </div>
  );
}

export default function GestionarPreguntasPage() {
  const router = useRouter();
  const [criterios, setCriterios] = useState(SIN_CRITERIOS);
  const [competencias, setCompetencias] = useState<CompetenciaItem[]>([]);
  const [factores, setFactores] = useState<FactorItem[]>([]);
  const [preguntas, setPreguntas] = useState<PreguntaResumen[] | null>(null); // null = todavía no se buscó
  const [seleccionada, setSeleccionada] = useState<number | null>(null);
  const [errores, setErrores] = useState<string[]>([]);
  const [buscando, setBuscando] = useState(false);
  const [baja, setBaja] = useState<Baja | null>(null);
  const botonCerrarRef = useRef<HTMLButtonElement>(null);

  // Paso 2: pantalla en blanco con los criterios. Si se vuelve de un alta, modificación o baja,
  // se repite la última búsqueda (flujos 3.A.2, 5.A.2 y 5.B.2: "el sistema actualiza la grilla").
  useEffect(() => {
    void iniciar();
  }, []);

  async function iniciar() {
    try {
      setCompetencias(await apiGet<CompetenciaItem[]>("/api/competencias"));
    } catch (error) {
      setErrores([mensajeDeError(error, "No se pudieron cargar las competencias")]);
      return;
    }
    const anteriores = leerCriterios();
    if (anteriores && hayCriterios(anteriores)) {
      setCriterios(anteriores);
      if (anteriores.idCompetencia) void cargarFactores(anteriores.idCompetencia);
      void buscar(anteriores);
    }
  }

  async function cargarFactores(idCompetencia: string) {
    setFactores([]);
    if (idCompetencia === "") return;
    try {
      setFactores(await apiGet<FactorItem[]>(`/api/factores?idCompetencia=${idCompetencia}`));
    } catch (error) {
      setErrores([mensajeDeError(error, "No se pudieron cargar los factores")]);
    }
  }

  /** Al elegir una competencia se cargan sólo sus factores (y se limpia el factor elegido). */
  function cambiarCompetencia(e: ChangeEvent<HTMLSelectElement>) {
    const idCompetencia = e.target.value;
    setCriterios((c) => ({ ...c, idCompetencia, idFactor: "" }));
    void cargarFactores(idCompetencia);
  }

  /** Requerimiento general de las pantallas: el texto se ingresa SIEMPRE en mayúsculas. */
  function cambiar(e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) {
    const { name, value } = e.target;
    setCriterios((c) => ({ ...c, [name]: name === "nombre" ? value.toUpperCase() : value }));
  }

  async function buscar(aplicados: CriteriosBusqueda) {
    setBuscando(true);
    setErrores([]);
    try {
      const resultado = await apiGet<PreguntaResumen[]>(rutaBusqueda(aplicados));
      setPreguntas(resultado);
      setSeleccionada((actual) => (resultado.some((p) => p.id === actual) ? actual : null));
      guardarCriterios(aplicados);
    } catch (error) {
      setErrores([mensajeDeError(error, "No se pudo realizar la búsqueda")]);
      emitirAlertaSonora();
    } finally {
      setBuscando(false);
    }
  }

  /** Paso 3: el actor ingresa al menos uno de los criterios y presiona Buscar. */
  function presionarBuscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!hayCriterios(criterios)) {
      setErrores(["Ingresá al menos uno de los criterios de búsqueda: competencia, factor o nombre de pregunta"]);
      emitirAlertaSonora();
      document.getElementById("idCompetencia")?.focus();
      return;
    }
    void buscar(criterios);
  }

  const preguntaSeleccionada = preguntas?.find((p) => p.id === seleccionada) ?? null;

  function exigirSeleccion(accion: string): PreguntaResumen | null {
    if (preguntaSeleccionada) return preguntaSeleccionada;
    setErrores([`Seleccioná una pregunta de la lista para ${accion}`]);
    emitirAlertaSonora();
    return null;
  }

  /** Flujo 3.A: Nuevo invoca el CU 21. */
  function nuevo() {
    router.push("/preguntas/nueva");
  }

  /** Flujo 5.A: Modificar invoca el CU 22. */
  function modificar() {
    const pregunta = exigirSeleccion("modificarla");
    if (pregunta) router.push(`/preguntas/${pregunta.id}/editar`);
  }

  /** Flujo 5.B: Eliminar invoca el CU 23 (paso 2: mensaje con ELIMINAR y CANCELAR). */
  function eliminar() {
    const pregunta = exigirSeleccion("eliminarla");
    if (pregunta) {
      setErrores([]);
      setBaja({ pregunta, paso: "confirmar" });
    }
  }

  /** CU 23, paso 3: baja lógica de la pregunta. */
  async function confirmarBaja() {
    if (!baja) return;
    setBaja({ ...baja, paso: "eliminando" });
    try {
      await apiDelete(`/api/preguntas/${baja.pregunta.id}`);
      setBaja({ ...baja, paso: "eliminada" });
      requestAnimationFrame(() => botonCerrarRef.current?.focus());
    } catch (error) {
      setBaja(null);
      setErrores([mensajeDeError(error, "No se pudo eliminar la pregunta")]);
      emitirAlertaSonora();
    }
  }

  /** CU 23, pasos 4 y 5: el actor presiona cualquier tecla y vuelve a la grilla actualizada (5.B.2). */
  function cerrarBaja() {
    setBaja(null);
    setSeleccionada(null);
    if (hayCriterios(criterios)) void buscar(criterios);
  }

  function salir() {
    router.push("/");
  }

  return (
    <MarcoAplicacion>
      <section className={`${estilos.contenedor} ${propios.contenedorAncho}`}>
        <header className={estilos.encabezado}>
          <p className={estilos.eyebrow}>PREGUNTAS</p>
          <h1>Gestionar preguntas</h1>
        </header>

        <div className={estilos.formulario}>
          <form className={propios.filtros} onSubmit={presionarBuscar} noValidate>
            <div className={estilos.campo}>
              <label htmlFor="idCompetencia">Competencia</label>
              <select id="idCompetencia" name="idCompetencia" value={criterios.idCompetencia} onChange={cambiarCompetencia} autoFocus>
                <option value="">— Todas —</option>
                {competencias.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nombre}
                  </option>
                ))}
              </select>
            </div>
            <div className={estilos.campo}>
              <label htmlFor="idFactor">Factor</label>
              <select
                id="idFactor"
                name="idFactor"
                value={criterios.idFactor}
                onChange={cambiar}
                disabled={criterios.idCompetencia === ""}
              >
                <option value="">{criterios.idCompetencia === "" ? "— Elija primero la competencia —" : "— Todos —"}</option>
                {factores.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.nombre}
                  </option>
                ))}
              </select>
            </div>
            <div className={estilos.campo}>
              <label htmlFor="nombre">Nombre de pregunta</label>
              <input id="nombre" name="nombre" value={criterios.nombre} onChange={cambiar} maxLength={100} />
            </div>
            <div className={estilos.botones}>
              <button type="submit" disabled={buscando}>
                Buscar
              </button>
            </div>
          </form>

          {errores.length > 0 && (
            <div className={estilos.errores} role="alert">
              <ul>
                {errores.map((m) => (
                  <li key={m}>{m}</li>
                ))}
              </ul>
            </div>
          )}

          {/* Paso 4: lista con Competencia, Factor y Pregunta. */}
          {preguntas !== null && (
            <div className={propios.grilla}>
              {preguntas.length === 0 ? (
                <p className={propios.vacio}>No hay preguntas que coincidan con los criterios de búsqueda.</p>
              ) : (
                <table className={estilos.tabla} aria-label="Preguntas encontradas">
                  <thead>
                    <tr>
                      <th>Competencia</th>
                      <th>Factor</th>
                      <th>Pregunta</th>
                    </tr>
                  </thead>
                  <tbody>
                    {preguntas.map((p) => (
                      <tr
                        key={p.id}
                        className={p.id === seleccionada ? propios.seleccionada : undefined}
                        onClick={() => setSeleccionada(p.id)}
                        onDoubleClick={() => router.push(`/preguntas/${p.id}/editar`)}
                        onKeyDown={(e) => {
                          if (e.key === "Enter" || e.key === " ") {
                            e.preventDefault();
                            setSeleccionada(p.id);
                          }
                        }}
                        tabIndex={0}
                        aria-selected={p.id === seleccionada}
                      >
                        <td>{p.nombreCompetencia}</td>
                        <td>{p.nombreFactor}</td>
                        <td>
                          <strong>{p.nombre}</strong>
                          <div className={propios.textoPregunta}>{p.texto}</div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}

          <div className={estilos.botones}>
            <button type="button" onClick={salir}>
              Salir
            </button>
            <button type="button" onClick={eliminar}>
              Eliminar
            </button>
            <button type="button" onClick={modificar}>
              Modificar
            </button>
            <button type="button" className={estilos.principal} onClick={nuevo}>
              Nuevo
            </button>
          </div>
        </div>
      </section>

      {baja && (
        <div className={propios.fondoModal}>
          {baja.paso === "eliminada" ? (
            // CU 23, paso 4: "el actor presiona cualquier tecla".
            <div
              className={propios.modal}
              role="alertdialog"
              aria-modal="true"
              aria-labelledby="mensaje-baja"
              onKeyDown={cerrarBaja}
            >
              <p id="mensaje-baja">Los datos de la pregunta {baja.pregunta.nombre} han sido eliminados del sistema.</p>
              <div className={estilos.botones}>
                <button type="button" ref={botonCerrarRef} className={estilos.principal} onClick={cerrarBaja}>
                  Aceptar
                </button>
              </div>
            </div>
          ) : (
            <div className={propios.modal} role="alertdialog" aria-modal="true" aria-labelledby="mensaje-baja">
              <p id="mensaje-baja">Los datos de la pregunta {baja.pregunta.nombre} serán eliminados del sistema.</p>
              <div className={estilos.botones}>
                {/* Flujo 3.A: CANCELAR termina el CU sin cambios. */}
                <button type="button" onClick={() => setBaja(null)} disabled={baja.paso === "eliminando"} autoFocus>
                  CANCELAR
                </button>
                <button type="button" className={propios.peligro} onClick={confirmarBaja} disabled={baja.paso === "eliminando"}>
                  ELIMINAR
                </button>
              </div>
            </div>
          )}
        </div>
      )}
    </MarcoAplicacion>
  );
}
