package com.capitalhumano.chat;

import com.capitalhumano.auth.Consultor;
import com.capitalhumano.auth.ConsultorDAO;
import com.capitalhumano.common.NegocioException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {
    private final ConsultorDAO consultorDAO;
    private final MensajeChatRepository mensajeChatRepository;

    public ChatService(ConsultorDAO consultorDAO, MensajeChatRepository mensajeChatRepository) {
        this.consultorDAO = consultorDAO;
        this.mensajeChatRepository = mensajeChatRepository;
    }

    @Transactional(readOnly = true)
    public List<ContactoChatDTO> listarContactos(String nombreUsuario) {
        Consultor actual = buscarConsultor(nombreUsuario);
        return consultorDAO.findByIdNotOrderByNombreUsuarioAsc(actual.getId()).stream()
                .map(contacto -> ContactoChatDTO.desde(
                        contacto,
                        mensajeChatRepository.countByReceptor_IdAndEmisor_IdAndLeidoFalse(
                                actual.getId(), contacto.getId())))
                .toList();
    }

    @Transactional
    public List<MensajeChatDTO> listarMensajes(String nombreUsuario, Long idContacto) {
        Consultor actual = buscarConsultor(nombreUsuario);
        Consultor contacto = buscarContacto(actual, idContacto);
        mensajeChatRepository.marcarConversacionLeida(actual.getId(), contacto.getId());
        return mensajeChatRepository.buscarConversacion(actual.getId(), contacto.getId()).stream()
                .map(MensajeChatDTO::desde)
                .toList();
    }

    @Transactional
    public MensajeChatDTO enviarMensaje(String nombreUsuario, Long idContacto, EnviarMensajeChatDTO request) {
        Consultor actual = buscarConsultor(nombreUsuario);
        Consultor contacto = buscarContacto(actual, idContacto);
        MensajeChat mensaje = new MensajeChat(actual, contacto, request.contenido().trim());
        return MensajeChatDTO.desde(mensajeChatRepository.save(mensaje));
    }

    private Consultor buscarConsultor(String nombreUsuario) {
        return consultorDAO.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new NegocioException(
                        HttpStatus.NOT_FOUND, "CONSULTOR_NO_DISPONIBLE",
                        "No se encontró el usuario autenticado."));
    }

    private Consultor buscarContacto(Consultor actual, Long idContacto) {
        if (idContacto == null || actual.getId().equals(idContacto)) {
            throw new NegocioException(
                    HttpStatus.BAD_REQUEST, "CONTACTO_INVALIDO",
                    "Seleccioná otro miembro de la empresa para conversar.");
        }
        return consultorDAO.findById(idContacto)
                .orElseThrow(() -> new NegocioException(
                        HttpStatus.NOT_FOUND, "CONTACTO_NO_DISPONIBLE",
                        "El miembro seleccionado no está disponible."));
    }
}
