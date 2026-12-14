package com.capitalhumano.cuestionario;

import java.time.LocalDateTime;
import java.util.List;

public record ResultadoCuestionarioDTO(
        Long idCuestionario,
        EstadoCuestionario estado,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        Double puntajeTotal,
        List<ResultadoCompetenciaDTO> competencias
) {
    public record ResultadoCompetenciaDTO(
            String competencia,
            Double puntaje,
            List<ResultadoFactorDTO> factores
    ) {}

    public record ResultadoFactorDTO(
            String factor,
            Double puntaje
    ) {}
}