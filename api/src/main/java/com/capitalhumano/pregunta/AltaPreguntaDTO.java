package com.capitalhumano.pregunta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AltaPreguntaDTO(
        @NotNull(message = "El factor es obligatorio") Long idFactor,
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
        @NotBlank(message = "El texto es obligatorio") @Size(max = 1000) String texto,
        @Size(max = 500) String descripcion,
        @NotNull(message = "El tipo de pregunta es obligatorio") TipoPregunta tipo,
        Integer version) {
}
