package com.capitalhumano.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public record AltaOpcionRequest(
        @NotNull Integer ordenVisualizacion,
        @NotNull @Min(value = 0, message = "La ponderación no puede ser negativa") @Max(value = 10, message = "La ponderación máxima es 10") Integer ponderacion,
        @NotBlank @Size(max = 500) String texto) {
}
