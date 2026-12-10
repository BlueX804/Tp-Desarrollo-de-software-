package com.capitalhumano.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.jspecify.annotations.NonNull;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class MensajeChatRepositoryTest {
    @Autowired
    private ConsultorDAO consultorDAO;

    @Autowired
    private MensajeChatRepository mensajeChatRepository;

    @Test
    void persisteConversacionYActualizaElContadorDeNoLeidos() {
        Consultor emisor = guardarConsultor("ADMIN");
        Consultor receptor = guardarConsultor("EQUIPO");
        mensajeChatRepository.saveAndFlush(new MensajeChat(emisor, receptor, "Hola"));

        assertThat(consultorDAO.findByIdNotOrderByNombreUsuarioAsc(emisor.getId()))
                .extracting((@NonNull Consultor consultor) -> consultor.getNombreUsuario())
                .containsExactly("EQUIPO");
        assertThat(mensajeChatRepository.countByReceptor_IdAndEmisor_IdAndLeidoFalse(
                receptor.getId(), emisor.getId())).isEqualTo(1);
        assertThat(mensajeChatRepository.buscarConversacion(emisor.getId(), receptor.getId()))
                .extracting((@NonNull MensajeChat mensaje) -> mensaje.getContenido())
                .containsExactly("Hola");

        mensajeChatRepository.marcarConversacionLeida(receptor.getId(), emisor.getId());

        assertThat(mensajeChatRepository.countByReceptor_IdAndEmisor_IdAndLeidoFalse(
                receptor.getId(), emisor.getId())).isZero();
    }

    private Consultor guardarConsultor(String nombreUsuario) {
        Consultor consultor = new Consultor();
        consultor.setNombreUsuario(nombreUsuario);
        consultor.setContrasenia("hash");
        return consultorDAO.saveAndFlush(consultor);
    }
}
