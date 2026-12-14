package com.capitalhumano.cuestionario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ResponderBloqueDTO(
        @NotEmpty(message = "Debe enviar las respuestas del bloque")
        @Valid
        List<RespuestaOpcionDTO> respuestas
) {}
