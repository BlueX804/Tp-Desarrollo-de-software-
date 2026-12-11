package com.capitalhumano.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AltaOpcionRequest(
        @NotNull Integer ordenVisualizacion,
        @NotNull Integer ponderacion,
        @NotBlank @Size(max = 500) String texto) {
}
