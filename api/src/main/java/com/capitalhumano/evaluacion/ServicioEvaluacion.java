package com.capitalhumano.evaluacion;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.candidato.dao.CandidatoDao;
import com.capitalhumano.common.NegocioException;
import com.capitalhumano.cuestionario.Cuestionario;
import com.capitalhumano.cuestionario.CuestionarioRepository;
import com.capitalhumano.cuestionario.EstadoCuestionario;
import com.capitalhumano.puesto.Puesto;
import com.capitalhumano.puesto.PuestoDAO;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioEvaluacion {
    private final EvaluacionRepository evaluacionRepository;
    private final CuestionarioRepository cuestionarioRepository;
    private final PuestoDAO puestoDAO;
    private final CandidatoDao candidatoDao;
    private final ConsultorDAO consultorDAO;

    public ServicioEvaluacion(EvaluacionRepository evaluacionRepository,
                              CuestionarioRepository cuestionarioRepository,
                              PuestoDAO puestoDAO,
                              CandidatoDao candidatoDao,
                              ConsultorDAO consultorDAO) {
        this.evaluacionRepository = evaluacionRepository;
        this.cuestionarioRepository = cuestionarioRepository;
        this.puestoDAO = puestoDAO;
        this.candidatoDao = candidatoDao;
        this.consultorDAO = consultorDAO;
    }

    @Transactional
    public AccesoCuestionarioDTO evaluar(AltaEvaluacionDTO datos, Principal principal) {
        Puesto puesto = puestoDAO.findById(datos.idPuesto())
                .filter(p -> p.getFechaBaja() == null)
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "PUESTO_INEXISTENTE",
                        "No se pudo crear la evaluación porque el puesto no existe o fue dado de baja."));
        Candidato candidato = candidatoDao.buscarPorId(datos.idCandidato())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CANDIDATO_INEXISTENTE",
                        "No se pudo crear la evaluación porque el candidato seleccionado no está disponible."));
        Consultor consultor = consultorDAO.findByNombreUsuario(principal.getName())
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                        "No se pudo verificar el consultor. Iniciá sesión nuevamente desde «Mi perfil»."));

        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPuesto(puesto);
        evaluacion.setConsultor(consultor);
        evaluacion.setCodigo(datos.codigo().trim().toUpperCase());
        evaluacion.setFechaCreacion(LocalDate.now());
        evaluacion.setDuracionEnMinutos(datos.duracionEnMinutos());
        evaluacion.setCantPreguntasPorBloque(datos.cantPreguntasPorBloque());
        evaluacionRepository.save(evaluacion);

        Cuestionario cuestionario = new Cuestionario();
        cuestionario.setEvaluacion(evaluacion);
        cuestionario.setCandidato(candidato);
        cuestionario.setClaveIngreso(generarClave(evaluacion.getId(), candidato.getId()));
        cuestionario.setEstado(EstadoCuestionario.ACTIVO);
        cuestionario.setCantidadAccesos(0);
        cuestionarioRepository.save(cuestionario);
        return new AccesoCuestionarioDTO(cuestionario.getId(), cuestionario.getClaveIngreso(), cuestionario.getEstado().name());
    }

    private String generarClave(Long idEvaluacion, Long idCandidato) {
        return "EV-" + idEvaluacion + "-C" + idCandidato + "-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
