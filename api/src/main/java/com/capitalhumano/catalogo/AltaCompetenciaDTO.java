package com.capitalhumano.catalogo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que el consultor carga en la pantalla de alta de competencia (CU 13).
 * Los largos máximos coinciden con las columnas de db/schema.sql.
 */
public record AltaCompetenciaDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código admite como máximo 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite como máximo 500 caracteres")
        String descripcion,

        @NotNull(message = "El tipo es obligatorio")
        TipoCompetencia tipo) {
}
