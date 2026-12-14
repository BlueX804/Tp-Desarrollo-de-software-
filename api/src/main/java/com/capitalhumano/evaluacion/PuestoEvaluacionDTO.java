package com.capitalhumano.evaluacion;

import java.util.List;

public record PuestoEvaluacionDTO(
        Long id,
        String codigo,
        String nombre,
        String empresa,
        List<CompetenciaRequeridaDTO> competencias
) {
    public record CompetenciaRequeridaDTO(
            Long idCompetencia,
            String nombre,
            Integer ponderacionRequerida
    ) {}
}