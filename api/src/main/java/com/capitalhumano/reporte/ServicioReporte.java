package com.capitalhumano.reporte;

import com.capitalhumano.common.NegocioException;
import com.capitalhumano.reporte.dao.CuestionarioResultado;
import com.capitalhumano.reporte.dao.OrdenMeritoDao;
import com.capitalhumano.reporte.dao.PuestoInfo;
import com.capitalhumano.reporte.dto.CandidatoResultadoDTO;
import com.capitalhumano.reporte.dto.EvaluacionOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.FiltrosOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.PaginaDTO;
import com.capitalhumano.reporte.dto.PuestoOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.ReporteOrdenMeritoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * CU 28 — Emitir orden de mérito (clase {@code ServicioReporte} del diagrama de clases).
 * No conoce HTTP ni JPA: trabaja con {@link OrdenMeritoDao} y lanza {@link NegocioException}.
 */
@Service
@Transactional(readOnly = true)
public class ServicioReporte {

    static final int TAMANIO_PAGINA_MAXIMO = 100;

    static final String COMPLETADO = "COMPLETADO";
    static final String INCOMPLETO = "INCOMPLETO";
    static final String EN_PROCESO = "EN_PROCESO";
    static final String ACTIVO = "ACTIVO";
    static final String SIN_CONTESTAR = "SIN_CONTESTAR";

    /** Mayor puntaje primero; ante empate, quien terminó antes; luego apellido y nombre. */
    private static int compararPorMerito(CuestionarioResultado primero, CuestionarioResultado segundo) {
        Double puntajePrimero = primero.puntajeTotal();
        Double puntajeSegundo = segundo.puntajeTotal();
        int porPuntaje;
        if (puntajePrimero == null && puntajeSegundo == null) {
            porPuntaje = 0;
        } else if (puntajePrimero == null) {
            porPuntaje = 1;
        } else if (puntajeSegundo == null) {
            porPuntaje = -1;
        } else {
            porPuntaje = Double.compare(puntajeSegundo.doubleValue(), puntajePrimero.doubleValue());
        }
        if (porPuntaje != 0) {
            return porPuntaje;
        }
        LocalDateTime finPrimero = primero.fechaFin();
        LocalDateTime finSegundo = segundo.fechaFin();
        int porFecha;
        if (finPrimero == null && finSegundo == null) {
            porFecha = 0;
        } else if (finPrimero == null) {
            porFecha = 1;
        } else if (finSegundo == null) {
            porFecha = -1;
        } else {
            porFecha = finPrimero.compareTo(finSegundo);
        }
        if (porFecha != 0) {
            return porFecha;
        }
        int porApellido = String.valueOf(primero.apellido()).compareToIgnoreCase(String.valueOf(segundo.apellido()));
        if (porApellido != 0) {
            return porApellido;
        }
        return String.valueOf(primero.nombre()).compareToIgnoreCase(String.valueOf(segundo.nombre()));
    }

    private static int compararPorApellido(CuestionarioResultado primero, CuestionarioResultado segundo) {
        int porApellido = String.valueOf(primero.apellido()).compareToIgnoreCase(String.valueOf(segundo.apellido()));
        if (porApellido != 0) {
            return porApellido;
        }
        return String.valueOf(primero.nombre()).compareToIgnoreCase(String.valueOf(segundo.nombre()));
    }

    private final OrdenMeritoDao dao;
    private final CriterioMerito criterio;
    private final Clock reloj;

    @Autowired
    public ServicioReporte(OrdenMeritoDao dao, CriterioMerito criterio) {
        this(dao, criterio, Clock.systemDefaultZone());
    }

    /** Permite fijar la hora en los tests. */
    ServicioReporte(OrdenMeritoDao dao, CriterioMerito criterio, Clock reloj) {
        this.dao = dao;
        this.criterio = criterio;
        this.reloj = reloj;
    }

    /** Opciones de los dropdowns Empresa y Puesto. */
    public FiltrosOrdenMeritoDTO obtenerOpcionesDeFiltro() {
        return dao.obtenerOpcionesDeFiltro();
    }

    /**
     * Grilla de puestos del CU 28.
     *
     * @param pagina  número de página, base 0
     * @param tamanio filas por página (se limita a {@value #TAMANIO_PAGINA_MAXIMO})
     */
    public PaginaDTO<PuestoOrdenMeritoDTO> listarPuestos(FiltroPuestoOrdenMerito filtro, int pagina, int tamanio) {
        if (filtro == null || filtro.estaVacio()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "FILTRO_VACIO",
                    "Ingrese al menos un parámetro de búsqueda.");
        }
        int paginaSegura = Math.max(pagina, 0);
        int tamanioSeguro = Math.min(Math.max(tamanio, 1), TAMANIO_PAGINA_MAXIMO);
        return dao.buscarPuestos(filtro.normalizado(), paginaSegura, tamanioSeguro);
    }

    /**
     * Evaluaciones entre las que el consultor elige para emitir el orden de mérito.
     *
     */
    public List<EvaluacionOrdenMeritoDTO> listarEvaluacionesParaOrdenMerito(Long idPuesto) {
        PuestoInfo puesto = buscarPuestoObligatorio(idPuesto);
        List<EvaluacionOrdenMeritoDTO> evaluaciones = dao.buscarEvaluaciones(idPuesto);
        validarQueHayaEvaluacionesCompletadas(puesto, evaluaciones);
        return evaluaciones;
    }

    /**
     * Genera el orden de mérito.
     *
     * @param idEvaluacion evaluación elegida, o {@code null} para "Todas"
     * @param emitidoPor   usuario que emite el reporte
     */
    public ReporteOrdenMeritoDTO generarOrdenMerito(Long idPuesto, Long idEvaluacion, String emitidoPor) {
        PuestoInfo puesto = buscarPuestoObligatorio(idPuesto);
        List<EvaluacionOrdenMeritoDTO> evaluaciones = dao.buscarEvaluaciones(idPuesto);
        validarQueHayaEvaluacionesCompletadas(puesto, evaluaciones);

        if (idEvaluacion != null) {
            EvaluacionOrdenMeritoDTO elegida = evaluaciones.stream()
                    .filter(e -> e.id().equals(idEvaluacion))
                    .findFirst()
                    .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "EVALUACION_INEXISTENTE",
                            "La evaluación seleccionada no pertenece al puesto " + puesto.nombre() + "."));
            if (elegida.evaluacionesCompletadas() == 0) {
                throw new NegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "SIN_EVALUACIONES_COMPLETADAS",
                        "La evaluación seleccionada no tiene cuestionarios completados.");
            }
        }

        Map<Long, Integer> minimos = dao.buscarMinimosRequeridos(idPuesto);
        List<CuestionarioResultado> cuestionarios = dao.buscarCuestionarios(idPuesto, idEvaluacion);

        Predicate<CuestionarioResultado> completado = c -> COMPLETADO.equals(c.estado());
        Predicate<CuestionarioResultado> entraEnOrden = c -> criterio.cumple(c, minimos);

        return new ReporteOrdenMeritoDTO(
                puesto.id(), puesto.codigo(), puesto.nombreEmpresa(), puesto.nombre(),
                emitidoPor, LocalDateTime.now(reloj),
                convertir(cuestionarios, completado.and(entraEnOrden), ServicioReporte::compararPorMerito),
                convertir(cuestionarios, completado.and(entraEnOrden.negate()), ServicioReporte::compararPorMerito),
                convertir(cuestionarios, conEstado(ACTIVO), ServicioReporte::compararPorApellido),
                convertir(cuestionarios, conEstado(EN_PROCESO), ServicioReporte::compararPorApellido),
                convertir(cuestionarios, conEstado(INCOMPLETO), ServicioReporte::compararPorApellido),
                convertir(cuestionarios, conEstado(SIN_CONTESTAR), ServicioReporte::compararPorApellido));
    }

    // ---------- privados ----------

    private PuestoInfo buscarPuestoObligatorio(Long idPuesto) {
        return dao.buscarPuesto(idPuesto)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PUESTO_INEXISTENTE",
                        "El puesto seleccionado no existe."));
    }

    private void validarQueHayaEvaluacionesCompletadas(PuestoInfo puesto, List<EvaluacionOrdenMeritoDTO> evaluaciones) {
        if (evaluaciones.isEmpty()) {
            throw new NegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "PUESTO_SIN_EVALUACIONES",
                    "El puesto " + puesto.nombre() + " no tiene evaluaciones asignadas.");
        }
        long completadas = evaluaciones.stream().mapToLong(EvaluacionOrdenMeritoDTO::evaluacionesCompletadas).sum();
        if (completadas == 0) {
            throw new NegocioException(HttpStatus.UNPROCESSABLE_CONTENT, "SIN_EVALUACIONES_COMPLETADAS",
                    "No se ha completado ninguna evaluación para el puesto " + puesto.nombre() + ".");
        }
    }

    private static Predicate<CuestionarioResultado> conEstado(String estado) {
        return c -> estado.equals(c.estado());
    }

    private static List<CandidatoResultadoDTO> convertir(List<CuestionarioResultado> origen,
                                                         Predicate<CuestionarioResultado> filtro,
                                                         Comparator<CuestionarioResultado> orden) {
        return origen.stream()
                .filter(filtro)
                .sorted(orden)
                .map(ServicioReporte::aDto)
                .toList();
    }

    private static CandidatoResultadoDTO aDto(CuestionarioResultado c) {
        return new CandidatoResultadoDTO(c.nombre(), c.apellido(), c.tipoDocumento(), c.nroDocumento(),
                String.valueOf(c.nroCandidato()), c.estado(), c.puntajeTotal(),
                c.fechaInicio(), c.fechaFin(), c.cantidadAccesos());
    }
}
