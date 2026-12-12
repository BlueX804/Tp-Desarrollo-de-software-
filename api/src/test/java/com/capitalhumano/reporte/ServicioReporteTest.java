package com.capitalhumano.reporte;

import com.capitalhumano.common.NegocioException;
import com.capitalhumano.reporte.dto.PaginaDTO;
import com.capitalhumano.reporte.dao.CuestionarioResultado;
import com.capitalhumano.reporte.dao.OrdenMeritoDao;
import com.capitalhumano.reporte.dao.PuestoInfo;
import com.capitalhumano.reporte.dto.CandidatoResultadoDTO;
import com.capitalhumano.reporte.dto.EvaluacionOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.PuestoOrdenMeritoDTO;
import com.capitalhumano.reporte.dto.ReporteOrdenMeritoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentCaptor.forClass;

@ExtendWith(MockitoExtension.class)
@DisplayName("CU 28 - ServicioReporte (orden de mérito)")
class ServicioReporteTest {

    private static final Long ID_PUESTO = 8L;
    private static final PuestoInfo PUESTO = new PuestoInfo(ID_PUESTO, "P8", "Puesto 8", "Empresa 1");
    private static final Map<Long, Double> APRUEBA = Map.of(1L, 9.0, 2L, 9.0);

    @Mock
    private OrdenMeritoDao dao;
    private ServicioReporte servicio;

    @BeforeEach
    void preparar() {
        Clock reloj = Clock.fixed(Instant.parse("2026-06-05T19:31:00Z"), ZoneOffset.UTC);
        servicio = new ServicioReporte(dao, new CumpleMinimosPorCompetencia(), reloj);
    }

    private static EvaluacionOrdenMeritoDTO evaluacion(long id, long candidatos, long completadas) {
        return new EvaluacionOrdenMeritoDTO(id, "E" + id, LocalDate.of(2026, 10, 1), candidatos, completadas);
    }

    private static CuestionarioResultado cuestionario(long id, String estado, Double total, String fin,
                                                      String apellido, Map<Long, Double> puntajes) {
        return new CuestionarioResultado(id, estado, total, LocalDateTime.parse("2026-10-01T09:00:00"),
                fin == null ? null : LocalDateTime.parse(fin), 2, "Nombre" + id, apellido, "DNI", "1" + id,
                9000000L + id, puntajes);
    }

    private static List<String> apellidos(List<CandidatoResultadoDTO> lista) {
        return lista.stream().map(CandidatoResultadoDTO::apellido).toList();
    }

    // ---------- grilla ----------

    @Test
    @DisplayName("Buscar sin ningún parámetro lanza NegocioException y no consulta")
    void buscarSinParametros() {
        FiltroPuestoOrdenMerito vacio = new FiltroPuestoOrdenMerito(null, null, "   ");

        NegocioException ex = assertThrows(NegocioException.class,
                () -> servicio.listarPuestos(vacio, 0, 10));

        assertEquals("Ingrese al menos un parámetro de búsqueda.", ex.getMessage());
        verifyNoInteractions(dao);
    }

    @Test
    @DisplayName("Buscar con filtro nulo también se rechaza")
    void buscarConFiltroNulo() {
        assertThrows(NegocioException.class, () -> servicio.listarPuestos(null, 0, 10));
    }

    @Test
    @DisplayName("Normaliza el código y limita página y tamaño antes de consultar")
    void buscarNormalizaParametros() {
        PaginaDTO<PuestoOrdenMeritoDTO> pagina = PaginaDTO.de(List.of(), 0, 100, 0);
        when(dao.buscarPuestos(any(), anyInt(), anyInt())).thenReturn(pagina);

        servicio.listarPuestos(new FiltroPuestoOrdenMerito(null, null, " om "), -5, 5000);

        var filtro = forClass(FiltroPuestoOrdenMerito.class);
        verify(dao).buscarPuestos(filtro.capture(), org.mockito.ArgumentMatchers.eq(0),
                org.mockito.ArgumentMatchers.eq(100));
        assertEquals("om", filtro.getValue().codigo());
    }

    @Test
    @DisplayName("Un tamaño de página menor a 1 se corrige a 1")
    void tamanioMinimo() {
        when(dao.buscarPuestos(any(), anyInt(), anyInt())).thenReturn(PaginaDTO.de(List.of(), 3, 1, 0));

        servicio.listarPuestos(new FiltroPuestoOrdenMerito(1L, null, null), 3, 0);

        verify(dao).buscarPuestos(any(), org.mockito.ArgumentMatchers.eq(3), org.mockito.ArgumentMatchers.eq(1));
    }

    @Test
    @DisplayName("Las opciones de filtro salen del DAO")
    void opcionesDeFiltro() {
        servicio.obtenerOpcionesDeFiltro();

        verify(dao).obtenerOpcionesDeFiltro();
    }

    // ---------- evaluaciones del puesto ----------

    @Test
    @DisplayName("Un puesto inexistente lanza NegocioException")
    void puestoInexistente() {
        when(dao.buscarPuesto(99L)).thenReturn(Optional.empty());

        assertThrows(NegocioException.class, () -> servicio.listarEvaluacionesParaOrdenMerito(99L));
    }

    @Test
    @DisplayName("Un puesto sin evaluaciones lanza NegocioException con su nombre")
    void puestoSinEvaluaciones() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of());

        NegocioException ex = assertThrows(NegocioException.class,
                () -> servicio.listarEvaluacionesParaOrdenMerito(ID_PUESTO));

        assertEquals("El puesto Puesto 8 no tiene evaluaciones asignadas.", ex.getMessage());
    }

    @Test
    @DisplayName("Si ninguna evaluación fue completada lanza NegocioException")
    void ningunaCompletada() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 20, 0)));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> servicio.listarEvaluacionesParaOrdenMerito(ID_PUESTO));

        assertEquals("No se ha completado ninguna evaluación para el puesto Puesto 8.", ex.getMessage());
    }

    @Test
    @DisplayName("Con al menos una evaluación completada devuelve todas las evaluaciones del puesto")
    void listaEvaluaciones() {
        List<EvaluacionOrdenMeritoDTO> evaluaciones = List.of(evaluacion(1, 10, 8), evaluacion(2, 10, 0));
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(evaluaciones);

        assertEquals(evaluaciones, servicio.listarEvaluacionesParaOrdenMerito(ID_PUESTO));
    }

    // ---------- generación del reporte ----------

    @Test
    @DisplayName("Una evaluación que no es del puesto lanza NegocioException")
    void evaluacionAjena() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 10, 8)));

        assertThrows(NegocioException.class, () -> servicio.generarOrdenMerito(ID_PUESTO, 77L, "ADMIN"));
    }

    @Test
    @DisplayName("Una evaluación sin cuestionarios completados lanza NegocioException")
    void evaluacionSinCompletadas() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 10, 8), evaluacion(2, 10, 0)));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> servicio.generarOrdenMerito(ID_PUESTO, 2L, "ADMIN"));

        assertEquals("La evaluación seleccionada no tiene cuestionarios completados.", ex.getMessage());
    }

    @Test
    @DisplayName("Generar para todas las evaluaciones clasifica y ordena a los candidatos")
    void generaOrdenDeMerito() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 10, 6)));
        when(dao.buscarMinimosRequeridos(ID_PUESTO)).thenReturn(Map.of(1L, 5, 2L, 6));
        when(dao.buscarCuestionarios(ID_PUESTO, null)).thenReturn(List.of(
                cuestionario(1, "COMPLETADO", 9.0, "2026-10-01T10:00:00", "Zeta", APRUEBA),
                cuestionario(2, "COMPLETADO", 9.0, "2026-10-01T09:30:00", "Alfa", APRUEBA),
                cuestionario(3, "COMPLETADO", 5.5, "2026-10-01T11:00:00", "Beta", Map.of(1L, 5.0, 2L, 6.0)),
                cuestionario(4, "COMPLETADO", 6.5, "2026-10-01T11:00:00", "Gama", Map.of(1L, 4.0, 2L, 9.0)),
                cuestionario(5, "COMPLETADO", 7.0, "2026-10-01T11:00:00", "Delta", Map.of(1L, 9.0)),
                cuestionario(6, "COMPLETADO", null, "2026-10-01T11:00:00", "Eps", Map.of()),
                cuestionario(7, "INCOMPLETO", null, null, "Omega", Map.of()),
                cuestionario(8, "EN_PROCESO", null, null, "Pi", Map.of()),
                cuestionario(9, "ACTIVO", null, null, "Rho", Map.of()),
                cuestionario(10, "SIN_CONTESTAR", null, null, "Tau", Map.of())));

        ReporteOrdenMeritoDTO reporte = servicio.generarOrdenMerito(ID_PUESTO, null, "ADMIN");

        // mayor puntaje primero; el empate se resuelve por quien terminó antes; igualar el mínimo alcanza
        assertEquals(List.of("Alfa", "Zeta", "Beta"), apellidos(reporte.candidatosDentroDeOrden()));
        // completaron pero no llegan: se ordenan por puntaje y el que no tiene puntaje queda último
        assertEquals(List.of("Delta", "Gama", "Eps"), apellidos(reporte.candidatosFueraDeOrden()));
        assertEquals(List.of("Omega"), apellidos(reporte.candidatosIncompletos()));
        assertEquals(List.of("Pi"), apellidos(reporte.candidatosEnProceso()));
        assertEquals(List.of("Rho"), apellidos(reporte.candidatosActivos()));
        assertEquals(List.of("Tau"), apellidos(reporte.candidatosSinContestar()));
    }

    @Test
    @DisplayName("La cabecera trae empresa, puesto, quién emitió y la fecha de emisión")
    void cabeceraDelReporte() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 10, 8)));
        when(dao.buscarMinimosRequeridos(ID_PUESTO)).thenReturn(Map.of());
        when(dao.buscarCuestionarios(ID_PUESTO, 1L)).thenReturn(List.of());

        ReporteOrdenMeritoDTO reporte = servicio.generarOrdenMerito(ID_PUESTO, 1L, "ADMIN");

        assertEquals("Empresa 1", reporte.nombreEmpresa());
        assertEquals("Puesto 8", reporte.nombrePuesto());
        assertEquals("P8", reporte.codigoPuesto());
        assertEquals("ADMIN", reporte.emitidoPor());
        assertEquals(LocalDateTime.of(2026, 6, 5, 19, 31), reporte.fechaEmision());
    }

    @Test
    @DisplayName("Si el puesto no exige competencias, todos los que completaron entran en el orden")
    void puestoSinMinimos() {
        when(dao.buscarPuesto(ID_PUESTO)).thenReturn(Optional.of(PUESTO));
        when(dao.buscarEvaluaciones(ID_PUESTO)).thenReturn(List.of(evaluacion(1, 2, 2)));
        when(dao.buscarMinimosRequeridos(ID_PUESTO)).thenReturn(Map.of());
        when(dao.buscarCuestionarios(ID_PUESTO, null)).thenReturn(List.of(
                cuestionario(1, "COMPLETADO", 3.0, "2026-10-01T10:00:00", "Uno", Map.of()),
                cuestionario(2, "COMPLETADO", 4.0, "2026-10-01T10:00:00", "Dos", Map.of())));

        ReporteOrdenMeritoDTO reporte = servicio.generarOrdenMerito(ID_PUESTO, null, "ADMIN");

        assertEquals(List.of("Dos", "Uno"), apellidos(reporte.candidatosDentroDeOrden()));
        assertEquals(0, reporte.candidatosFueraDeOrden().size());
    }
}
