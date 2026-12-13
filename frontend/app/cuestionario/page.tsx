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

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      <header style={{ background: '#ffffff', borderBottom: '1px solid var(--border)', padding: '0.85rem 2rem' }}>
        <div style={{ maxWidth: 1100, margin: '0 auto', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', flexWrap: 'wrap' }}>
            <Link href="/" style={{ fontWeight: 800, fontSize: '1.2rem', color: 'var(--text)', textDecoration: 'none' }}>
              Capital Humano
            </Link>
            {ingreso && (
              <>
                <span style={{ fontSize: '0.92rem', color: 'var(--muted)' }}>
                  Está siendo evaluado para: <strong>{ingreso.puesto} - {ingreso.empresa}</strong>
                </span>
                <button
                  type="button"
                  onClick={cerrarSesionCandidato}
                  style={{ background: 'none', border: 'none', textDecoration: 'underline', cursor: 'pointer', fontSize: '0.88rem', color: 'var(--text)' }}
                >
                  Cerrar cuestionario
                </button>
              </>
            )}
          </div>

          {ingreso && (
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', fontSize: '0.92rem' }}>
              <span>Bienvenido, <strong>{ingreso.nombreCandidato}</strong></span>
              <button
                type="button"
                onClick={cerrarSesionCandidato}
                style={{ background: 'none', border: 'none', textDecoration: 'underline', cursor: 'pointer', color: 'var(--text)' }}
              >
                Cerrar sesión
              </button>
            </div>
          )}
        </div>
      </header>

      <main style={{ maxWidth: 860, width: '100%', margin: '2rem auto', padding: '0 1rem', flex: 1 }}>
        {errorGeneral && (
          <div style={{ background: 'var(--danger-bg)', color: 'var(--danger)', border: '1px solid #fecaca', padding: '0.85rem 1rem', borderRadius: 6, marginBottom: '1rem' }}>
            {errorGeneral}
          </div>
        )}

        {paso === 'INGRESO' && (
          <div className="card" style={{ maxWidth: 440, margin: '2rem auto' }}>
            <h2 style={{ marginTop: 0 }}>Ingreso al Cuestionario</h2>
            <form onSubmit={handleIngresar}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>Tipo de Documento</label>
                <select className="select" value={tipoDocumento} onChange={(e) => setTipoDocumento(e.target.value as TipoDocumento)}>
                  <option value="DNI">DNI</option>
                  <option value="LE">LE</option>
                  <option value="LC">LC</option>
                  <option value="PP">PP</option>
                </select>
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>Número de Documento</label>
                <input className="input" type="text" required value={nroDocumento} onChange={(e) => setNroDocumento(e.target.value)} />
              </div>
              <div style={{ marginBottom: '1.25rem' }}>
                <label style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>Clave de Ingreso</label>
                <input className="input" type="password" required value={claveIngreso} onChange={(e) => setClaveIngreso(e.target.value)} />
              </div>
              <button type="submit" className="btn btn-dark" style={{ width: '100%' }} disabled={cargando}>
                {cargando ? 'Ingresando...' : 'Aceptar'}
              </button>
            </form>
          </div>
        )}

        {paso === 'INSTRUCCIONES' && ingreso && (
          <div className="card">
            <h2 style={{ marginTop: 0 }}>Cuestionario - Instrucciones</h2>
            <p style={{ whiteSpace: 'pre-line', color: '#374151', marginBottom: '2rem' }}>
              {ingreso.instrucciones ||
                `Duración total: ${ingreso.duracionEnMinutos} minutos. Lea atentamente cada pregunta y seleccione la opción u opciones que considere correctas antes de presionar Siguiente.`}
            </p>
            <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem' }}>
              <button type="button" className="btn btn-outline" onClick={cerrarSesionCandidato} disabled={cargando}>
                Cancelar
              </button>
              <button type="button" className="btn btn-dark" onClick={handleIniciar} disabled={cargando}>
                {cargando ? 'Iniciando...' : 'Aceptar'}
              </button>
            </div>
          </div>
        )}

        {paso === 'BLOQUE' && bloque && (
          <form onSubmit={handleSiguienteBloque}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
              <h2 style={{ margin: 0, fontSize: '1.25rem' }}>
                Bloque {bloque.nroBloque} de {bloque.totalBloques}:
              </h2>
              {segundosRestantes !== null && (
                <div style={{ fontWeight: 700, fontSize: '1.05rem', color: segundosRestantes === 0 ? 'var(--danger)' : 'var(--text)' }}>
                  Temporizador: {formatearTiempo(segundosRestantes)}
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
                  <div key={pregunta.idItemPregunta} style={{ marginBottom: '1.75rem' }}>
                    <p style={{ fontWeight: 600, marginBottom: '0.35rem' }}>
                      {idx + 1}. {pregunta.texto}
                    </p>
                    {pregunta.descripcion && (
                      <p style={{ color: 'var(--muted)', fontSize: '0.88rem', marginTop: 0 }}>{pregunta.descripcion}</p>
                    )}

                    {falta && (
                      <div className="error-text" style={{ marginBottom: '0.5rem' }}>
                        Debe seleccionar su respuesta
                      </div>
                    )}

                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem', paddingLeft: '0.5rem' }}>
                      {pregunta.opciones
                        .slice()
                        .sort((a, b) => a.ordenVisualizacion - b.ordenVisualizacion)
                        .map((op) => {
                          const checked = seleccionadas.includes(op.idItemOpcion);
                          return (
                            <label key={op.idItemOpcion} style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', cursor: 'pointer' }}>
                              <input
                                type={esMultiple ? 'checkbox' : 'radio'}
                                name={`preg-${pregunta.idItemPregunta}`}
                                checked={checked}
                                onChange={() => toggleOpcion(pregunta.idItemPregunta, op.idItemOpcion, esMultiple)}
                              />
                              <span>{op.texto}</span>
                            </label>
                          );
                        })}
                    </div>
                  </div>
                );
              })}

            <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
              <button type="submit" className="btn btn-dark" disabled={cargando}>
                {cargando ? 'Procesando...' : 'Siguiente'}
              </button>
            </div>
          </form>
        )}

        {paso === 'RESULTADO' && resultado && (
          <div className="card">
            <h2 style={{ marginTop: 0 }}>Resumen del Cuestionario ({resultado.estado})</h2>
            {resultado.puntajeTotal !== null && resultado.puntajeTotal !== undefined && (
              <p style={{ fontSize: '1.1rem' }}>
                <strong>Puntaje Total:</strong> {resultado.puntajeTotal.toFixed(2)}
              </p>
            )}
            {resultado.competencias?.map((c) => (
              <div key={c.competencia} style={{ borderTop: '1px solid var(--border)', paddingTop: '0.75rem', marginTop: '0.75rem' }}>
                <strong>{c.competencia}:</strong> {c.puntaje?.toFixed(2) ?? '-'}
                {c.factores?.length > 0 && (
                  <ul style={{ margin: '0.35rem 0 0', color: 'var(--muted)' }}>
                    {c.factores.map((f) => (
                      <li key={f.factor}>
                        {f.factor}: {f.puntaje?.toFixed(2) ?? '-'}
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
            <button type="button" className="btn btn-dark" style={{ marginTop: '1.5rem' }} onClick={cerrarSesionCandidato}>
              Salir
            </button>
          </div>
        )}
      </main>

      {modalExito && (
        <div className="modal-backdrop">
          <div className="modal-box" style={{ textAlign: 'center' }}>
            <p style={{ fontSize: '1.05rem', fontWeight: 600, marginBottom: '1.5rem' }}>
              Cuestionario completado con exito
            </p>
            <button
              type="button"
              className="btn btn-dark"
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
        <div className="modal-backdrop">
          <div className="modal-box" style={{ textAlign: 'center' }}>
            <p style={{ fontSize: '1.05rem', fontWeight: 600, marginBottom: '0.5rem' }}>
              {sinNingunaRespuestaEnBloque
                ? 'Tiempo para completar cuestionario agotado.'
                : 'Tiempo para completar cuestionario agotado'}
            </p>
            {sinNingunaRespuestaEnBloque && (
              <p style={{ color: 'var(--muted)', marginTop: 0, marginBottom: '1.5rem' }}>
                No ha proporcionado ninguna respuesta.
              </p>
            )}
            <button
              type="button"
              className="btn btn-dark"
              style={{ marginTop: sinNingunaRespuestaEnBloque ? 0 : '1rem' }}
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