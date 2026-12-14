package com.capitalhumano.evaluacion;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public record CrearEvaluacionDTO(
        @NotNull(message = "Debe seleccionar un puesto")
        Long idPuesto,

        @NotEmpty(message = "Debe seleccionar al menos un candidato")
        List<Long> idsCandidatos,

        @Positive(message = "La duración debe ser mayor a cero")
        Integer duracionEnMinutos,

        @Positive(message = "La cantidad de preguntas por bloque debe ser mayor a cero")
        Integer cantPreguntasPorBloque,

        LocalDate fechaCierre
) {}