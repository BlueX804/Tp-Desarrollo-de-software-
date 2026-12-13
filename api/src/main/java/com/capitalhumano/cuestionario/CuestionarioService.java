package com.capitalhumano.cuestionario;

import com.capitalhumano.common.NegocioException;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuestionarioService {
    private final CuestionarioRepository cuestionarioRepository;

    public CuestionarioService(CuestionarioRepository cuestionarioRepository) {
        this.cuestionarioRepository = cuestionarioRepository;
    }

    @Transactional(readOnly = true)
    public CuestionarioAccesoDTO consultar(String clave) {
        Cuestionario cuestionario = buscar(clave);
        return new CuestionarioAccesoDTO(
                cuestionario.getClaveIngreso(),
                cuestionario.getEstado().name(),
                cuestionario.getEvaluacion().getDuracionEnMinutos(),
                cuestionario.getEvaluacion().getCantPreguntasPorBloque(),
                cuestionario.getCandidato().getNombre() + " " + cuestionario.getCandidato().getApellido());
    }

    @Transactional
    public CuestionarioAccesoDTO iniciar(String clave) {
        Cuestionario cuestionario = buscar(clave);
        if (cuestionario.getEstado() == EstadoCuestionario.COMPLETADO) {
            throw new NegocioException(HttpStatus.CONFLICT, "CUESTIONARIO_COMPLETADO",
                    "Este cuestionario ya fue completado. Consultá la clave con el consultor.");
        }
        cuestionario.setEstado(EstadoCuestionario.EN_PROCESO);
        cuestionario.setFechaHoraInicio(cuestionario.getFechaHoraInicio() == null
                ? LocalDateTime.now() : cuestionario.getFechaHoraInicio());
        cuestionario.setUltimoIngreso(LocalDateTime.now());
        cuestionario.setCantidadAccesos(cuestionario.getCantidadAccesos() + 1);
        cuestionarioRepository.save(cuestionario);
        return consultar(clave);
    }

    @Transactional
    public CuestionarioAccesoDTO completar(String clave, CompletarCuestionarioDTO datos) {
        Cuestionario cuestionario = buscar(clave);
        if (datos.puntajeTotal() == null || datos.puntajeTotal() < 0 || datos.puntajeTotal() > 10) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS",
                    "No se pudo completar el cuestionario. Indicá un puntaje válido entre 0 y 10.");
        }
        cuestionario.setPuntajeTotal(datos.puntajeTotal());
        cuestionario.setEstado(EstadoCuestionario.COMPLETADO);
        cuestionario.setFechaHoraFin(LocalDateTime.now());
        cuestionario.setUltimoIngreso(LocalDateTime.now());
        cuestionarioRepository.save(cuestionario);
        return consultar(clave);
    }

    private Cuestionario buscar(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "CLAVE_INVALIDA",
                    "Ingresá la clave de cuestionario completa para continuar.");
        }
        return cuestionarioRepository.findByClaveIngreso(clave.trim())
                .orElseThrow(() -> new NegocioException(HttpStatus.NOT_FOUND, "CUESTIONARIO_INEXISTENTE",
                        "No se encontró un cuestionario con esa clave. Revisá la clave y volvé a intentar."));
    }
}
