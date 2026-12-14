package com.capitalhumano.cuestionario;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RespuestaOpcionDTO(
        @NotNull(message = "El identificador de la pregunta es obligatorio")
        Long idItemPregunta,

        @NotEmpty(message = "Debe seleccionar al menos una opción")
        List<Long> idsItemOpcionSeleccionados
) {}
