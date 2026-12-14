package com.capitalhumano.catalogo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos de la pantalla de alta de factor (CU 17). Largos máximos según db/schema.sql. */
public record AltaFactorDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código admite como máximo 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite como máximo 500 caracteres")
        String descripcion,

        @NotNull(message = "La competencia es obligatoria")
        Long idCompetencia,

        @NotNull(message = "El nro de orden es obligatorio")
        @Min(value = 1, message = "El nro de orden debe ser mayor o igual a 1")
        Integer nroOrden) {
}
