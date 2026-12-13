package com.capitalhumano.evaluacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.candidato.dao.CandidatoDao;
import com.capitalhumano.cuestionario.Cuestionario;
import com.capitalhumano.cuestionario.CuestionarioRepository;
import com.capitalhumano.puesto.Puesto;
import com.capitalhumano.puesto.PuestoDAO;
import java.security.Principal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicioEvaluacionTest {
    @Mock private EvaluacionRepository evaluacionRepository;
    @Mock private CuestionarioRepository cuestionarioRepository;
    @Mock private PuestoDAO puestoDAO;
    @Mock private CandidatoDao candidatoDao;
    @Mock private ConsultorDAO consultorDAO;
    @InjectMocks private ServicioEvaluacion servicio;

    @Test
    void creaEvaluacionYCreaClave() {
        Puesto puesto = new Puesto();
        puesto.setId(1L);
        Candidato candidato = new Candidato();
        candidato.setId(2L);
        Consultor consultor = new Consultor();
        consultor.setNombreUsuario("ADMIN");

        when(puestoDAO.findById(1L)).thenReturn(Optional.of(puesto));
        when(candidatoDao.buscarPorId(2L)).thenReturn(Optional.of(candidato));
        when(consultorDAO.findByNombreUsuario("ADMIN")).thenReturn(Optional.of(consultor));
        when(evaluacionRepository.save(any(Evaluacion.class))).thenAnswer(invocacion -> {
            Evaluacion evaluacion = invocacion.getArgument(0);
            evaluacion.setId(3L);
            return evaluacion;
        });
        when(cuestionarioRepository.save(any(Cuestionario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
        Principal principal = () -> "ADMIN";

        AccesoCuestionarioDTO respuesta = servicio.evaluar(
                new AltaEvaluacionDTO(1L, 2L, "eval-demo", 60, 10), principal);

        assertThat(respuesta.claveIngreso()).startsWith("EV-3-C2-");
    }
}
