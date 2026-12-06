package com.capitalhumano.cuestionario;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.capitalhumano.catalogo.Competencia;
import com.capitalhumano.catalogo.Factor;
import com.capitalhumano.common.NegocioException;
import com.capitalhumano.common.TipoDocumento;
import com.capitalhumano.evaluacion.Candidato;
import com.capitalhumano.evaluacion.Evaluacion;
import com.capitalhumano.evaluacion.EvaluacionDao;
import com.capitalhumano.pregunta.Opcion;
import com.capitalhumano.pregunta.Pregunta;
import com.capitalhumano.pregunta.TipoPregunta;
import com.capitalhumano.puesto.Empresa;
import com.capitalhumano.puesto.Puesto;

@ExtendWith(MockitoExtension.class)
class CuestionarioServiceTest {

    @Mock
    private CuestionarioDao cuestionarioDao;

    @Mock
    private EvaluacionDao evaluacionDao;

    @InjectMocks
    private CuestionarioService cuestionarioService;

    @Test
    void ingresarCuestionario_credencialesValidas_incrementaAccesosYDevuelveInstrucciones() {
        Empresa empresa = new Empresa();
        empresa.setNombre("TechCorp");
        Puesto puesto = new Puesto();
        puesto.setNombre("Desarrollador");
        puesto.setEmpresa(empresa);

        Evaluacion ev = new Evaluacion();
        ev.setPuesto(puesto);
        ev.setDuracionEnMinutos(30);
        ev.setFechaCierre(LocalDate.now().plusDays(5));

        Candidato cand = new Candidato();
        cand.setNombre("Lucía");
        cand.setApellido("Gómez");

        Cuestionario c = new Cuestionario();
        c.setId(1L);
        c.setCandidato(cand);
        c.setEvaluacion(ev);
        c.setEstado(EstadoCuestionario.ACTIVO);
        c.setCantidadAccesos(0);

        when(cuestionarioDao.buscarPorCredenciales(TipoDocumento.DNI, "38111222", "TERXDBLA"))
                .thenReturn(Optional.of(c));

        EstadoIngresoCuestionarioDTO res = cuestionarioService.ingresarCuestionario(
                new IngresoCuestionarioDTO(TipoDocumento.DNI, "38111222", "terxdbla"));

        assertEquals(1L, res.idCuestionario());
        assertEquals(EstadoCuestionario.ACTIVO, res.estado());
        assertEquals(1, c.getCantidadAccesos());
        verify(cuestionarioDao).guardar(c);
    }

    @Test
    void ingresarCuestionario_superaMaximoAccesos_pasaAIncompleto() {
        Cuestionario c = new Cuestionario();
        c.setEstado(EstadoCuestionario.ACTIVO);
        c.setCantidadAccesos(5);

        when(cuestionarioDao.buscarPorCredenciales(TipoDocumento.DNI, "38111222", "TERXDBLA"))
                .thenReturn(Optional.of(c));

        NegocioException ex = assertThrows(NegocioException.class, () ->
                cuestionarioService.ingresarCuestionario(
                        new IngresoCuestionarioDTO(TipoDocumento.DNI, "38111222", "TERXDBLA")));

        assertEquals("MAXIMO_ACCESOS_SUPERADO", ex.getCodigo());
        assertEquals(EstadoCuestionario.INCOMPLETO, c.getEstado());
        verify(cuestionarioDao).guardar(c);
    }

    @Test
    void responderBloque_ultimoBloque_calculaPuntajeYCompletaCuestionario() {
        Competencia comp = new Competencia();
        comp.setId(1L);
        comp.setNombre("Liderazgo");

        Factor factor = new Factor();
        factor.setId(10L);
        factor.setNombre("Comunicación");
        factor.setCompetencia(comp);

        Pregunta p1 = new Pregunta();
        p1.setFactor(factor);
        p1.setTipo(TipoPregunta.OPCION_SIMPLE);

        Opcion op1 = new Opcion();
        op1.setPonderacion(8);

        ItemOpcion io1 = new ItemOpcion();
        io1.setId(100L);
        io1.setOpcion(op1);

        ItemPregunta ip1 = new ItemPregunta();
        ip1.setId(10L);
        ip1.setOrdenVisualizacion(1);
        ip1.setPregunta(p1);
        ip1.getItemsOpcion().add(io1);

        Bloque bloque = new Bloque();
        bloque.setNroBloque(1);
        bloque.getItemsPregunta().add(ip1);

        Evaluacion ev = new Evaluacion();
        ev.setDuracionEnMinutos(30);

        Cuestionario c = new Cuestionario();
        c.setId(1L);
        c.setEstado(EstadoCuestionario.EN_PROCESO);
        c.setFechaHoraInicio(LocalDateTime.now().minusMinutes(5));
        c.setEvaluacion(ev);
        c.getBloques().add(bloque);

        when(cuestionarioDao.buscarPorId(1L)).thenReturn(Optional.of(c));
        when(cuestionarioDao.guardar(any(Cuestionario.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponderBloqueDTO dto = new ResponderBloqueDTO(List.of(new RespuestaOpcionDTO(10L, List.of(100L))));
        Object respuesta = cuestionarioService.responderBloque(1L, 1, dto);

        assertInstanceOf(ResultadoCuestionarioDTO.class, respuesta);
        ResultadoCuestionarioDTO resultado = (ResultadoCuestionarioDTO) respuesta;
        assertEquals(EstadoCuestionario.COMPLETADO, resultado.estado());
        assertEquals(4.0, resultado.puntajeTotal());
    }
}