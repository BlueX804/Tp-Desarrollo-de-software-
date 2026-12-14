package com.capitalhumano.puesto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Datos de la pantalla de alta de puesto (CU 09), tal como está en el diagrama de clases. */
public record AltaPuestoDTO(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código admite como máximo 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite como máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite como máximo 500 caracteres")
        String descripcion,

        @NotNull(message = "La empresa es obligatoria")
        Long idEmpresa,

        // @Valid hace que también se validen las anotaciones de cada CompetenciaPuestoDTO de la lista.
        @NotEmpty(message = "El puesto debe tener al menos una competencia")
        List<@Valid CompetenciaPuestoDTO> caracteristicas) {
}
