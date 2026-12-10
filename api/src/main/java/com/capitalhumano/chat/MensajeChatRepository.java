package com.capitalhumano.chat;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MensajeChatRepository extends JpaRepository<MensajeChat, Long> {
    @Query("""
            select mensaje from MensajeChat mensaje
            where (mensaje.emisor.id = :usuarioId and mensaje.receptor.id = :contactoId)
               or (mensaje.emisor.id = :contactoId and mensaje.receptor.id = :usuarioId)
            order by mensaje.fechaHora asc, mensaje.id asc
            """)
    List<MensajeChat> buscarConversacion(
            @Param("usuarioId") Long usuarioId,
            @Param("contactoId") Long contactoId);

    long countByReceptor_IdAndEmisor_IdAndLeidoFalse(Long receptorId, Long emisorId);

    @Modifying
    @Query("""
            update MensajeChat mensaje
            set mensaje.leido = true
            where mensaje.receptor.id = :usuarioId
              and mensaje.emisor.id = :contactoId
              and mensaje.leido = false
            """)
    int marcarConversacionLeida(
            @Param("usuarioId") Long usuarioId,
            @Param("contactoId") Long contactoId);
}
