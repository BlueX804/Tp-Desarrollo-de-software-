package com.capitalhumano.cuestionario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.evaluacion.Candidato;
import com.capitalhumano.evaluacion.Evaluacion;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CuestionarioServiceTest {
    @Mock private CuestionarioRepository cuestionarioRepository;
    @InjectMocks private CuestionarioService servicio;

    @Test
    void iniciaYCompletaCuestionario() {
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setDuracionEnMinutos(60);
        evaluacion.setCantPreguntasPorBloque(10);
        Candidato candidato = new Candidato();
        candidato.setNombre("Ana");
        candidato.setApellido("Paz");
        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setClaveIngreso("EV-TEST");
        cuestionario.setEstado(EstadoCuestionario.ACTIVO);
        cuestionario.setCantidadAccesos(0);
        cuestionario.setEvaluacion(evaluacion);
        cuestionario.setCandidato(candidato);
        when(cuestionarioRepository.findByClaveIngreso("EV-TEST")).thenReturn(Optional.of(cuestionario));
        when(cuestionarioRepository.save(any(Cuestionario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        CuestionarioAccesoDTO iniciado = servicio.iniciar("EV-TEST");
        CuestionarioAccesoDTO completado = servicio.completar("EV-TEST", new CompletarCuestionarioDTO(8.5));

        assertThat(iniciado.estado()).isEqualTo("EN_PROCESO");
        assertThat(completado.estado()).isEqualTo("COMPLETADO");
        verify(cuestionarioRepository, org.mockito.Mockito.times(2)).save(any(Cuestionario.class));
    }
}
