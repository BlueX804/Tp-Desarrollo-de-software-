package com.capitalhumano.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnviarMensajeChatDTO(
        @NotBlank(message = "El mensaje no puede estar vacío.")
        @Size(max = 2000, message = "El mensaje no puede superar los 2000 caracteres.")
        String contenido) {
}
