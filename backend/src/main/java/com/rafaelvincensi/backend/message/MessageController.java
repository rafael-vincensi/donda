package com.rafaelvincensi.backend.message;

import com.rafaelvincensi.backend.message.dto.MessageResponseDTO;
import com.rafaelvincensi.backend.message.dto.SendMessageRequestDTO;
import com.rafaelvincensi.backend.message.dto.UpdateMessageRequestDTO;
import com.rafaelvincensi.backend.user.User;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @PatchMapping("/{messageId}")
    public ResponseEntity<MessageResponseDTO> updateMessage(@PathVariable UUID channelId,
                                                            @PathVariable UUID messageId,
                                                            @AuthenticationPrincipal User user,
                                                            @RequestBody @Valid UpdateMessageRequestDTO request){
        Message message = messageService.updateMessage(channelId, user.getId(), messageId, request.content());
        var response = MessageResponseDTO.fromEntity(message);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<MessageResponseDTO>> listMessages(@PathVariable UUID channelId,
                                                                 @AuthenticationPrincipal User user,
                                                                 @PageableDefault(size = 50) Pageable pageable){
        Page<MessageResponseDTO> response = messageService.listMessages(channelId, user.getId(), pageable)
                .map(MessageResponseDTO::fromEntity);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable UUID channelId, @AuthenticationPrincipal User user, @PathVariable UUID messageId){

        messageService.deleteMessage(user.getId(), channelId, messageId);

        return ResponseEntity.noContent().build();
    }
}
