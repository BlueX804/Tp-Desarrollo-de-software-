package com.capitalhumano.evaluacion;

import java.time.LocalDate;
import java.util.List;
import com.capitalhumano.common.TipoDocumento;

public record EvaluacionCreadaDTO(
        Long idEvaluacion,
        String codigoEvaluacion,
        String puesto,
        String empresa,
        LocalDate fechaCreacion,
        Integer duracionEnMinutos,
        Integer cantPreguntasPorBloque,
        List<CandidatoClaveDTO> candidatos
) {
    public record CandidatoClaveDTO(
            Long idCuestionario,
            Long idCandidato,
            Long nroCandidato,
            TipoDocumento tipoDocumento,
            String nroDocumento,
            String nombre,
            String apellido,
            String claveIngreso
    ) {}
}