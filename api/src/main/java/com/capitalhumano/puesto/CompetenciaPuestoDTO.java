package com.capitalhumano.puesto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Una "característica del puesto": una competencia y la ponderación deseada (0 a 10). */
public record CompetenciaPuestoDTO(
        @NotNull(message = "Falta indicar la competencia")
        Long idCompetencia,

        @NotNull(message = "Todas las competencias deben estar ponderadas con un valor entre 0 y 10")
        @Min(value = 0, message = "Todas las competencias deben estar ponderadas con un valor entre 0 y 10")
        @Max(value = 10, message = "Todas las competencias deben estar ponderadas con un valor entre 0 y 10")
        Integer ponderacionRequerida) {
}
