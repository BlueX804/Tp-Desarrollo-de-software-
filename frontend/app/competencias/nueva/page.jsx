"use client";

// CU 13 — Dar de alta Competencia.

import { useRef, useState } from "react";
import { useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { ApiError, apiPost } from "@/lib/http";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";

const VACIO = { codigo: "", nombre: "", descripcion: "", tipo: "" };

const ETIQUETAS = {
  codigo: "Código",
  nombre: "Nombre",
  descripcion: "Descripción",
  tipo: "Tipo",
};

function MarcoAplicacion({ children }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/competencias/nueva" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Dar de alta competencia" />
        {children}
      </main>
    </div>
  );
}

/** Flujo 2.A: arma la lista con TODAS las omisiones, no sólo la primera. */
function buscarOmisiones(datos) {
  return Object.keys(ETIQUETAS).filter((campo) => datos[campo].trim() === "");
}

export default function AltaCompetenciaPage() {
  const router = useRouter();
  const [datos, setDatos] = useState(VACIO);
  const [errores, setErrores] = useState([]); // mensajes a mostrar
  const [invalidos, setInvalidos] = useState([]); // nombres de los campos con error
  const [enviando, setEnviando] = useState(false);
  const [creada, setCreada] = useState(null); // competencia recién creada
  const codigoRef = useRef(null);

  /** Requerimiento especial: lo que se escribe queda SIEMPRE en mayúsculas, sin mover el cursor. */
  function cambiar(e) {
    const elemento = e.target;
    const campo = elemento.name;
    const valor = campo === "tipo" ? elemento.value : elemento.value.toUpperCase();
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
      const resultado = await apiPost("/api/competencias", {
        codigo: datos.codigo.trim(),
        nombre: datos.nombre.trim(),
        descripcion: datos.descripcion.trim(),
        tipo: datos.tipo,
      });
      setErrores([]);
      setInvalidos([]);
      setCreada(resultado);
    } catch (error) {
      if (error instanceof ApiError && error.codigo === "VALIDACION") {
        // El backend devuelve cada error como "campo: mensaje".
        const campos = error.detalles.map((d) => d.split(":")[0]);
        mostrarErrores(error.detalles.map((d) => d.substring(d.indexOf(":") + 1).trim()), campos);
      } else if (error instanceof ApiError && error.codigo === "COMPETENCIA_DUPLICADA") {
        // Flujo 2.B: código y/o nombre ya existen.
        const campos = [];
        if (error.message.includes("código")) campos.push("codigo");
        if (error.message.includes("nombre")) campos.push("nombre");
        mostrarErrores([error.message], campos);
      } else {
        mostrarErrores([error.message ?? "Error inesperado"], []);
      }
    } finally {
      setEnviando(false);
    }
  }

  /** Flujo 5.A: el actor elige "SI" y vuelve al paso 1 con la pantalla en blanco. */
  function cargarOtra() {
    setCreada(null);
    setDatos(VACIO);
    requestAnimationFrame(() => codigoRef.current?.focus());
  }

  function salir() {
    router.push("/");
  }

  if (creada) {
    return (
      <MarcoAplicacion>
        <section className={estilos.contenedor}>
          <h1>Alta de Competencia</h1>
          <div className={estilos.exito} role="status">
            <p>
              La competencia {creada.nombre} se ha creado correctamente ¿Desea cargar otra?
            </p>
            <div className={estilos.botones}>
              <button type="button" className={estilos.principal} onClick={cargarOtra} autoFocus>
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

  const esInvalido = (campo) => invalidos.includes(campo);

  return (
    <MarcoAplicacion>
      <section className={estilos.contenedor}>
        <h1>Alta de Competencia</h1>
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
            <label htmlFor="tipo">Tipo</label>
            <select
              id="tipo"
              name="tipo"
              value={datos.tipo}
              onChange={cambiar}
              aria-invalid={esInvalido("tipo")}
            >
              <option value="">— Seleccionar —</option>
              <option value="TECNICA">TÉCNICA</option>
              <option value="ACTITUDINAL">ACTITUDINAL</option>
            </select>
          </div>

          {errores.length > 0 && (
            <div className={estilos.errores} role="alert">
              <strong>No se pudo crear la competencia:</strong>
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
