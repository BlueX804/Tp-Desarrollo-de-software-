'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import {
  ApiError,
  apiFetch,
  CandidatoResumenDTO,
  descargarExcelEvaluacion,
  EvaluacionCreadaDTO,
  PaginaCandidatosDTO,
  PuestoEvaluacionDTO,
} from '@/lib/api';

type PasoCU25 = 'SELECCION' | 'RESUMEN';

export default function EvaluarCandidatosPage() {
  // Sesión de Consultor (CU 01)
  const [usuarioConsultor, setUsuarioConsultor] = useState<string | null>(null);
  const [verificandoSesion, setVerificandoSesion] = useState(true);
  const [loginUser, setLoginUser] = useState('');
  const [loginPass, setLoginPass] = useState('');
  const [loginError, setLoginError] = useState<string | null>(null);

  // Flujo CU 25
  const [paso, setPaso] = useState<PasoCU25>('SELECCION');
  const [cargando, setCargando] = useState(false);

  // Filtros de búsqueda
  const [filtroNombre, setFiltroNombre] = useState('');
  const [filtroApellido, setFiltroApellido] = useState('');
  const [filtroNro, setFiltroNro] = useState('');
  const [errorFiltro, setErrorFiltro] = useState<string | null>(null);
  const [paginaData, setPaginaData] = useState<PaginaCandidatosDTO | null>(null);

  // Candidatos seleccionados
  const [seleccionados, setSeleccionados] = useState<CandidatoResumenDTO[]>([]);

  // Puestos y modales
  const [puestos, setPuestos] = useState<PuestoEvaluacionDTO[]>([]);
  const [modalPuestoAbierto, setModalPuestoAbierto] = useState(false);
  const [idPuestoSeleccionado, setIdPuestoSeleccionado] = useState<string>('');
  const [puestoValidado, setPuestoValidado] = useState<PuestoEvaluacionDTO | null>(null);
  const [errorSelectPuesto, setErrorSelectPuesto] = useState<string | null>(null);

  // Parámetros de evaluación
  const [duracionEnMinutos, setDuracionEnMinutos] = useState(30);
  const [cantPreguntasPorBloque, setCantPreguntasPorBloque] = useState(5);
  const [fechaCierre, setFechaCierre] = useState('');

  // Modales de advertencia / error / exportación
  const [modalErrorTitulo, setModalErrorTitulo] = useState<string | null>(null);
  const [modalErrorItems, setModalErrorItems] = useState<string[]>([]);
  const [evaluacionCreada, setEvaluacionCreada] = useState<EvaluacionCreadaDTO | null>(null);
  const [modalExportarAbierto, setModalExportarAbierto] = useState(false);

  useEffect(() => {
    apiFetch<{ usuario: string }>('/api/auth/yo')
      .then((res) => setUsuarioConsultor(res.usuario))
      .catch(() => setUsuarioConsultor(null))
      .finally(() => setVerificandoSesion(false));
  }, []);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoginError(null);
    setCargando(true);
    try {
      const res = await apiFetch<{ usuario: string }>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ usuario: loginUser.trim(), contrasenia: loginPass }),
      });
      setUsuarioConsultor(res.usuario);
    } catch (err: unknown) {
      setLoginError(err instanceof Error ? err.message : 'Credenciales inválidas');
    } finally {
      setCargando(false);
    }
  };

  const handleLogout = async () => {
    await fetch(`${process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080'}/api/auth/logout`, {
      method: 'POST',
      credentials: 'include',
    });
    setUsuarioConsultor(null);
  };

  const buscarPagina = async (page = 0) => {
    if (!filtroNombre.trim() && !filtroApellido.trim() && !filtroNro.trim()) {
      setErrorFiltro('Ingrese al menos un parámetro de busqueda.');
      return;
    }
    setErrorFiltro(null);
    setCargando(true);
    try {
      const params = new URLSearchParams({ page: String(page), size: '10' });
      if (filtroNombre.trim()) params.set('nombre', filtroNombre.trim());
      if (filtroApellido.trim()) params.set('apellido', filtroApellido.trim());
      if (filtroNro.trim()) params.set('nroCandidato', filtroNro.trim());

      const res = await apiFetch<PaginaCandidatosDTO>(`/api/evaluaciones/candidatos?${params.toString()}`);
      setPaginaData(res);
    } catch (err: unknown) {
      setErrorFiltro(err instanceof Error ? err.message : 'Error al buscar candidatos');
    } finally {
      setCargando(false);
    }
  };

  const agregarCandidato = (c: CandidatoResumenDTO) => {
    if (!seleccionados.some((s) => s.id === c.id)) {
      setSeleccionados((prev) => [...prev, c]);
    }
  };

  const quitarCandidato = (id: number) => {
    setSeleccionados((prev) => prev.filter((s) => s.id !== id));
  };

  const handleValidarCandidatosYAbrirPuesto = async () => {
    if (seleccionados.length === 0) return;
    setCargando(true);
    try {
      await apiFetch<void>('/api/evaluaciones/validar-candidatos', {
        method: 'POST',
        body: JSON.stringify(seleccionados.map((s) => s.id)),
      });

      const listaPuestos = await apiFetch<PuestoEvaluacionDTO[]>('/api/evaluaciones/puestos');
      setPuestos(listaPuestos);
      setIdPuestoSeleccionado('');
      setPuestoValidado(null);
      setErrorSelectPuesto(null);
      setModalPuestoAbierto(true);
    } catch (err: unknown) {
      if (err instanceof ApiError) {
        setModalErrorTitulo(err.message || 'Los siguientes candidatos tiene cuestionarios activos:');
        setModalErrorItems(err.detalles);
      } else {
        setModalErrorTitulo('No se pudo validar los candidatos');
        setModalErrorItems([]);
      }
    } finally {
      setCargando(false);
    }
  };

  const handleSeleccionarPuesto = async (valorId: string) => {
    setIdPuestoSeleccionado(valorId);
    setErrorSelectPuesto(null);
    setPuestoValidado(null);

    if (!valorId) return;

    setCargando(true);
    try {
      const validado = await apiFetch<PuestoEvaluacionDTO>(`/api/evaluaciones/puestos/${valorId}/validar`);
      setPuestoValidado(validado);
    } catch (err: unknown) {
      setIdPuestoSeleccionado('');
      if (err instanceof ApiError) {
        setModalErrorTitulo(
          err.message || 'Las siguientes competencias no cumplen las condiciones para ser evaluadas:'
        );
        setModalErrorItems(err.detalles);
      } else {
        setModalErrorTitulo('El puesto seleccionado no cumple las condiciones para ser evaluado');
        setModalErrorItems([]);
      }
    } finally {
      setCargando(false);
    }
  };

  const handleConfirmarPuestoModal = () => {
    if (!idPuestoSeleccionado || !puestoValidado) {
      setErrorSelectPuesto('* Seleccione un puesto');
      return;
    }
    setModalPuestoAbierto(false);
    setPaso('RESUMEN');
  };

  const handleFinalizarEvaluacion = async () => {
    if (!puestoValidado) return;
    setCargando(true);
    try {
      const creada = await apiFetch<EvaluacionCreadaDTO>('/api/evaluaciones', {
        method: 'POST',
        body: JSON.stringify({
          idPuesto: puestoValidado.id,
          idsCandidatos: seleccionados.map((s) => s.id),
          duracionEnMinutos,
          cantPreguntasPorBloque,
          fechaCierre: fechaCierre || null,
        }),
      });
      setEvaluacionCreada(creada);
      setModalExportarAbierto(true);
    } catch (err: unknown) {
      setModalErrorTitulo(err instanceof Error ? err.message : 'Error al crear la evaluación');
      setModalErrorItems([]);
    } finally {
      setCargando(false);
    }
  };

  const reiniciarFlujo = () => {
    setModalExportarAbierto(false);
    setEvaluacionCreada(null);
    setSeleccionados([]);
    setPuestoValidado(null);
    setPaso('SELECCION');
  };

  if (verificandoSesion) {
    return <div style={{ padding: '3rem', textAlign: 'center' }}>Cargando...</div>;
  }

  if (!usuarioConsultor) {
    return (
      <div className="card" style={{ maxWidth: 420, margin: '4rem auto' }}>
        <h2 style={{ marginTop: 0 }}>Capital Humano — Ingreso Consultor</h2>
        <p style={{ color: 'var(--muted)', fontSize: '0.9rem' }}>
          Iniciá sesión para gestionar evaluaciones de candidatos.
        </p>
        {loginError && <div className="error-text" style={{ marginBottom: '1rem' }}>{loginError}</div>}
        <form onSubmit={handleLogin}>
          <div style={{ marginBottom: '1rem' }}>
            <label style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>Usuario</label>
            <input className="input" type="text" required value={loginUser} onChange={(e) => setLoginUser(e.target.value)} />
          </div>
          <div style={{ marginBottom: '1.25rem' }}>
            <label style={{ display: 'block', fontWeight: 600, marginBottom: 4 }}>Contraseña</label>
            <input className="input" type="password" required value={loginPass} onChange={(e) => setLoginPass(e.target.value)} />
          </div>
          <button type="submit" className="btn btn-dark" style={{ width: '100%' }} disabled={cargando}>
            {cargando ? 'Ingresando...' : 'Iniciar Sesión'}
          </button>
        </form>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      <aside
        style={{
          width: 240,
          background: '#1f2328',
          color: '#f3f4f6',
          padding: '1.5rem 1rem',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          flexShrink: 0,
        }}
      >
        <div>
          <Link href="/" style={{ color: '#fff', fontWeight: 800, fontSize: '1.25rem', textDecoration: 'none', display: 'block', marginBottom: '2rem' }}>
            Capital Humano
          </Link>

          <div style={{ marginBottom: '1.5rem' }}>
            <div style={{ fontSize: '0.78rem', textTransform: 'uppercase', color: '#9ca3af', fontWeight: 700, marginBottom: '0.5rem' }}>
              Evaluaciones
            </div>
            <div
              onClick={reiniciarFlujo}
              style={{
                padding: '0.5rem 0.75rem',
                borderRadius: 6,
                background: '#374151',
                fontWeight: 600,
                fontSize: '0.9rem',
                cursor: 'pointer',
                display: 'flex',
                justifyContent: 'space-between',
              }}
            >
              <span>Evaluar Candidatos</span>
              <span>&gt;</span>
            </div>
            <div style={{ padding: '0.5rem 0.75rem', fontSize: '0.9rem', color: '#9ca3af', display: 'flex', justifyContent: 'space-between' }}>
              <span>Importar Candidatos</span>
              <span>&gt;</span>
            </div>
          </div>

          <div style={{ marginBottom: '1.5rem' }}>
            <div style={{ fontSize: '0.78rem', textTransform: 'uppercase', color: '#9ca3af', fontWeight: 700, marginBottom: '0.5rem' }}>
              Reportes
            </div>
            {['Orden de mérito', 'Reporte comparativo', 'Exportar resultados'].map((item) => (
              <div key={item} style={{ padding: '0.45rem 0.75rem', fontSize: '0.9rem', color: '#9ca3af', display: 'flex', justifyContent: 'space-between' }}>
                <span>{item}</span>
                <span>&gt;</span>
              </div>
            ))}
          </div>

          <div>
            <div style={{ fontSize: '0.78rem', textTransform: 'uppercase', color: '#9ca3af', fontWeight: 700, marginBottom: '0.5rem' }}>
              Parámetros del sistema
            </div>
            {['Puestos', 'Competencias', 'Factores', 'Preguntas'].map((item) => (
              <div key={item} style={{ padding: '0.45rem 0.75rem', fontSize: '0.9rem', color: '#9ca3af', display: 'flex', justifyContent: 'space-between' }}>
                <span>{item}</span>
                <span>&gt;</span>
              </div>
            ))}
          </div>
        </div>

        <button
          type="button"
          onClick={handleLogout}
          style={{
            background: 'none',
            border: '1px solid #4b5563',
            color: '#f3f4f6',
            padding: '0.55rem',
            borderRadius: 6,
            cursor: 'pointer',
            fontWeight: 600,
          }}
        >
          Cerrar Sesión
        </button>
      </aside>

      <main style={{ flex: 1, padding: '2rem 2.5rem', maxWidth: 1050 }}>
        <h1 style={{ marginTop: 0, fontSize: '1.6rem', marginBottom: '1.5rem' }}>Evaluar Candidatos</h1>

        {paso === 'SELECCION' && (
          <>
            <div className="card" style={{ marginBottom: '1.5rem' }}>
              <div style={{ fontWeight: 700, marginBottom: '0.75rem' }}>Filtrar:</div>
              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  buscarPagina(0);
                }}
                style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr auto', gap: '0.75rem', alignItems: 'end' }}
              >
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>Nombre</label>
                  <input
                    className="input"
                    placeholder="Ingrese nombre del candidato"
                    value={filtroNombre}
                    onChange={(e) => setFiltroNombre(e.target.value)}
                  />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>Apellido</label>
                  <input
                    className="input"
                    placeholder="Ingrese apellido del candidato"
                    value={filtroApellido}
                    onChange={(e) => setFiltroApellido(e.target.value)}
                  />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>Número Candidato</label>
                  <input
                    className="input"
                    placeholder="Ingrese número de candidato"
                    value={filtroNro}
                    onChange={(e) => setFiltroNro(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-dark" disabled={cargando}>
                  Buscar
                </button>
              </form>

              {errorFiltro && <div className="error-text" style={{ marginTop: '0.6rem' }}>{errorFiltro}</div>}
            </div>

            {paginaData && (
              <div style={{ marginBottom: '2rem' }}>
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Nombre</th>
                      <th>Apellido</th>
                      <th>Número Candidato</th>
                      <th>Acción</th>
                    </tr>
                  </thead>
                  <tbody>
                    {paginaData.contenido.length === 0 ? (
                      <tr>
                        <td colSpan={4} style={{ textAlign: 'center', color: 'var(--muted)' }}>
                          No se encontraron candidatos con esos criterios.
                        </td>
                      </tr>
                    ) : (
                      paginaData.contenido.map((c) => {
                        const yaAgregado = seleccionados.some((s) => s.id === c.id);
                        return (
                          <tr key={c.id}>
                            <td>{c.nombre}</td>
                            <td>{c.apellido}</td>
                            <td>{c.nroCandidato}</td>
                            <td>
                              <button
                                type="button"
                                className="btn btn-outline btn-sm"
                                disabled={yaAgregado}
                                onClick={() => agregarCandidato(c)}
                              >
                                {yaAgregado ? 'Agregado' : 'Agregar'}
                              </button>
                            </td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>

                {paginaData.totalPaginas > 1 && (
                  <div style={{ display: 'flex', justifyContent: 'center', gap: '0.4rem', marginTop: '0.85rem' }}>
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      disabled={paginaData.pagina === 0}
                      onClick={() => buscarPagina(paginaData.pagina - 1)}
                    >
                      &larr;
                    </button>
                    {Array.from({ length: paginaData.totalPaginas }, (_, idx) => (
                      <button
                        key={idx}
                        type="button"
                        className={`btn btn-sm ${idx === paginaData.pagina ? 'btn-dark' : 'btn-outline'}`}
                        onClick={() => buscarPagina(idx)}
                      >
                        {idx + 1}
                      </button>
                    ))}
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      disabled={paginaData.pagina + 1 >= paginaData.totalPaginas}
                      onClick={() => buscarPagina(paginaData.pagina + 1)}
                    >
                      &rarr;
                    </button>
                  </div>
                )}
              </div>
            )}

            <div>
              <h3 style={{ marginBottom: '0.75rem' }}>Candidatos Seleccionados:</h3>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Nombre</th>
                    <th>Apellido</th>
                    <th>Número Candidato</th>
                    <th>Acción</th>
                  </tr>
                </thead>
                <tbody>
                  {seleccionados.length === 0 ? (
                    <tr>
                      <td colSpan={4} style={{ textAlign: 'center', color: 'var(--muted)' }}>
                        Aún no hay candidatos seleccionados.
                      </td>
                    </tr>
                  ) : (
                    seleccionados.map((c) => (
                      <tr key={c.id}>
                        <td>{c.nombre}</td>
                        <td>{c.apellido}</td>
                        <td>{c.nroCandidato}</td>
                        <td>
                          <button type="button" className="btn btn-outline btn-sm" onClick={() => quitarCandidato(c.id)}>
                            Quitar
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>

              <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '1.25rem' }}>
                <button
                  type="button"
                  className="btn btn-dark"
                  disabled={seleccionados.length === 0 || cargando}
                  onClick={handleValidarCandidatosYAbrirPuesto}
                >
                  Siguiente
                </button>
              </div>
            </div>
          </>
        )}

        {paso === 'RESUMEN' && puestoValidado && (
          <div>
            <div className="card" style={{ marginBottom: '1.5rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
                <div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--muted)' }}>Puesto seleccionado</div>
                  <strong style={{ fontSize: '1.15rem' }}>{puestoValidado.nombre}</strong>
                  <div style={{ fontSize: '0.92rem', marginTop: '0.25rem' }}>
                    <strong>Empresa:</strong> {puestoValidado.empresa}
                  </div>
                </div>
                <button type="button" className="btn btn-outline btn-sm" onClick={() => setModalPuestoAbierto(true)}>
                  Cambiar Puesto
                </button>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginTop: '1.25rem', paddingTop: '1rem', borderTop: '1px solid var(--border)' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>
                    Duración (minutos)
                  </label>
                  <input
                    className="input"
                    type="number"
                    min={1}
                    value={duracionEnMinutos}
                    onChange={(e) => setDuracionEnMinutos(Number(e.target.value))}
                  />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>
                    Preguntas por bloque
                  </label>
                  <input
                    className="input"
                    type="number"
                    min={1}
                    value={cantPreguntasPorBloque}
                    onChange={(e) => setCantPreguntasPorBloque(Number(e.target.value))}
                  />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 4 }}>
                    Fecha de cierre (opcional)
                  </label>
                  <input
                    className="input"
                    type="date"
                    value={fechaCierre}
                    onChange={(e) => setFechaCierre(e.target.value)}
                  />
                </div>
              </div>
            </div>

            <h3 style={{ marginBottom: '0.75rem' }}>Candidatos Seleccionados:</h3>
            <table className="data-table">
              <thead>
                <tr>
                  <th>Nombre</th>
                  <th>Apellido</th>
                  <th>Número Candidato</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>
                {seleccionados.map((c) => (
                  <tr key={c.id}>
                    <td>{c.nombre}</td>
                    <td>{c.apellido}</td>
                    <td>{c.nroCandidato}</td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        disabled={seleccionados.length <= 1}
                        onClick={() => quitarCandidato(c.id)}
                      >
                        Quitar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '1.5rem' }}>
              <button type="button" className="btn btn-outline" onClick={() => setPaso('SELECCION')} disabled={cargando}>
                Volver
              </button>
              <button type="button" className="btn btn-dark" onClick={handleFinalizarEvaluacion} disabled={cargando}>
                {cargando ? 'Generando...' : 'Finalizar'}
              </button>
            </div>
          </div>
        )}
      </main>

      {modalPuestoAbierto && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <button type="button" className="modal-close" onClick={() => setModalPuestoAbierto(false)}>
              &times;
            </button>
            <label style={{ display: 'block', fontWeight: 700, marginBottom: '0.5rem' }}>Puesto</label>
            <select
              className={`select ${errorSelectPuesto ? 'select-error' : ''}`}
              value={idPuestoSeleccionado}
              onChange={(e) => handleSeleccionarPuesto(e.target.value)}
            >
              <option value="">Seleccionar</option>
              {puestos.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nombre}
                </option>
              ))}
            </select>

            {errorSelectPuesto && <div className="error-text">{errorSelectPuesto}</div>}

            {puestoValidado && (
              <div style={{ marginTop: '1rem', fontSize: '0.92rem' }}>
                <div style={{ marginBottom: '0.65rem' }}>
                  <strong>Empresa:</strong> {puestoValidado.empresa}
                </div>
                <div style={{ fontWeight: 700, marginBottom: '0.35rem' }}>Competencias</div>
                <ul style={{ margin: 0, paddingLeft: '1.25rem' }}>
                  {puestoValidado.competencias.map((comp) => (
                    <li key={comp.idCompetencia}>
                      {comp.nombre} ({comp.ponderacionRequerida})
                    </li>
                  ))}
                </ul>
              </div>
            )}

            <div style={{ display: 'flex', justifyContent: 'center', marginTop: '1.5rem' }}>
              <button type="button" className="btn btn-dark" onClick={handleConfirmarPuestoModal} disabled={cargando}>
                Siguiente
              </button>
            </div>
          </div>
        </div>
      )}

      {modalErrorTitulo && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <button type="button" className="modal-close" onClick={() => setModalErrorTitulo(null)}>
              &times;
            </button>
            <p style={{ fontWeight: 600, marginTop: '0.25rem' }}>{modalErrorTitulo}</p>
            {modalErrorItems.length > 0 && (
              <ul style={{ paddingLeft: '1.25rem', marginBottom: '1.25rem' }}>
                {modalErrorItems.map((item, idx) => (
                  <li key={idx}>{item}</li>
                ))}
              </ul>
            )}
            <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
              <button type="button" className="btn btn-dark" onClick={() => setModalErrorTitulo(null)}>
                Aceptar
              </button>
            </div>
          </div>
        </div>
      )}

      {modalExportarAbierto && evaluacionCreada && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <button type="button" className="modal-close" onClick={reiniciarFlujo}>
              &times;
            </button>
            <p style={{ fontWeight: 600, marginTop: '0.25rem' }}>
              ¿Desea exportar la lista de candidatos con sus clave a un archivo excel ?
            </p>

            <div style={{ maxHeight: 180, overflowY: 'auto', margin: '1rem 0', fontSize: '0.85rem', border: '1px solid var(--border)', borderRadius: 6 }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Candidato</th>
                    <th>Doc.</th>
                    <th>Clave</th>
                  </tr>
                </thead>
                <tbody>
                  {evaluacionCreada.candidatos.map((c) => (
                    <tr key={c.idCuestionario}>
                      <td>{c.nombre} {c.apellido}</td>
                      <td>{c.tipoDocumento} {c.nroDocumento}</td>
                      <td><strong>{c.claveIngreso}</strong></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div style={{ display: 'flex', justifyContent: 'center', gap: '1.5rem', marginTop: '1.25rem' }}>
              <button type="button" className="btn btn-outline" onClick={reiniciarFlujo}>
                No
              </button>
              <button
                type="button"
                className="btn btn-dark"
                onClick={async () => {
                  await descargarExcelEvaluacion(evaluacionCreada.idEvaluacion);
                  reiniciarFlujo();
                }}
              >
                Si
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}