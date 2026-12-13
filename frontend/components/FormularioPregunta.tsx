"use client";

// Formulario compartido por el CU 21 (Dar de alta pregunta) y el CU 22 (Modificar pregunta).
// En la modificación, Competencia y Factor son de sólo lectura (CU 22, paso 1).

import { useEffect, useState, type ChangeEvent, type FormEvent } from "react";
import estilos from "@/components/formularioAlta.module.css";
import propios from "@/components/preguntas.module.css";
import { emitirAlertaSonora } from "@/lib/alertaSonora";
import { ApiError, apiGet, mensajeDeError } from "@/lib/http";
import {
  MINIMO_OPCIONES,
  SUMA_PONDERACIONES,
  type CompetenciaItem,
  type FactorItem,
  type OpcionPregunta,
  type PreguntaDetalle,
} from "@/lib/preguntas";

type Campo = "idCompetencia" | "idFactor" | "nombre" | "texto" | "descripcion";
type Datos = Record<Campo, string>;
/** Una fila de la grilla de opciones. El orden es la posición en la grilla (sólo lectura). */
type Fila = { texto: string; ponderacion: string };

/** Lo que el formulario entrega al presionar Aceptar, ya validado. */
export type DatosPregunta = {
  idFactor: number;
  nombre: string;
  texto: string;
  descripcion: string;
  opciones: OpcionPregunta[];
};

type Props = {
  modo: "alta" | "modificacion";
  inicial?: PreguntaDetalle;
  /** Llama a la API. Si falla, el formulario muestra los errores sin perder lo cargado. */
  onAceptar: (datos: DatosPregunta) => Promise<void>;
  onCancelar: () => void;
};

const ETIQUETAS: Record<Campo, string> = {
  idCompetencia: "Competencia",
  idFactor: "Factor",
  nombre: "Nombre de pregunta",
  texto: "Pregunta",
  descripcion: "Descripción",
};

const OBLIGATORIOS: Campo[] = ["idCompetencia", "idFactor", "nombre", "texto"];
const FILAS_INICIALES: Fila[] = [
  { texto: "", ponderacion: "" },
  { texto: "", ponderacion: "" },
];

function datosIniciales(inicial?: PreguntaDetalle): Datos {
  if (!inicial) return { idCompetencia: "", idFactor: "", nombre: "", texto: "", descripcion: "" };
  return {
    idCompetencia: String(inicial.idCompetencia),
    idFactor: String(inicial.idFactor),
    nombre: inicial.nombre,
    texto: inicial.texto,
    descripcion: inicial.descripcion ?? "",
  };
}

function filasIniciales(inicial?: PreguntaDetalle): Fila[] {
  if (!inicial) return FILAS_INICIALES;
  return [...inicial.opciones]
    .sort((a, b) => a.ordenVisualizacion - b.ordenVisualizacion)
    .map((o) => ({ texto: o.texto, ponderacion: String(o.ponderacion) }));
}

/** Suma de las ponderaciones cargadas (las vacías o no numéricas no suman). */
function sumar(filas: Fila[]) {
  return filas.reduce((total, f) => total + (/^-?\d+$/.test(f.ponderacion.trim()) ? Number(f.ponderacion) : 0), 0);
}

/**
 * Flujos 2.A y 2.B y observaciones de los CU 21/22: arma la lista con TODOS los problemas
 * (no sólo el primero) y los campos a marcar.
 */
function validar(datos: Datos, filas: Fila[]) {
  const mensajes: string[] = [];
  const campos: string[] = [];
  const agregar = (mensaje: string, campo?: string) => {
    mensajes.push(mensaje);
    if (campo) campos.push(campo);
  };

  OBLIGATORIOS.filter((c) => datos[c].trim() === "").forEach((c) => agregar(`Falta completar el campo ${ETIQUETAS[c]}`, c));

  if (filas.length < MINIMO_OPCIONES) {
    agregar(`La pregunta debe tener al menos ${MINIMO_OPCIONES} opciones de respuesta`);
  }
  filas.forEach((f, i) => {
    const orden = i + 1;
    if (f.texto.trim() === "") agregar(`Falta completar el texto de la opción ${orden}`, `texto-${i}`);
    const ponderacion = f.ponderacion.trim();
    if (ponderacion === "") agregar(`Falta completar la ponderación de la opción ${orden}`, `ponderacion-${i}`);
    else if (!/^-?\d+$/.test(ponderacion)) agregar(`La ponderación de la opción ${orden} debe ser un número entero`, `ponderacion-${i}`);
    else if (Number(ponderacion) < 0) agregar(`La ponderación de la opción ${orden} no puede ser negativa`, `ponderacion-${i}`);
  });

  const textos = filas.map((f) => f.texto.trim()).filter((t) => t !== "");
  [...new Set(textos.filter((t, i) => textos.indexOf(t) !== i))].forEach((t) => agregar(`La opción ${t} está repetida`));

  const todasCargadas = filas.every((f) => /^\d+$/.test(f.ponderacion.trim()));
  const suma = sumar(filas);
  if (todasCargadas && filas.length >= MINIMO_OPCIONES && suma !== SUMA_PONDERACIONES) {
    agregar(`Las ponderaciones de las opciones deben sumar ${SUMA_PONDERACIONES} y suman ${suma}`);
    filas.forEach((_, i) => campos.push(`ponderacion-${i}`));
  }
  return { mensajes, campos };
}

/** El backend devuelve cada error de validación como "campo: mensaje" (opciones[0].texto → texto-0). */
function campoDeDetalle(detalle: string) {
  const campo = detalle.split(":")[0].trim();
  const opcion = /^opciones\[(\d+)]\.(texto|ponderacion|ordenVisualizacion)$/.exec(campo);
  if (opcion) return `${opcion[2] === "ponderacion" ? "ponderacion" : "texto"}-${opcion[1]}`;
  if (campo === "idFactor") return "idFactor";
  return campo === "opciones" ? "texto-0" : campo;
}

export default function FormularioPregunta({ modo, inicial, onAceptar, onCancelar }: Props) {
  const esAlta = modo === "alta";
  const [datos, setDatos] = useState<Datos>(() => datosIniciales(inicial));
  const [filas, setFilas] = useState<Fila[]>(() => filasIniciales(inicial));
  const [competencias, setCompetencias] = useState<CompetenciaItem[]>([]);
  const [factores, setFactores] = useState<FactorItem[]>([]);
  const [errores, setErrores] = useState<string[]>([]);
  const [invalidos, setInvalidos] = useState<string[]>([]);
  const [enviando, setEnviando] = useState(false);

  // En el alta se eligen competencia y factor; en la modificación sólo se muestran.
  useEffect(() => {
    if (!esAlta) return;
    apiGet<CompetenciaItem[]>("/api/competencias")
      .then(setCompetencias)
      .catch((error) => mostrarErrores([mensajeDeError(error, "No se pudieron cargar las competencias")], []));
  }, [esAlta]);

  /** Observación del CU: al seleccionar una competencia, el sistema carga todos sus factores. */
  async function cambiarCompetencia(e: ChangeEvent<HTMLSelectElement>) {
    const idCompetencia = e.target.value;
    setDatos((d) => ({ ...d, idCompetencia, idFactor: "" }));
    setFactores([]);
    if (idCompetencia === "") return;
    try {
      setFactores(await apiGet<FactorItem[]>(`/api/factores?idCompetencia=${idCompetencia}`));
    } catch (error) {
      mostrarErrores([mensajeDeError(error, "No se pudieron cargar los factores")], ["idCompetencia"]);
    }
  }

  /** Requerimiento especial: el texto queda SIEMPRE en mayúsculas, sin mover el cursor. */
  function enMayusculas(elemento: HTMLInputElement | HTMLTextAreaElement) {
    if (elemento.selectionStart != null && elemento.selectionEnd != null) {
      const { selectionStart, selectionEnd } = elemento;
      requestAnimationFrame(() => elemento.setSelectionRange(selectionStart, selectionEnd));
    }
    return elemento.value.toUpperCase();
  }

  function cambiar(e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) {
    const elemento = e.target;
    const campo = elemento.name as Campo;
    const valor = elemento instanceof HTMLSelectElement ? elemento.value : enMayusculas(elemento);
    setDatos((d) => ({ ...d, [campo]: valor }));
  }

  function cambiarFila(indice: number, campo: keyof Fila, e: ChangeEvent<HTMLInputElement>) {
    const valor = campo === "texto" ? enMayusculas(e.target) : e.target.value;
    setFilas((actuales) => actuales.map((f, i) => (i === indice ? { ...f, [campo]: valor } : f)));
  }

  function agregarFila() {
    setFilas((actuales) => [...actuales, { texto: "", ponderacion: "" }]);
    requestAnimationFrame(() => document.getElementById(`texto-${filas.length}`)?.focus());
  }

  /** Sólo se quita la última fila: así el orden de las demás no cambia (CU 22 empareja por orden). */
  function quitarUltimaFila() {
    setFilas((actuales) => actuales.slice(0, -1));
  }

  function mostrarErrores(mensajes: string[], campos: string[]) {
    setErrores(mensajes);
    setInvalidos(campos);
    emitirAlertaSonora();
    const primero = campos[0];
    if (primero) document.getElementById(primero)?.focus();
  }

  async function aceptar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();

    const { mensajes, campos } = validar(datos, filas);
    if (mensajes.length > 0) {
      mostrarErrores(mensajes, campos);
      return;
    }

    setEnviando(true);
    try {
      await onAceptar({
        idFactor: Number(datos.idFactor),
        nombre: datos.nombre.trim(),
        texto: datos.texto.trim(),
        descripcion: datos.descripcion.trim(),
        opciones: filas.map((f, i) => ({ ordenVisualizacion: i + 1, texto: f.texto.trim(), ponderacion: Number(f.ponderacion) })),
      });
    } catch (error) {
      if (error instanceof ApiError && (error.codigo === "DATOS_INVALIDOS" || error.codigo === "VALIDACION")) {
        mostrarErrores(
          error.detalles.map((d) => d.substring(d.indexOf(":") + 1).trim()),
          error.detalles.map(campoDeDetalle),
        );
      } else if (error instanceof ApiError && error.codigo === "PREGUNTA_DUPLICADA") {
        // Flujo 2.C: la pregunta ya existe para esa competencia y factor (por nombre y/o por texto).
        const campos: string[] = [];
        if (error.message.includes("con el nombre")) campos.push("nombre");
        if (error.message.includes("mismo texto")) campos.push("texto");
        mostrarErrores(error.message.split(". "), campos);
      } else if (error instanceof ApiError && (error.codigo === "OPCIONES_INVALIDAS" || error.codigo === "OPCION_EN_USO")) {
        mostrarErrores(error.message.split(". "), []);
      } else {
        mostrarErrores([mensajeDeError(error, "Error inesperado")], []);
      }
    } finally {
      setEnviando(false);
    }
  }

  const esInvalido = (campo: string) => invalidos.includes(campo);
  const suma = sumar(filas);

  return (
    <form className={estilos.formulario} onSubmit={aceptar} noValidate>
      {esAlta ? (
        <>
          <div className={estilos.campo}>
            <label htmlFor="idCompetencia">Competencia</label>
            <select
              id="idCompetencia"
              name="idCompetencia"
              value={datos.idCompetencia}
              onChange={cambiarCompetencia}
              autoFocus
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
            <label htmlFor="idFactor">Factor</label>
            <select
              id="idFactor"
              name="idFactor"
              value={datos.idFactor}
              onChange={cambiar}
              disabled={datos.idCompetencia === ""}
              aria-invalid={esInvalido("idFactor")}
            >
              <option value="">{datos.idCompetencia === "" ? "— Elija primero la competencia —" : "— Seleccionar —"}</option>
              {factores.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.nombre}
                </option>
              ))}
            </select>
          </div>
        </>
      ) : (
        <>
          <div className={estilos.campo}>
            <label htmlFor="competencia">Competencia</label>
            <input id="competencia" className={propios.soloLectura} value={inicial?.nombreCompetencia ?? ""} readOnly tabIndex={-1} />
          </div>
          <div className={estilos.campo}>
            <label htmlFor="factor">Factor</label>
            <input id="factor" className={propios.soloLectura} value={inicial?.nombreFactor ?? ""} readOnly tabIndex={-1} />
          </div>
        </>
      )}

      <div className={estilos.campo}>
        <label htmlFor="nombre">Nombre de pregunta</label>
        <input
          id="nombre"
          name="nombre"
          value={datos.nombre}
          onChange={cambiar}
          maxLength={100}
          autoFocus={!esAlta}
          aria-invalid={esInvalido("nombre")}
        />
      </div>

      <div className={estilos.campo}>
        <label htmlFor="texto">Pregunta</label>
        <textarea id="texto" name="texto" value={datos.texto} onChange={cambiar} maxLength={1000} aria-invalid={esInvalido("texto")} />
      </div>

      <div className={estilos.campo}>
        <label htmlFor="descripcion">Descripción (opcional)</label>
        <textarea
          id="descripcion"
          name="descripcion"
          value={datos.descripcion}
          onChange={cambiar}
          maxLength={500}
          aria-invalid={esInvalido("descripcion")}
        />
      </div>

      <fieldset className={estilos.campo}>
        <legend>
          <strong>Opciones de respuesta</strong>
        </legend>
        <table className={`${estilos.tabla} ${propios.opciones}`}>
          <thead>
            <tr>
              <th>Orden</th>
              <th>Opción</th>
              <th>Ponderación</th>
            </tr>
          </thead>
          <tbody>
            {filas.map((f, i) => (
              <tr key={i}>
                <td className={propios.orden}>{i + 1}</td>
                <td>
                  <input
                    id={`texto-${i}`}
                    name={`texto-${i}`}
                    value={f.texto}
                    onChange={(e) => cambiarFila(i, "texto", e)}
                    maxLength={500}
                    aria-label={`Texto de la opción ${i + 1}`}
                    aria-invalid={esInvalido(`texto-${i}`)}
                  />
                </td>
                <td>
                  <input
                    id={`ponderacion-${i}`}
                    name={`ponderacion-${i}`}
                    type="number"
                    min={0}
                    max={SUMA_PONDERACIONES}
                    step={1}
                    value={f.ponderacion}
                    onChange={(e) => cambiarFila(i, "ponderacion", e)}
                    aria-label={`Ponderación de la opción ${i + 1}`}
                    aria-invalid={esInvalido(`ponderacion-${i}`)}
                  />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <div className={propios.pieOpciones}>
          <span className={`${propios.suma} ${suma === SUMA_PONDERACIONES ? propios.sumaCorrecta : propios.sumaIncorrecta}`} aria-live="polite">
            Suma de ponderaciones: {suma} / {SUMA_PONDERACIONES}
          </span>
          <span>
            <button type="button" onClick={quitarUltimaFila} disabled={filas.length <= MINIMO_OPCIONES}>
              Quitar última opción
            </button>{" "}
            <button type="button" onClick={agregarFila}>
              Agregar opción
            </button>
          </span>
        </div>
      </fieldset>

      {errores.length > 0 && (
        <div className={estilos.errores} role="alert">
          <strong>{esAlta ? "No se pudo crear la pregunta:" : "No se pudo modificar la pregunta:"}</strong>
          <ul>
            {errores.map((m) => (
              <li key={m}>{m}</li>
            ))}
          </ul>
        </div>
      )}

      <div className={estilos.botones}>
        <button type="button" onClick={onCancelar}>
          Cancelar
        </button>
        <button type="submit" disabled={enviando}>
          Aceptar
        </button>
      </div>
    </form>
  );
}
