'use client';

import { useState } from 'react';
import BarraSuperior from '@/components/BarraSuperior';
import MenuPrincipal from '@/components/MenuPrincipal';
import {
  ApiError,
  apiFetch,
  CandidatoResumenDTO,
  descargarExcelEvaluacion,
  EvaluacionCreadaDTO,
  PaginaCandidatosDTO,
  PuestoEvaluacionDTO,
} from '@/lib/api';
import styles from './evaluaciones.module.css';

type PasoCU25 = 'SELECCION' | 'RESUMEN';

export default function EvaluarCandidatosPage() {
  // Flujo CU 25 (la sesión del consultor se inicia desde «Mi perfil» en la barra superior)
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

  const encabezadoCandidatos = (
    <thead>
      <tr>
        <th>Nombre</th>
        <th>Apellido</th>
        <th>Número Candidato</th>
        <th>Acción</th>
      </tr>
    </thead>
  );

  return (
    <div className={styles.shell}>
      <MenuPrincipal activePath="/evaluaciones" />
      <main className={styles.main}>
        <BarraSuperior pagina="Evaluar candidatos" mostrarCandidatos />
        <section className={styles.content}>
          <h1 className={styles.titulo}>Evaluar candidatos</h1>

          {paso === 'SELECCION' && (
            <>
              <div className={styles.panel}>
                <p className={styles.panelTitulo}>Filtrar candidatos</p>
                <form
                  className={styles.filtros}
                  onSubmit={(e) => {
                    e.preventDefault();
                    buscarPagina(0);
                  }}
                >
                  <label className={styles.campo}>
                    Nombre
                    <input
                      className={styles.entrada}
                      placeholder="Ingrese nombre del candidato"
                      value={filtroNombre}
                      onChange={(e) => setFiltroNombre(e.target.value)}
                    />
                  </label>
                  <label className={styles.campo}>
                    Apellido
                    <input
                      className={styles.entrada}
                      placeholder="Ingrese apellido del candidato"
                      value={filtroApellido}
                      onChange={(e) => setFiltroApellido(e.target.value)}
                    />
                  </label>
                  <label className={styles.campo}>
                    Número Candidato
                    <input
                      className={styles.entrada}
                      placeholder="Ingrese número de candidato"
                      value={filtroNro}
                      onChange={(e) => setFiltroNro(e.target.value)}
                    />
                  </label>
                  <button type="submit" className={styles.boton} disabled={cargando}>
                    Buscar
                  </button>
                </form>

                {errorFiltro && <p className={styles.errorCampo} role="alert">{errorFiltro}</p>}
              </div>

              {paginaData && (
                <div className={styles.bloque}>
                  <div className={styles.tablaWrap}>
                    <table className={styles.tabla}>
                      {encabezadoCandidatos}
                      <tbody>
                        {paginaData.contenido.length === 0 ? (
                          <tr>
                            <td colSpan={4} className={styles.vacia}>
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
                                    className={styles.botonChico}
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
                  </div>

                  {paginaData.totalPaginas > 1 && (
                    <div className={styles.paginador}>
                      <button
                        type="button"
                        aria-label="Página anterior"
                        disabled={paginaData.pagina === 0}
                        onClick={() => buscarPagina(paginaData.pagina - 1)}
                      >
                        &larr;
                      </button>
                      {Array.from({ length: paginaData.totalPaginas }, (_, idx) => (
                        <button
                          key={idx}
                          type="button"
                          className={idx === paginaData.pagina ? styles.actual : undefined}
                          onClick={() => buscarPagina(idx)}
                        >
                          {idx + 1}
                        </button>
                      ))}
                      <button
                        type="button"
                        aria-label="Página siguiente"
                        disabled={paginaData.pagina + 1 >= paginaData.totalPaginas}
                        onClick={() => buscarPagina(paginaData.pagina + 1)}
                      >
                        &rarr;
                      </button>
                    </div>
                  )}
                </div>
              )}

              <h2 className={styles.subtitulo}>Candidatos seleccionados</h2>
              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  {encabezadoCandidatos}
                  <tbody>
                    {seleccionados.length === 0 ? (
                      <tr>
                        <td colSpan={4} className={styles.vacia}>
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
                            <button type="button" className={styles.botonChico} onClick={() => quitarCandidato(c.id)}>
                              Quitar
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              <div className={styles.acciones}>
                <button
                  type="button"
                  className={styles.boton}
                  disabled={seleccionados.length === 0 || cargando}
                  onClick={handleValidarCandidatosYAbrirPuesto}
                >
                  Siguiente
                </button>
              </div>
            </>
          )}

          {paso === 'RESUMEN' && puestoValidado && (
            <>
              <div className={styles.panel}>
                <div className={styles.puesto}>
                  <div>
                    <span className={styles.etiqueta}>Puesto seleccionado</span>
                    <strong className={styles.puestoNombre}>{puestoValidado.nombre}</strong>
                    <div className={styles.puestoEmpresa}>
                      <strong>Empresa:</strong> {puestoValidado.empresa}
                    </div>
                  </div>
                  <button type="button" className={styles.botonSecundario} onClick={() => setModalPuestoAbierto(true)}>
                    Cambiar puesto
                  </button>
                </div>

                <div className={styles.parametros}>
                  <label className={styles.campo}>
                    Duración (minutos)
                    <input
                      className={styles.entrada}
                      type="number"
                      min={1}
                      value={duracionEnMinutos}
                      onChange={(e) => setDuracionEnMinutos(Number(e.target.value))}
                    />
                  </label>
                  <label className={styles.campo}>
                    Preguntas por bloque
                    <input
                      className={styles.entrada}
                      type="number"
                      min={1}
                      value={cantPreguntasPorBloque}
                      onChange={(e) => setCantPreguntasPorBloque(Number(e.target.value))}
                    />
                  </label>
                  <label className={styles.campo}>
                    Fecha de cierre (opcional)
                    <input
                      className={styles.entrada}
                      type="date"
                      value={fechaCierre}
                      onChange={(e) => setFechaCierre(e.target.value)}
                    />
                  </label>
                </div>
              </div>

              <h2 className={styles.subtitulo}>Candidatos seleccionados</h2>
              <div className={styles.tablaWrap}>
                <table className={styles.tabla}>
                  {encabezadoCandidatos}
                  <tbody>
                    {seleccionados.map((c) => (
                      <tr key={c.id}>
                        <td>{c.nombre}</td>
                        <td>{c.apellido}</td>
                        <td>{c.nroCandidato}</td>
                        <td>
                          <button
                            type="button"
                            className={styles.botonChico}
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
              </div>

              <div className={styles.accionesSeparadas}>
                <button type="button" className={styles.botonSecundario} onClick={() => setPaso('SELECCION')} disabled={cargando}>
                  Volver
                </button>
                <button type="button" className={styles.boton} onClick={handleFinalizarEvaluacion} disabled={cargando}>
                  {cargando ? 'Generando...' : 'Finalizar'}
                </button>
              </div>
            </>
          )}
        </section>
      </main>

      {modalPuestoAbierto && (
        <div className={styles.fondoModal}>
          <div className={styles.modal} role="dialog" aria-modal="true" aria-labelledby="titulo-modal-puesto">
            <button type="button" className={styles.cerrarModal} aria-label="Cerrar" onClick={() => setModalPuestoAbierto(false)}>
              &times;
            </button>
            <h2 id="titulo-modal-puesto">Seleccionar puesto</h2>
            <label className={styles.campo}>
              Puesto
              <select
                className={`${styles.entrada} ${errorSelectPuesto ? styles.entradaError : ''}`}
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
            </label>

            {errorSelectPuesto && <p className={styles.errorCampo}>{errorSelectPuesto}</p>}

            {puestoValidado && (
              <div className={styles.detallePuesto}>
                <p>
                  <strong>Empresa:</strong> {puestoValidado.empresa}
                </p>
                <p>
                  <strong>Competencias</strong>
                </p>
                <ul>
                  {puestoValidado.competencias.map((comp) => (
                    <li key={comp.idCompetencia}>
                      {comp.nombre} ({comp.ponderacionRequerida})
                    </li>
                  ))}
                </ul>
              </div>
            )}

            <div className={styles.accionesModal}>
              <button type="button" className={styles.boton} onClick={handleConfirmarPuestoModal} disabled={cargando}>
                Siguiente
              </button>
            </div>
          </div>
        </div>
      )}

      {modalErrorTitulo && (
        <div className={styles.fondoModal}>
          <div className={styles.modal} role="alertdialog" aria-modal="true" aria-labelledby="titulo-modal-error">
            <button type="button" className={styles.cerrarModal} aria-label="Cerrar" onClick={() => setModalErrorTitulo(null)}>
              &times;
            </button>
            <h2 id="titulo-modal-error">{modalErrorTitulo}</h2>
            {modalErrorItems.length > 0 && (
              <ul>
                {modalErrorItems.map((item, idx) => (
                  <li key={idx}>{item}</li>
                ))}
              </ul>
            )}
            <div className={styles.acciones}>
              <button type="button" className={styles.boton} onClick={() => setModalErrorTitulo(null)}>
                Aceptar
              </button>
            </div>
          </div>
        </div>
      )}

      {modalExportarAbierto && evaluacionCreada && (
        <div className={styles.fondoModal}>
          <div className={styles.modal} role="dialog" aria-modal="true" aria-labelledby="titulo-modal-exportar">
            <button type="button" className={styles.cerrarModal} aria-label="Cerrar" onClick={reiniciarFlujo}>
              &times;
            </button>
            <h2 id="titulo-modal-exportar">¿Desea exportar la lista de candidatos con sus clave a un archivo excel ?</h2>

            <div className={`${styles.tablaWrap} ${styles.listaClaves}`}>
              <table className={styles.tabla}>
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

            <div className={styles.accionesModal}>
              <button type="button" className={styles.botonSecundario} onClick={reiniciarFlujo}>
                No
              </button>
              <button
                type="button"
                className={styles.boton}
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
