package com.capitalhumano.evaluacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.common.NegocioException;
import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.cuestionario.Cuestionario;
import com.capitalhumano.cuestionario.CuestionarioDao;
import com.capitalhumano.cuestionario.EstadoCuestionario;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.puesto.CompetenciaPuesto;
import com.capitalhumano.puesto.Empresa;
import com.capitalhumano.puesto.Puesto;

@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {

    @Mock
    private CandidatoDao candidatoDAO;

    @Mock
    private EvaluacionDao evaluacionDAO;

    @Mock
    private CuestionarioDao cuestionarioDAO;

    @Mock
    private ConsultorDAO consultorDAO;

    @InjectMocks
    private EvaluacionService evaluacionService;

    @Test
    void crearEvaluacion_exitosa_creaCuestionariosActivosConClaveDe8Caracteres() {
        Empresa empresa = new Empresa();
        empresa.setNombre("TechCorp");

        Factor factor = new Factor();
        factor.setId(10L);
        factor.setNombre("Comunicación");

        Competencia comp = new Competencia();
        comp.setId(5L);
        comp.setNombre("Liderazgo");
        comp.getFactores().add(factor);

        Puesto puesto = new Puesto();
        puesto.setId(1L);
        puesto.setNombre("Desarrollador Backend Java");
        puesto.setEmpresa(empresa);

        CompetenciaPuesto cp = new CompetenciaPuesto();
        cp.setPuesto(puesto);
        cp.setCompetencia(comp);
        puesto.getCompetencias().add(cp);

        Candidato candidato = new Candidato();
        candidato.setId(1L);
        candidato.setNombre("Lucía");
        candidato.setApellido("Gómez");
        candidato.setTipoDocumento(TipoDocumento.DNI);
        candidato.setNroDocumento("38111222");
        candidato.setNroCandidato(1001L);

        Consultor consultor = new Consultor();
        consultor.setNombreUsuario("admin");

        when(cuestionarioDAO.buscarActivosOEnProcesoPorCandidatos(List.of(1L))).thenReturn(List.of());
        when(evaluacionDAO.buscarPuestoConCompetencias(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionDAO.listarPreguntasActivasPorFactor(10L)).thenReturn(List.of(new Pregunta(), new Pregunta()));
        when(consultorDAO.findByNombreUsuario("admin")).thenReturn(Optional.of(consultor));
        when(candidatoDAO.buscarPorIds(List.of(1L))).thenReturn(List.of(candidato));
        when(cuestionarioDAO.existeClaveIngreso(any())).thenReturn(false);
        when(evaluacionDAO.existeCodigo(any())).thenReturn(false);
        when(evaluacionDAO.guardar(any(Evaluacion.class))).thenAnswer(inv -> {
            Evaluacion ev = inv.getArgument(0);
            ev.setId(99L);
            return ev;
        });

        CrearEvaluacionDTO dto = new CrearEvaluacionDTO(1L, List.of(1L), 30, 5, LocalDate.now().plusDays(7));
        EvaluacionCreadaDTO resultado = evaluacionService.crearEvaluacion(dto, "admin");

        assertEquals(99L, resultado.idEvaluacion());
        assertTrue(resultado.codigoEvaluacion().startsWith("EV-"));
        assertEquals(1, resultado.candidatos().size());
        assertEquals(8, resultado.candidatos().get(0).claveIngreso().length());
        verify(evaluacionDAO).guardar(any(Evaluacion.class));
    }

    @Test
    void crearEvaluacion_candidatoConCuestionarioActivo_lanzaExcepcion() {
        Candidato candidato = new Candidato();
        candidato.setId(1L);
        candidato.setNombre("Lucía");
        candidato.setApellido("Gómez");

        Cuestionario cuestionarioActivo = new Cuestionario();
        cuestionarioActivo.setCandidato(candidato);
        cuestionarioActivo.setEstado(EstadoCuestionario.ACTIVO);

        when(cuestionarioDAO.buscarActivosOEnProcesoPorCandidatos(List.of(1L)))
                .thenReturn(List.of(cuestionarioActivo));

        CrearEvaluacionDTO dto = new CrearEvaluacionDTO(1L, List.of(1L), 30, 5, LocalDate.now().plusDays(7));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> evaluacionService.crearEvaluacion(dto, "admin"));
        assertEquals("CANDIDATOS_CON_CUESTIONARIO_ACTIVO", ex.getCodigo());
    }

    @Test
    void exportarClavesExcel_generaArchivoConNombreYContenidoValido() {
        Puesto puesto = new Puesto();
        puesto.setNombre("Backend Java");

        Candidato cand = new Candidato();
        cand.setApellido("Gómez");
        cand.setNombre("Lucía");
        cand.setTipoDocumento(TipoDocumento.DNI);
        cand.setNroDocumento("38111222");
        cand.setNroCandidato(1001L);

        Cuestionario c = new Cuestionario();
        c.setCandidato(cand);
        c.setClaveIngreso("ABCD1234");
        c.setEstado(EstadoCuestionario.ACTIVO);

        Evaluacion ev = new Evaluacion();
        ev.setId(1L);
        ev.setPuesto(puesto);
        ev.getCuestionarios().add(c);

        when(evaluacionDAO.buscarPorId(1L)).thenReturn(Optional.of(ev));

        EvaluacionService.ArchivoExportado archivo = evaluacionService.exportarClavesExcel(1L);

        assertTrue(archivo.nombreArchivo().endsWith("-Backend_Java.xls"));
        String contenido = new String(archivo.contenido(), StandardCharsets.UTF_8);
        assertTrue(contenido.contains("ABCD1234"));
        assertTrue(contenido.contains("38111222"));
    }
}