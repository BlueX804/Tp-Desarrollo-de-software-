package com.capitalhumano.pregunta;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Una fila de la grilla de opciones de la pregunta (CU 21 y CU 22): orden, texto y ponderación.
 * Que las ponderaciones no sean negativas y sumen 10 lo valida ServicioPregunta.
 */
public record OpcionPreguntaDTO(
        @NotNull(message = "El orden de la opción es obligatorio")
        @Min(value = 1, message = "El orden de la opción debe ser mayor o igual a 1")
        Integer ordenVisualizacion,

        @NotNull(message = "La ponderación de la opción es obligatoria")
        Integer ponderacion,

        @NotBlank(message = "El texto de la opción es obligatorio")
        @Size(max = 500, message = "El texto de la opción admite como máximo 500 caracteres")
        String texto) {

    public static OpcionPreguntaDTO desde(Opcion opcion) {
        return new OpcionPreguntaDTO(opcion.getOrdenVisualizacion(), opcion.getPonderacion(), opcion.getTexto());
    }
}
