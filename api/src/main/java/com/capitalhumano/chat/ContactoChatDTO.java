package com.capitalhumano.chat;

public record ContactoChatDTO(Long id, String usuario, long mensajesNoLeidos) {
    static ContactoChatDTO desde(com.capitalhumano.auth.Consultor consultor, long mensajesNoLeidos) {
        return new ContactoChatDTO(consultor.getId(), consultor.getNombreUsuario(), mensajesNoLeidos);
    }
}
