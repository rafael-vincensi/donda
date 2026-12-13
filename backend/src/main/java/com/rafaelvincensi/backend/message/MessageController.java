package com.rafaelvincensi.backend.message;

import com.rafaelvincensi.backend.message.dto.MessageResponseDTO;
import com.rafaelvincensi.backend.message.dto.SendMessageRequestDTO;
import com.rafaelvincensi.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/channels/{channelId}/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<MessageResponseDTO> sendMessage(@PathVariable UUID channelId,
                                                          @RequestBody @Valid SendMessageRequestDTO request,
                                                          @AuthenticationPrincipal User user) {
        Message message = messageService.sendMessage(channelId, user.getId(), request.content());
        var response = MessageResponseDTO.fromEntity(message);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
