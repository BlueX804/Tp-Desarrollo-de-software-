"use client";

// CU 17 — Dar de alta Factor.

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { ApiError, apiGet, apiPost } from "@/lib/http";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";

const VACIO = { codigo: "", nombre: "", descripcion: "", idCompetencia: "", nroOrden: "" };

/** Menú lateral y barra superior comunes a todas las pantallas (igual que en el CU 13). */
function MarcoAplicacion({ children }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/factores/nuevo" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Dar de alta factor" />
        {children}
      </main>
    </div>
  );
}

const ETIQUETAS = {
  codigo: "Código",
  nombre: "Nombre",
  descripcion: "Descripción",
  idCompetencia: "Competencia",
  nroOrden: "Nro de orden",
};

// Campos de texto libre: se fuerzan a mayúsculas. Los demás son selecciones.
const CAMPOS_TEXTO = ["codigo", "nombre", "descripcion"];

/** Flujo 2.A: arma la lista con TODAS las omisiones, no sólo la primera. */
function buscarOmisiones(datos) {
  return Object.keys(ETIQUETAS).filter((campo) => String(datos[campo]).trim() === "");
}

export default function AltaFactorPage() {
  const router = useRouter();
  const [datos, setDatos] = useState(VACIO);
  const [competencias, setCompetencias] = useState(null); // null = cargando
  const [factoresActuales, setFactoresActuales] = useState([]); // de la competencia elegida
  const [ordenesLibres, setOrdenesLibres] = useState([]);
  const [errores, setErrores] = useState([]);
  const [invalidos, setInvalidos] = useState([]);
  const [enviando, setEnviando] = useState(false);
  const [creado, setCreado] = useState(null);
  const codigoRef = useRef(null);

  // Al entrar: traer las competencias para el combo (precondición: al menos una).
  useEffect(() => {
    apiGet("/api/competencias")
      .then(setCompetencias)
      .catch((error) => {
        setCompetencias([]);
        setErrores([error.message]);
      });
  }, []);

  /**
   * Requerimiento especial "mecanismo que facilite gestionar el orden": al elegir la
   * competencia se muestran sus factores actuales y sólo los nros de orden libres.
   * Se propone el último (agregar al final); el actor puede elegir un hueco.
   */
  async function cargarOrden(idCompetencia) {
    setFactoresActuales([]);
    setOrdenesLibres([]);
    if (idCompetencia === "") return "";
    try {
      const [factores, libres] = await Promise.all([
        apiGet(`/api/factores?idCompetencia=${idCompetencia}`),
        apiGet(`/api/factores/ordenes-disponibles?idCompetencia=${idCompetencia}`),
      ]);
      setFactoresActuales(factores);
      setOrdenesLibres(libres);
      return libres.length > 0 ? String(libres[libres.length - 1]) : "";
    } catch (error) {
      mostrarErrores([error.message], ["idCompetencia"]);
      return "";
    }
  }

  async function cambiarCompetencia(e) {
    const idCompetencia = e.target.value;
    setDatos((d) => ({ ...d, idCompetencia, nroOrden: "" }));
    const propuesto = await cargarOrden(idCompetencia);
    setDatos((d) => (d.idCompetencia === idCompetencia ? { ...d, nroOrden: propuesto } : d));
  }

  /** Requerimiento especial: el texto queda SIEMPRE en mayúsculas, sin mover el cursor. */
  function cambiar(e) {
    const elemento = e.target;
    const campo = elemento.name;
    const valor = CAMPOS_TEXTO.includes(campo) ? elemento.value.toUpperCase() : elemento.value;
    if (elemento.selectionStart != null) {
      const { selectionStart, selectionEnd } = elemento;
      requestAnimationFrame(() => elemento.setSelectionRange(selectionStart, selectionEnd));
    }
    setDatos((d) => ({ ...d, [campo]: valor }));
  }

  function mostrarErrores(mensajes, campos) {
    setErrores(mensajes);
    setInvalidos(campos);
    emitirAlertaSonora();
    const primero = campos[0] ?? "codigo";
    document.getElementById(primero)?.focus();
  }

  async function aceptar(e) {
    e.preventDefault();

    const omisiones = buscarOmisiones(datos);
    if (omisiones.length > 0) {
      mostrarErrores(
        omisiones.map((c) => `Falta completar el campo ${ETIQUETAS[c]}`),
        omisiones,
      );
      return;
    }

    setEnviando(true);
    try {
      const resultado = await apiPost("/api/factores", {
        codigo: datos.codigo.trim(),
        nombre: datos.nombre.trim(),
        descripcion: datos.descripcion.trim(),
        idCompetencia: Number(datos.idCompetencia),
        nroOrden: Number(datos.nroOrden),
      });
      setErrores([]);
      setInvalidos([]);
      setCreado(resultado);
    } catch (error) {
      if (error instanceof ApiError && error.codigo === "DATOS_INVALIDOS") {
        const campos = error.detalles.map((d) => d.split(":")[0]);
        mostrarErrores(error.detalles.map((d) => d.substring(d.indexOf(":") + 1).trim()), campos);
      } else if (error instanceof ApiError && error.codigo === "FACTOR_DUPLICADO") {
        // Flujos 2.B (código y/o nombre) y 2.C (nro de orden): pueden venir juntos, separados por ". ".
        const mensajes = error.message.split(". ");
        const campos = [];
        if (error.message.includes("código")) campos.push("codigo");
        if (error.message.includes("nombre")) campos.push("nombre");
        if (error.message.includes("orden")) campos.push("nroOrden");
        mostrarErrores(mensajes, campos);
        if (campos.includes("nroOrden")) cargarOrden(datos.idCompetencia); // otro lo pudo haber ocupado
      } else {
        mostrarErrores([error.message ?? "Error inesperado"], []);
      }
    } finally {
      setEnviando(false);
    }
  }

  /** Flujo 5.A: el actor elige "SI" y vuelve al paso 1 con la pantalla en blanco. */
  function cargarOtro() {
    setCreado(null);
    setDatos(VACIO);
    setFactoresActuales([]);
    setOrdenesLibres([]);
    requestAnimationFrame(() => codigoRef.current?.focus());
  }

  function salir() {
    router.push("/");
  }

  if (creado) {
    return (
      <MarcoAplicacion>
        <section className={estilos.contenedor}>
        <h1>Alta de Factor</h1>
        <div className={estilos.exito} role="status">
          <p>El factor {creado.nombre} se ha creado correctamente ¿Desea cargar otro?</p>
          <div className={estilos.botones}>
            <button type="button" className={estilos.principal} onClick={cargarOtro} autoFocus>
              SI
            </button>
            <button type="button" onClick={salir}>
              NO
            </button>
          </div>
        </div>
        </section>
      </MarcoAplicacion>
    );
  }

  if (competencias === null) {
    return (
      <MarcoAplicacion>
        <section className={estilos.contenedor}>
        <h1>Alta de Factor</h1>
        <p>Cargando competencias...</p>
        </section>
      </MarcoAplicacion>
    );
  }

  // Precondición del CU: al menos una competencia creada.
  if (competencias.length === 0) {
    return (
      <MarcoAplicacion>
        <section className={estilos.contenedor}>
        <h1>Alta de Factor</h1>
        <div className={estilos.errores} role="alert">
          {errores.length > 0
            ? errores[0]
            : "No hay competencias cargadas. Primero dé de alta una competencia."}
        </div>
        <div className={estilos.botones}>
          <button type="button" onClick={salir}>
            Salir
          </button>
        </div>
        </section>
      </MarcoAplicacion>
    );
  }

  const esInvalido = (campo) => invalidos.includes(campo);
  const competenciaElegida = competencias.find((c) => String(c.id) === datos.idCompetencia);

  return (
    <MarcoAplicacion>
      <section className={estilos.contenedor}>
      <h1>Alta de Factor</h1>
      <form className={estilos.formulario} onSubmit={aceptar} noValidate>
        <div className={estilos.campo}>
          <label htmlFor="codigo">Código</label>
          <input
            id="codigo"
            name="codigo"
            ref={codigoRef}
            value={datos.codigo}
            onChange={cambiar}
            maxLength={20}
            autoFocus
            aria-invalid={esInvalido("codigo")}
          />
        </div>

        <div className={estilos.campo}>
          <label htmlFor="nombre">Nombre</label>
          <input
            id="nombre"
            name="nombre"
            value={datos.nombre}
            onChange={cambiar}
            maxLength={100}
            aria-invalid={esInvalido("nombre")}
          />
        </div>

        <div className={estilos.campo}>
          <label htmlFor="descripcion">Descripción</label>
          <textarea
            id="descripcion"
            name="descripcion"
            value={datos.descripcion}
            onChange={cambiar}
            maxLength={500}
            aria-invalid={esInvalido("descripcion")}
          />
        </div>

        <div className={estilos.campo}>
          <label htmlFor="idCompetencia">Competencia</label>
          <select
            id="idCompetencia"
            name="idCompetencia"
            value={datos.idCompetencia}
            onChange={cambiarCompetencia}
            aria-invalid={esInvalido("idCompetencia")}
          >
            <option value="">— Seleccionar —</option>
            {competencias.map((c) => (
              <option key={c.id} value={c.id}>
                {c.codigo} - {c.nombre}
              </option>
            ))}
          </select>
        </div>

        <div className={estilos.campo}>
          <label htmlFor="nroOrden">Nro de orden</label>
          <select
            id="nroOrden"
            name="nroOrden"
            value={datos.nroOrden}
            onChange={cambiar}
            disabled={datos.idCompetencia === ""}
            aria-invalid={esInvalido("nroOrden")}
          >
            <option value="">
              {datos.idCompetencia === "" ? "— Elija primero la competencia —" : "— Seleccionar —"}
            </option>
            {ordenesLibres.map((n) => (
              <option key={n} value={n}>
                {n}
              </option>
            ))}
          </select>
        </div>

        {competenciaElegida && (
          <div className={estilos.ayuda}>
            <strong>Factores actuales de {competenciaElegida.nombre}:</strong>
            {factoresActuales.length === 0 ? (
              <p>Todavía no tiene factores.</p>
            ) : (
              <ol>
                {factoresActuales.map((f) => (
                  <li key={f.id} value={f.nroOrden}>
                    {f.nombre}
                  </li>
                ))}
              </ol>
            )}
          </div>
        )}

        {errores.length > 0 && (
          <div className={estilos.errores} role="alert">
            <strong>No se pudo crear el factor:</strong>
            <ul>
              {errores.map((m) => (
                <li key={m}>{m}</li>
              ))}
            </ul>
          </div>
        )}

        <div className={estilos.botones}>
          <button type="button" onClick={salir}>
            Cancelar
          </button>
          <button type="submit" disabled={enviando}>
            Aceptar
          </button>
        </div>
      </form>
      </section>
    </MarcoAplicacion>
  );
}
