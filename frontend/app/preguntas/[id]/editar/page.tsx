"use client";

// CU 22 — Modificar Pregunta. Se invoca desde el CU 20 con el botón Modificar.

import { useEffect, useState, type ReactNode } from "react";
import { useParams, useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import propios from "@/components/preguntas.module.css";
import { apiGet, apiPut, mensajeDeError } from "@/lib/http";
import type { PreguntaDetalle } from "@/lib/preguntas";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import FormularioPregunta, { type DatosPregunta } from "@/components/FormularioPregunta";

function MarcoAplicacion({ children }: { children: ReactNode }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/preguntas" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Modificar pregunta" />
        <section className={`${estilos.contenedor} ${propios.contenedorAncho}`}>
          <header className={estilos.encabezado}>
            <p className={estilos.eyebrow}>PREGUNTAS</p>
            <h1>Modificar una pregunta</h1>
          </header>
          {children}
        </section>
      </main>
    </div>
  );
}

export default function ModificarPreguntaPage() {
  const router = useRouter();
  const { id } = useParams<{ id: string }>();
  const [pregunta, setPregunta] = useState<PreguntaDetalle | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [modificada, setModificada] = useState(false);

  // Paso 1: el sistema presenta la pantalla con los datos de la pregunta.
  useEffect(() => {
    apiGet<PreguntaDetalle>(`/api/preguntas/${id}`)
      .then(setPregunta)
      .catch((e) => setError(mensajeDeError(e, "No se pudo cargar la pregunta")));
  }, [id]);

  /** Paso 3: el sistema actualiza la pregunta. */
  async function actualizar(datos: DatosPregunta) {
    await apiPut<PreguntaDetalle>(`/api/preguntas/${id}`, {
      nombre: datos.nombre,
      texto: datos.texto,
      descripcion: datos.descripcion,
      opciones: datos.opciones,
    });
    setModificada(true);
  }

  /** Vuelve al CU 20, que repite la última búsqueda (flujo 5.A.2). */
  function volver() {
    router.push("/preguntas");
  }

  if (modificada) {
    return (
      <MarcoAplicacion>
        <div className={estilos.exito} role="status">
          <p>La operación ha culminado con éxito</p>
          <div className={estilos.botones}>
            <button type="button" className={estilos.principal} onClick={volver} autoFocus>
              Aceptar
            </button>
          </div>
        </div>
      </MarcoAplicacion>
    );
  }

  if (error) {
    return (
      <MarcoAplicacion>
        <div className={estilos.errores} role="alert">
          {error}
        </div>
        <div className={estilos.botones}>
          <button type="button" onClick={volver}>
            Volver
          </button>
        </div>
      </MarcoAplicacion>
    );
  }

  if (!pregunta) {
    return (
      <MarcoAplicacion>
        <p>Cargando pregunta...</p>
      </MarcoAplicacion>
    );
  }

  return (
    <MarcoAplicacion>
      <FormularioPregunta modo="modificacion" inicial={pregunta} onAceptar={actualizar} onCancelar={volver} />
    </MarcoAplicacion>
  );
}
