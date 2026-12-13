package com.capitalhumano.cuestionario;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CompletarCuestionarioDTO(
        @NotNull(message = "El puntaje es obligatorio")
        @DecimalMin(value = "0", message = "El puntaje no puede ser negativo")
        @DecimalMax(value = "10", message = "El puntaje máximo es 10")
        Double puntajeTotal) {
}
