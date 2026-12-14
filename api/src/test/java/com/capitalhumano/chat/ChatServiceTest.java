package com.capitalhumano.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.common.NegocioException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {
    private static final Long ID_ACTUAL = 1L;
    private static final Long ID_CONTACTO = 2L;

    @Mock
    private ConsultorDAO consultorDAO;

    @Mock
    private MensajeChatRepository mensajeChatRepository;

    @InjectMocks
    private ChatService chatService;

    private Consultor actual;
    private Consultor contacto;

    void prepararConsultores() {
        actual = new Consultor();
        actual.setId(ID_ACTUAL);
        actual.setNombreUsuario("ADMIN");
        contacto = new Consultor();
        contacto.setId(ID_CONTACTO);
        contacto.setNombreUsuario("EQUIPO");
        when(consultorDAO.findByNombreUsuario("ADMIN")).thenReturn(Optional.of(actual));
    }

    @Test
    void listaOtrosConsultoresConSusNotificacionesPendientes() {
        prepararConsultores();
        when(consultorDAO.findByIdNotOrderByNombreUsuarioAsc(ID_ACTUAL)).thenReturn(List.of(contacto));
        when(mensajeChatRepository.countByReceptor_IdAndEmisor_IdAndLeidoFalse(ID_ACTUAL, ID_CONTACTO)).thenReturn(3L);

        List<ContactoChatDTO> contactos = chatService.listarContactos("ADMIN");

        assertThat(contactos).containsExactly(new ContactoChatDTO(ID_CONTACTO, "EQUIPO", 3));
    }

    @Test
    void enviaMensajeAlContactoSeleccionadoYEliminaEspaciosExteriores() {
        prepararConsultores();
        when(consultorDAO.findById(ID_CONTACTO)).thenReturn(Optional.of(contacto));
        when(mensajeChatRepository.save(any(MensajeChat.class))).thenAnswer(invocacion -> {
            MensajeChat mensaje = invocacion.getArgument(0);
            return mensaje;
        });

        MensajeChatDTO respuesta = chatService.enviarMensaje(
                "ADMIN", ID_CONTACTO, new EnviarMensajeChatDTO("  Hola equipo  "));

        ArgumentCaptor<MensajeChat> captor = ArgumentCaptor.forClass(MensajeChat.class);
        verify(mensajeChatRepository).save(captor.capture());
        assertThat(captor.getValue().getEmisor()).isEqualTo(actual);
        assertThat(captor.getValue().getReceptor()).isEqualTo(contacto);
        assertThat(respuesta.contenido()).isEqualTo("Hola equipo");
        assertThat(respuesta.emisor()).isEqualTo("ADMIN");
    }

    @Test
    void rechazaEnviarMensajeAlMismoUsuario() {
        prepararConsultores();
        assertThatThrownBy(() -> chatService.enviarMensaje(
                "ADMIN", ID_ACTUAL, new EnviarMensajeChatDTO("Hola")))
                .isInstanceOf(NegocioException.class)
                .hasMessage("Seleccioná otro miembro de la empresa para conversar.");

        verify(mensajeChatRepository, never()).save(any(MensajeChat.class));
    }

    @Test
    void marcaComoLeidosLosMensajesAlConsultarLaConversacion() {
        prepararConsultores();
        when(consultorDAO.findById(ID_CONTACTO)).thenReturn(Optional.of(contacto));
        when(mensajeChatRepository.buscarConversacion(ID_ACTUAL, ID_CONTACTO)).thenReturn(List.of());

        assertThat(chatService.listarMensajes("ADMIN", ID_CONTACTO)).isEmpty();

        verify(mensajeChatRepository).marcarConversacionLeida(ID_ACTUAL, ID_CONTACTO);
    }
}
