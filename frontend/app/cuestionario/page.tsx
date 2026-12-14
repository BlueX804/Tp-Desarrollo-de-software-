'use client';

import { useEffect, useRef, useState } from 'react';
import Link from 'next/link';
import {
  apiFetch,
  BloqueCuestionarioDTO,
  EstadoIngresoCuestionarioDTO,
  ResultadoCuestionarioDTO,
  TipoDocumento,
} from '@/lib/api';
import styles from './cuestionario.module.css';

type PasoCU26 = 'INGRESO' | 'INSTRUCCIONES' | 'BLOQUE' | 'RESULTADO';

export default function CompletarCuestionarioPage() {
  const [paso, setPaso] = useState<PasoCU26>('INGRESO');
  const [cargando, setCargando] = useState(false);
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);

  // Ingreso del candidato
  const [tipoDocumento, setTipoDocumento] = useState<TipoDocumento>('DNI');
  const [nroDocumento, setNroDocumento] = useState('');
  const [claveIngreso, setClaveIngreso] = useState('');

  // Estado del cuestionario
  const [ingreso, setIngreso] = useState<EstadoIngresoCuestionarioDTO | null>(null);
  const [bloque, setBloque] = useState<BloqueCuestionarioDTO | null>(null);
  const [respuestas, setRespuestas] = useState<Record<number, number[]>>({});
  const [preguntasFaltantes, setPreguntasFaltantes] = useState<Record<number, boolean>>({});
  const [resultado, setResultado] = useState<ResultadoCuestionarioDTO | null>(null);

  // Temporizador y modales del prototipo CU26
  const [segundosRestantes, setSegundosRestantes] = useState<number | null>(null);
  const [modalExito, setModalExito] = useState(false);
  const [modalTiempoAgotado, setModalTiempoAgotado] = useState(false);
  const tiempoAgotadoDisparado = useRef(false);

  const cargarBloqueEnEstado = (b: BloqueCuestionarioDTO) => {
    setBloque(b);
    setPreguntasFaltantes({});
    const iniciales: Record<number, number[]> = {};
    for (const p of b.preguntas) {
      const marcadas = p.opciones.filter((o) => o.respondido).map((o) => o.idItemOpcion);
      if (marcadas.length > 0) {
        iniciales[p.idItemPregunta] = marcadas;
      }
    }
    setRespuestas(iniciales);
    setPaso('BLOQUE');
  };

  useEffect(() => {
    const activo = paso === 'BLOQUE' && Boolean(bloque?.fechaHoraInicio) && Boolean(bloque?.duracionEnMinutos);
    tiempoAgotadoDisparado.current = false;

    const inicioMs = activo ? new Date(bloque!.fechaHoraInicio!).getTime() : 0;
    const finMs = activo ? inicioMs + bloque!.duracionEnMinutos! * 60 * 1000 : 0;

    const actualizar = () => {
      if (!activo) {
        setSegundosRestantes(null);
        return;
      }
      const diff = Math.max(0, Math.floor((finMs - Date.now()) / 1000));
      setSegundosRestantes(diff);
      if (diff === 0 && !tiempoAgotadoDisparado.current) {
        tiempoAgotadoDisparado.current = true;
        setModalTiempoAgotado(true);
      }
    };

    const inmediato = setTimeout(actualizar, 0);
    if (!activo) {
      return () => clearTimeout(inmediato);
    }

    const timer = setInterval(actualizar, 1000);
    return () => {
      clearTimeout(inmediato);
      clearInterval(timer);
    };
  }, [paso, bloque]);

  const formatearTiempo = (totalSegundos: number) => {
    const mins = Math.floor(totalSegundos / 60);
    const secs = totalSegundos % 60;
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  };

  const cerrarSesionCandidato = () => {
    setPaso('INGRESO');
    setIngreso(null);
    setBloque(null);
    setRespuestas({});
    setPreguntasFaltantes({});
    setResultado(null);
    setClaveIngreso('');
    setModalExito(false);
    setModalTiempoAgotado(false);
    setErrorGeneral(null);
  };

  const handleIngresar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorGeneral(null);
    setCargando(true);
    try {
      const data = await apiFetch<EstadoIngresoCuestionarioDTO>('/api/cuestionarios/ingresar', {
        method: 'POST',
        body: JSON.stringify({
          tipoDocumento,
          nroDocumento: nroDocumento.trim(),
          claveIngreso: claveIngreso.trim(),
        }),
      });
      setIngreso(data);

      if (data.estado === 'ACTIVO') {
        setPaso('INSTRUCCIONES');
      } else if (data.estado === 'EN_PROCESO' && data.bloqueActual) {
        cargarBloqueEnEstado(data.bloqueActual);
      } else {
        const res = await apiFetch<ResultadoCuestionarioDTO>(`/api/cuestionarios/${data.idCuestionario}/resultado`);
        setResultado(res);
        setPaso('RESULTADO');
      }
    } catch (err: unknown) {
      setErrorGeneral(err instanceof Error ? err.message : 'Error al ingresar');
    } finally {
      setCargando(false);
    }
  };

  const handleIniciar = async () => {
    if (!ingreso) return;
    setErrorGeneral(null);
    setCargando(true);
    try {
      const primerBloque = await apiFetch<BloqueCuestionarioDTO>(
        `/api/cuestionarios/${ingreso.idCuestionario}/comenzar`,
        { method: 'POST' }
      );
      cargarBloqueEnEstado(primerBloque);
    } catch (err: unknown) {
      setErrorGeneral(err instanceof Error ? err.message : 'Error al iniciar');
    } finally {
      setCargando(false);
    }
  };

  const toggleOpcion = (idPregunta: number, idOpcion: number, esMultiple: boolean) => {
    setRespuestas((prev) => {
      const actuales = prev[idPregunta] || [];
      if (!esMultiple) {
        return { ...prev, [idPregunta]: [idOpcion] };
      }
      const existe = actuales.includes(idOpcion);
      const nuevas = existe ? actuales.filter((id) => id !== idOpcion) : [...actuales, idOpcion];
      return { ...prev, [idPregunta]: nuevas };
    });
    setPreguntasFaltantes((prev) => ({ ...prev, [idPregunta]: false }));
  };

  const handleSiguienteBloque = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!bloque) return;
    setErrorGeneral(null);

    const faltantes: Record<number, boolean> = {};
    let hayFaltantes = false;
    for (const p of bloque.preguntas) {
      if (!respuestas[p.idItemPregunta] || respuestas[p.idItemPregunta].length === 0) {
        faltantes[p.idItemPregunta] = true;
        hayFaltantes = true;
      }
    }

    if (hayFaltantes) {
      setPreguntasFaltantes(faltantes);
      return;
    }

    setCargando(true);
    try {
      const payload = {
        respuestas: bloque.preguntas.map((p) => ({
          idItemPregunta: p.idItemPregunta,
          idsItemOpcionSeleccionados: respuestas[p.idItemPregunta],
        })),
      };

      const respuestaApi = await apiFetch<BloqueCuestionarioDTO | ResultadoCuestionarioDTO>(
        `/api/cuestionarios/${bloque.idCuestionario}/bloques/${bloque.nroBloque}/responder`,
        {
          method: 'POST',
          body: JSON.stringify(payload),
        }
      );

      if ('preguntas' in respuestaApi) {
        cargarBloqueEnEstado(respuestaApi);
        window.scrollTo({ top: 0, behavior: 'smooth' });
      } else {
        setResultado(respuestaApi);
        setModalExito(true);
      }
    } catch (err: unknown) {
      setErrorGeneral(err instanceof Error ? err.message : 'Error al guardar respuestas');
    } finally {
      setCargando(false);
    }
  };

  const sinNingunaRespuestaEnBloque =
    bloque?.preguntas.every((p) => !respuestas[p.idItemPregunta] || respuestas[p.idItemPregunta].length === 0) ?? true;

  const aviso = errorGeneral && (
    <div className={styles.aviso} role="alert">
      {errorGeneral}
    </div>
  );

  if (paso === 'INGRESO') {
    return (
      <main className={styles.pantallaIngreso}>
        <section className={styles.tarjeta}>
          <p className={styles.marca}>CAPIT@L HUMANO</p>
          <h1>Ingreso al cuestionario</h1>

          <nav className={styles.pestanias} aria-label="Tipo de acceso">
            <Link className={styles.pestania} href="/login">
              Ingresar como usuario
            </Link>
            <span className={`${styles.pestania} ${styles.pestaniaActiva}`} aria-current="page">
              Realizar cuestionario
            </span>
          </nav>

          {aviso}

          <form onSubmit={handleIngresar}>
            <label className={styles.campo}>
              Tipo de documento
              <select className={styles.entrada} value={tipoDocumento} onChange={(e) => setTipoDocumento(e.target.value as TipoDocumento)}>
                <option value="DNI">DNI</option>
                <option value="LE">LE</option>
                <option value="LC">LC</option>
                <option value="PP">PP</option>
              </select>
            </label>
            <label className={styles.campo}>
              Número de documento
              <input className={styles.entrada} type="text" required value={nroDocumento} onChange={(e) => setNroDocumento(e.target.value)} />
            </label>
            <label className={styles.campo}>
              Clave de ingreso
              <input className={styles.entrada} type="password" required value={claveIngreso} onChange={(e) => setClaveIngreso(e.target.value)} />
            </label>
            <button type="submit" className={`${styles.boton} ${styles.botonAncho}`} disabled={cargando}>
              {cargando ? 'Ingresando...' : 'Aceptar'}
            </button>
          </form>
        </section>
      </main>
    );
  }

  return (
    <div className={styles.pantalla}>
      <header className={styles.barra}>
        <div className={styles.marcaBarra}>
          <span className={styles.logo} aria-hidden="true">CH</span>
          <span>
            <strong>Capit@l Humano</strong>
            {ingreso && (
              <small>
                Está siendo evaluado para: {ingreso.puesto} - {ingreso.empresa}
              </small>
            )}
          </span>
        </div>

        {ingreso && (
          <div className={styles.datosCandidato}>
            <span>
              Bienvenido, <strong>{ingreso.nombreCandidato}</strong>
            </span>
            <button type="button" className={styles.enlaceBarra} onClick={cerrarSesionCandidato}>
              Cerrar cuestionario
            </button>
          </div>
        )}
      </header>

      <main className={styles.content}>
        {aviso}

        {paso === 'INSTRUCCIONES' && ingreso && (
          <div className={styles.panel}>
            <h2>Cuestionario - Instrucciones</h2>
            <p className={styles.instrucciones}>
              {ingreso.instrucciones ||
                `Duración total: ${ingreso.duracionEnMinutos} minutos. Lea atentamente cada pregunta y seleccione la opción u opciones que considere correctas antes de presionar Siguiente.`}
            </p>
            <div className={styles.acciones}>
              <button type="button" className={styles.botonSecundario} onClick={cerrarSesionCandidato} disabled={cargando}>
                Cancelar
              </button>
              <button type="button" className={styles.boton} onClick={handleIniciar} disabled={cargando}>
                {cargando ? 'Iniciando...' : 'Aceptar'}
              </button>
            </div>
          </div>
        )}

        {paso === 'BLOQUE' && bloque && (
          <form onSubmit={handleSiguienteBloque}>
            <div className={styles.encabezadoBloque}>
              <h2>
                Bloque {bloque.nroBloque} de {bloque.totalBloques}
              </h2>
              {segundosRestantes !== null && (
                <div className={`${styles.temporizador} ${segundosRestantes === 0 ? styles.temporizadorAgotado : ''}`}>
                  Tiempo restante: {formatearTiempo(segundosRestantes)}
                </div>
              )}
            </div>

            {bloque.preguntas
              .slice()
              .sort((a, b) => a.ordenVisualizacion - b.ordenVisualizacion)
              .map((pregunta, idx) => {
                const esMultiple = pregunta.tipo === 'OPCION_MULTIPLE';
                const seleccionadas = respuestas[pregunta.idItemPregunta] || [];
                const falta = preguntasFaltantes[pregunta.idItemPregunta];

                return (
                  <div
                    key={pregunta.idItemPregunta}
                    role="group"
                    aria-labelledby={`texto-preg-${pregunta.idItemPregunta}`}
                    className={`${styles.pregunta} ${falta ? styles.preguntaFaltante : ''}`}
                  >
                    <p id={`texto-preg-${pregunta.idItemPregunta}`} className={styles.textoPregunta}>
                      {idx + 1}. {pregunta.texto}
                    </p>
                    {pregunta.descripcion && <p className={styles.descripcionPregunta}>{pregunta.descripcion}</p>}

                    {falta && <p className={styles.errorCampo}>Debe seleccionar su respuesta</p>}

                    <div className={styles.opciones}>
                      {pregunta.opciones
                        .slice()
                        .sort((a, b) => a.ordenVisualizacion - b.ordenVisualizacion)
                        .map((op) => (
                          <label key={op.idItemOpcion} className={styles.opcion}>
                            <input
                              type={esMultiple ? 'checkbox' : 'radio'}
                              name={`preg-${pregunta.idItemPregunta}`}
                              checked={seleccionadas.includes(op.idItemOpcion)}
                              onChange={() => toggleOpcion(pregunta.idItemPregunta, op.idItemOpcion, esMultiple)}
                            />
                            <span>{op.texto}</span>
                          </label>
                        ))}
                    </div>
                  </div>
                );
              })}

            <div className={styles.accionesDerecha}>
              <button type="submit" className={styles.boton} disabled={cargando}>
                {cargando ? 'Procesando...' : 'Siguiente'}
              </button>
            </div>
          </form>
        )}

        {paso === 'RESULTADO' && resultado && (
          <div className={styles.panel}>
            <h2>Resumen del cuestionario ({resultado.estado})</h2>
            {resultado.puntajeTotal !== null && resultado.puntajeTotal !== undefined && (
              <p className={styles.puntajeTotal}>
                <strong>Puntaje total:</strong> {resultado.puntajeTotal.toFixed(2)}
              </p>
            )}
            {resultado.competencias?.map((c) => (
              <div key={c.competencia} className={styles.competencia}>
                <strong>{c.competencia}:</strong> {c.puntaje?.toFixed(2) ?? '-'}
                {c.factores?.length > 0 && (
                  <ul>
                    {c.factores.map((f) => (
                      <li key={f.factor}>
                        {f.factor}: {f.puntaje?.toFixed(2) ?? '-'}
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
            <div className={styles.accionesDerecha}>
              <button type="button" className={styles.boton} onClick={cerrarSesionCandidato}>
                Salir
              </button>
            </div>
          </div>
        )}
      </main>

      {modalExito && (
        <div className={styles.fondoModal}>
          <div className={styles.modal} role="dialog" aria-modal="true" aria-labelledby="titulo-modal-exito">
            <h2 id="titulo-modal-exito">Cuestionario completado con exito</h2>
            <p>Tus respuestas quedaron registradas.</p>
            <button
              type="button"
              className={styles.boton}
              onClick={() => {
                setModalExito(false);
                setPaso('RESULTADO');
              }}
            >
              Aceptar
            </button>
          </div>
        </div>
      )}

      {modalTiempoAgotado && (
        <div className={styles.fondoModal}>
          <div className={styles.modal} role="alertdialog" aria-modal="true" aria-labelledby="titulo-modal-tiempo">
            <h2 id="titulo-modal-tiempo">Tiempo para completar cuestionario agotado</h2>
            {sinNingunaRespuestaEnBloque && <p>No ha proporcionado ninguna respuesta.</p>}
            <button
              type="button"
              className={styles.boton}
              onClick={async () => {
                setModalTiempoAgotado(false);
                if (ingreso) {
                  try {
                    const res = await apiFetch<ResultadoCuestionarioDTO>(
                      `/api/cuestionarios/${ingreso.idCuestionario}/resultado`
                    );
                    setResultado(res);
                    setPaso('RESULTADO');
                    return;
                  } catch {
                    // fallback
                  }
                }
                cerrarSesionCandidato();
              }}
            >
              Aceptar
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
