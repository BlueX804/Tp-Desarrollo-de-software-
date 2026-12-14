package com.capitalhumano.cuestionario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.capitalhumano.common.TipoDocumento;

public record IngresoCuestionarioDTO(
        @NotNull(message = "El tipo de documento es obligatorio")
        TipoDocumento tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        String nroDocumento,

        @NotBlank(message = "La clave de ingreso es obligatoria")
        String claveIngreso
) {}
