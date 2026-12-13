package com.capitalhumano.pregunta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Datos de la pantalla de modificación de pregunta (CU 22). Competencia y factor son de
 * sólo lectura en el CU, por eso no vienen. Mismas reglas de largo que el alta.
 */
public record ModificarPreguntaDTO(
        @NotBlank(message = "El nombre de la pregunta es obligatorio")
        @Size(max = 100, message = "El nombre de la pregunta admite como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "La pregunta es obligatoria")
        @Size(max = 1000, message = "La pregunta admite como máximo 1000 caracteres")
        String texto,

        @Size(max = 500, message = "La descripción admite como máximo 500 caracteres")
        String descripcion,

        @NotNull(message = "Las opciones de respuesta son obligatorias")
        @Size(min = 2, message = "La pregunta debe tener al menos 2 opciones de respuesta")
        List<@Valid OpcionPreguntaDTO> opciones) {
}
