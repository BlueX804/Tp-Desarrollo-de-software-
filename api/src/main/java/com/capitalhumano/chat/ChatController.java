package com.capitalhumano.chat;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "Mensajes privados entre consultores")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/contactos")
    public List<ContactoChatDTO> listarContactos(Principal principal) {
        return chatService.listarContactos(principal.getName());
    }

    @GetMapping("/conversaciones/{idContacto}/mensajes")
    public List<MensajeChatDTO> listarMensajes(
            Principal principal, @PathVariable Long idContacto) {
        return chatService.listarMensajes(principal.getName(), idContacto);
    }

    @PostMapping("/conversaciones/{idContacto}/mensajes")
    @ResponseStatus(HttpStatus.CREATED)
    public MensajeChatDTO enviarMensaje(
            Principal principal,
            @PathVariable Long idContacto,
            @Valid @RequestBody EnviarMensajeChatDTO request) {
        return chatService.enviarMensaje(principal.getName(), idContacto, request);
    }
}
