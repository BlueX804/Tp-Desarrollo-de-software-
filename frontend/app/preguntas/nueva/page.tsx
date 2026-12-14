"use client";

// CU 21 — Dar de alta Pregunta. Se invoca desde el CU 20 con el botón Nuevo.

import { useState, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import estilos from "@/components/formularioAlta.module.css";
import propios from "@/components/preguntas.module.css";
import { apiPost } from "@/lib/http";
import { guardarCriterios, type PreguntaDetalle } from "@/lib/preguntas";
import BarraSuperior from "@/components/BarraSuperior";
import MenuPrincipal from "@/components/MenuPrincipal";
import FormularioPregunta, { type DatosPregunta } from "@/components/FormularioPregunta";

function MarcoAplicacion({ children }: { children: ReactNode }) {
  return (
    <div className={estilos.appShell}>
      <MenuPrincipal activePath="/preguntas" />
      <main className={estilos.appMain}>
        <BarraSuperior pagina="Dar de alta pregunta" />
        <section className={`${estilos.contenedor} ${propios.contenedorAncho}`}>
          <header className={estilos.encabezado}>
            <p className={estilos.eyebrow}>PREGUNTAS</p>
            <h1>Dar de alta una pregunta</h1>
          </header>
          {children}
        </section>
      </main>
    </div>
  );
}

export default function AltaPreguntaPage() {
  const router = useRouter();
  const [creada, setCreada] = useState<PreguntaDetalle | null>(null);
  const [formulario, setFormulario] = useState(0); // cambia para dejar el formulario en blanco

  /** Paso 3: el sistema registra la nueva pregunta. */
  async function registrar(datos: DatosPregunta) {
    const resultado = await apiPost<PreguntaDetalle>("/api/preguntas", datos);
    setCreada(resultado);
  }

  /** Flujo 5.A: el actor elige "SI" y vuelve al paso 1 con la pantalla en blanco. */
  function cargarOtra() {
    setCreada(null);
    setFormulario((n) => n + 1);
  }

  /**
   * Paso 5 (NO) y flujo 1.A.2 (Cancelar): vuelve al CU 20. Tras un alta, la grilla se actualiza
   * mostrando las preguntas del factor de la que se acaba de crear (CU 20, flujo 3.A.2).
   */
  function volver(ultima?: PreguntaDetalle) {
    if (ultima) {
      guardarCriterios({ idCompetencia: String(ultima.idCompetencia), idFactor: String(ultima.idFactor), nombre: "" });
    }
    router.push("/preguntas");
  }

  if (creada) {
    return (
      <MarcoAplicacion>
        <div className={estilos.exito} role="status">
          <p>La Pregunta {creada.nombre} se ha creado correctamente ¿Desea cargar otra?</p>
          <div className={estilos.botones}>
            <button type="button" className={estilos.principal} onClick={cargarOtra} autoFocus>
              SI
            </button>
            <button type="button" onClick={() => volver(creada)}>
              NO
            </button>
          </div>
        </div>
      </MarcoAplicacion>
    );
  }

  return (
    <MarcoAplicacion>
      <FormularioPregunta key={formulario} modo="alta" onAceptar={registrar} onCancelar={() => volver()} />
    </MarcoAplicacion>
  );
}
