package com.capitalhumano.evaluacion;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AltaEvaluacionDTO(
        @NotNull(message = "El puesto es obligatorio") Long idPuesto,
        @NotNull(message = "El candidato es obligatorio") Long idCandidato,
        @NotBlank(message = "El código es obligatorio") String codigo,
        @NotNull(message = "La duración es obligatoria") @Min(1) Integer duracionEnMinutos,
        @NotNull(message = "La cantidad de preguntas es obligatoria") @Min(1) Integer cantPreguntasPorBloque) {
}
