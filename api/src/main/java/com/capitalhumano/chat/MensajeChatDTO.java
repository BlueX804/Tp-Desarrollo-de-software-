package com.capitalhumano.chat;

import java.time.LocalDateTime;

public record MensajeChatDTO(
        Long id,
        String emisor,
        String receptor,
        String contenido,
        LocalDateTime fechaHora) {
    static MensajeChatDTO desde(MensajeChat mensaje) {
        return new MensajeChatDTO(
                mensaje.getId(),
                mensaje.getEmisor().getNombreUsuario(),
                mensaje.getReceptor().getNombreUsuario(),
                mensaje.getContenido(),
                mensaje.getFechaHora());
    }
}
