"use client";

// CU 09 — Dar de alta Puesto o función. Sigue el wireframe CU09 de la etapa de diseño.

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { ApiError, apiGet, apiPost } from "@/lib/http";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";

const VACIO = { codigo: "", nombre: "", descripcion: "", idEmpresa: "" };

/** Menú lateral y barra superior comunes a todas las pantallas (igual que en el CU 13). */
function MarcoAplicacion({ children }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/puestos/nuevo" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Dar de alta puesto" />
        {children}
      </main>
    </div>
  );
}
const CAMPOS_TEXTO = ["codigo", "nombre", "descripcion"];

const MSJ_SIN_COMPETENCIAS = "El puesto debe tener al menos una competencia";
const MSJ_PONDERACION = "Todas las competencias deben estar ponderadas con un valor entre 0 y 10";

/** Ponderación válida: número entero entre 0 y 10 (el campo de texto llega como string). */
function ponderacionValida(valor) {
  return /^\d+$/.test(valor) && Number(valor) >= 0 && Number(valor) <= 10;
}

export default function AltaPuestoPage() {
  const router = useRouter();
  const [datos, setDatos] = useState(VACIO);
  // Características del puesto: [{ id, codigo, nombre, ponderacion }] (ponderacion como texto)
  const [seleccionadas, setSeleccionadas] = useState([]);
  const [empresas, setEmpresas] = useState([]);
  const [busqueda, setBusqueda] = useState("");
  const [resultados, setResultados] = useState([]);
  const [omisiones, setOmisiones] = useState([]); // campos vacíos (2.A)
  const [errorCaracteristicas, setErrorCaracteristicas] = useState(null);
  const [erroresServidor, setErroresServidor] = useState([]); // 2.B y otros
  const [enviando, setEnviando] = useState(false);
  const [creado, setCreado] = useState(null);
  const codigoRef = useRef(null);

  // Al entrar: empresas para el combo y todas las competencias para el buscador.
  useEffect(() => {
    apiGet("/api/empresas")
      .then(setEmpresas)
      .catch((e) => setErroresServidor([e.message]));
    buscarCompetencias("");
  }, []);

  /** Búsqueda "contiene" por nombre (reutiliza GET /api/competencias del CU 13). */
  async function buscarCompetencias(texto) {
    try {
      setResultados(await apiGet(`/api/competencias?nombre=${encodeURIComponent(texto.trim())}`));
    } catch (e) {
      setErroresServidor([e.message]);
    }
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

  /** "Cada competencia puede existir una sola vez para cada puesto": no se agrega dos veces. */
  function agregar(competencia) {
    if (seleccionadas.some((s) => s.id === competencia.id)) return;
    setSeleccionadas((s) => [
      ...s,
      { id: competencia.id, codigo: competencia.codigo, nombre: competencia.nombre, ponderacion: "" },
    ]);
  }

  function quitar(id) {
    setSeleccionadas((s) => s.filter((c) => c.id !== id));
  }

  function cambiarPonderacion(id, valor) {
    // Solo dígitos, como máximo 2 (el 10 es el valor más alto).
    const limpio = valor.replace(/\D/g, "").slice(0, 2);
    setSeleccionadas((s) => s.map((c) => (c.id === id ? { ...c, ponderacion: limpio } : c)));
  }

  /** Flujo 2.A: junta TODAS las omisiones y problemas de las características. */
  function validar() {
    const vacios = Object.keys(VACIO).filter((campo) => datos[campo].trim() === "");
    let problema = null;
    if (seleccionadas.length === 0) problema = MSJ_SIN_COMPETENCIAS;
    else if (seleccionadas.some((c) => !ponderacionValida(c.ponderacion))) problema = MSJ_PONDERACION;
    return { vacios, problema };
  }

  async function aceptar(e) {
    e.preventDefault();
    setErroresServidor([]);

    const { vacios, problema } = validar();
    setOmisiones(vacios);
    setErrorCaracteristicas(problema);
    if (vacios.length > 0 || problema) {
      emitirAlertaSonora();
      if (vacios.length > 0) document.getElementById(vacios[0])?.focus();
      return;
    }

    setEnviando(true);
    try {
      const resultado = await apiPost("/api/puestos", {
        codigo: datos.codigo.trim(),
        nombre: datos.nombre.trim(),
        descripcion: datos.descripcion.trim(),
        idEmpresa: Number(datos.idEmpresa),
        caracteristicas: seleccionadas.map((c) => ({
          idCompetencia: c.id,
          ponderacionRequerida: Number(c.ponderacion),
        })),
      });
      setCreado(resultado);
    } catch (error) {
      if (error instanceof ApiError && error.codigo === "DATOS_INVALIDOS") {
        // new Set(...) quita mensajes repetidos (ej. dos ponderaciones inválidas dan el mismo texto).
        const mensajes = error.detalles.map((d) => d.substring(d.indexOf(":") + 1).trim());
        setErroresServidor([...new Set(mensajes)]);
      } else {
        // 2.B: PUESTO_DUPLICADO; también empresa o competencia dada de baja mientras tanto.
        setErroresServidor([error.message ?? "Error inesperado"]);
      }
      emitirAlertaSonora();
      if (error instanceof ApiError && error.codigo === "PUESTO_DUPLICADO") {
        document.getElementById(error.message.includes("código") ? "codigo" : "nombre")?.focus();
      }
    } finally {
      setEnviando(false);
    }
  }

  /** Flujo 5.A: el actor elige "SI" y vuelve al paso 1 con la pantalla en blanco. */
  function cargarOtro() {
    setCreado(null);
    setDatos(VACIO);
    setSeleccionadas([]);
    setBusqueda("");
    buscarCompetencias("");
    setOmisiones([]);
    setErrorCaracteristicas(null);
    requestAnimationFrame(() => codigoRef.current?.focus());
  }

  function salir() {
    router.push("/");
  }

  if (creado) {
    return (
      <MarcoAplicacion>
        <section className={estilos.contenedor}>
        <h1>Puestos / Funciones</h1>
        <div className={estilos.exito} role="status">
          <p>El puesto {creado.nombre} se ha creado correctamente ¿Desea cargar otro?</p>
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

  const falta = (campo) => omisiones.includes(campo);
  /** Wireframe: "* Campo obligatorio" debajo de cada campo vacío. */
  const mensajeObligatorio = (campo) =>
    falta(campo) ? <span className={estilos.mensajeCampo}>* Campo obligatorio</span> : null;

  return (
    <MarcoAplicacion>
      <section className={estilos.contenedor}>
      <h1>Puestos / Funciones</h1>
      <form className={estilos.formulario} onSubmit={aceptar} noValidate>
        <div className={estilos.campo}>
          <label htmlFor="codigo">Código</label>
          <input
            id="codigo"
            name="codigo"
            ref={codigoRef}
            value={datos.codigo}
            onChange={cambiar}
            placeholder="INGRESE UN CÓDIGO"
            maxLength={20}
            autoFocus
            aria-invalid={falta("codigo")}
          />
          {mensajeObligatorio("codigo")}
        </div>

        <div className={estilos.campo}>
          <label htmlFor="nombre">Nombre del Puesto</label>
          <input
            id="nombre"
            name="nombre"
            value={datos.nombre}
            onChange={cambiar}
            placeholder="INGRESE EL NOMBRE DEL PUESTO/FUNCIÓN"
            maxLength={100}
            aria-invalid={falta("nombre")}
          />
          {mensajeObligatorio("nombre")}
        </div>

        <div className={estilos.campo}>
          <label htmlFor="descripcion">Descripción</label>
          <textarea
            id="descripcion"
            name="descripcion"
            value={datos.descripcion}
            onChange={cambiar}
            placeholder="DESCRIBA EL PUESTO/FUNCIÓN..."
            maxLength={500}
            aria-invalid={falta("descripcion")}
          />
          {mensajeObligatorio("descripcion")}
        </div>

        <div className={estilos.campo}>
          <label htmlFor="idEmpresa">Empresa</label>
          <select
            id="idEmpresa"
            name="idEmpresa"
            value={datos.idEmpresa}
            onChange={cambiar}
            aria-invalid={falta("idEmpresa")}
          >
            <option value="">Seleccione una empresa</option>
            {empresas.map((e) => (
              <option key={e.id} value={e.id}>
                {e.nombre}
              </option>
            ))}
          </select>
          {mensajeObligatorio("idEmpresa")}
        </div>

        <h2>Características del puesto:</h2>

        {errorCaracteristicas && (
          <div className={estilos.errores} role="alert">
            {errorCaracteristicas}
          </div>
        )}

        <div className={estilos.campo}>
          <label htmlFor="busqueda">Agregar competencias</label>
          <div className={estilos.buscador}>
            <input
              id="busqueda"
              value={busqueda}
              onChange={(e) => setBusqueda(e.target.value.toUpperCase())}
              onKeyDown={(e) => {
                // Enter en el buscador busca; no envía el formulario.
                if (e.key === "Enter") {
                  e.preventDefault();
                  buscarCompetencias(busqueda);
                }
              }}
              placeholder="INGRESE PALABRA CLAVE"
            />
            <button type="button" onClick={() => buscarCompetencias(busqueda)}>
              Buscar
            </button>
          </div>
          <ul className={estilos.listaResultados}>
            {resultados.length === 0 && <li>No hay competencias que coincidan.</li>}
            {resultados.map((c) => {
              const yaAgregada = seleccionadas.some((s) => s.id === c.id);
              return (
                <li key={c.id}>
                  <span>
                    {c.codigo} - {c.nombre}
                  </span>
                  <button type="button" onClick={() => agregar(c)} disabled={yaAgregada}>
                    {yaAgregada ? "Agregada" : "Agregar"}
                  </button>
                </li>
              );
            })}
          </ul>
        </div>

        {seleccionadas.length > 0 && (
          <table className={estilos.tabla}>
            <thead>
              <tr>
                <th>Competencias seleccionadas</th>
                <th>Ponderación (0 - 10)</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {seleccionadas.map((c) => (
                <tr key={c.id}>
                  <td>{c.nombre}</td>
                  <td>
                    <input
                      aria-label={`Ponderación de ${c.nombre}`}
                      inputMode="numeric"
                      value={c.ponderacion}
                      onChange={(e) => cambiarPonderacion(c.id, e.target.value)}
                      placeholder="Valor"
                      aria-invalid={
                        errorCaracteristicas === MSJ_PONDERACION && !ponderacionValida(c.ponderacion)
                      }
                    />
                  </td>
                  <td>
                    <button type="button" onClick={() => quitar(c.id)}>
                      Quitar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {erroresServidor.length > 0 && (
          <div className={estilos.errores} role="alert">
            <strong>No se pudo crear el puesto:</strong>
            <ul>
              {erroresServidor.map((m) => (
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
