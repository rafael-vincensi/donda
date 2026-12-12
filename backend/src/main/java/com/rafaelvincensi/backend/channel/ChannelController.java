package com.rafaelvincensi.backend.channel;

import com.rafaelvincensi.backend.channel.dto.ChannelResponseDTO;
import com.rafaelvincensi.backend.channel.dto.CreateChannelRequestDTO;
import com.rafaelvincensi.backend.channel.dto.UpdateChannelRequestDTO;
import com.rafaelvincensi.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/servers/{serverId}/channels")
public class ChannelController {

    private final ChannelService channelService;

    public ChannelController(ChannelService channelService) {
        this.channelService = channelService;
    }

    @PostMapping
    public ResponseEntity<ChannelResponseDTO> createChannel(@RequestBody @Valid CreateChannelRequestDTO request,
                                                            @AuthenticationPrincipal User user,
                                                            @PathVariable UUID serverId){
        Channel channel = channelService.createChannel(serverId, user.getId(), request);
        var response = ChannelResponseDTO.fromEntity(channel);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ChannelResponseDTO>> listChannels(@AuthenticationPrincipal User user, @PathVariable UUID serverId){
        List<ChannelResponseDTO> response = channelService.listChannels(serverId, user.getId())
                .stream()
                .map(ChannelResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{channelId}")
    public ResponseEntity<ChannelResponseDTO> updateChannel(@PathVariable UUID channelId,
                                                            @PathVariable UUID serverId,
                                                            @AuthenticationPrincipal User user,
                                                            @RequestBody UpdateChannelRequestDTO request) {
        Channel channel = channelService.updateChannel(channelId, serverId, user.getId(), request);
        var response = ChannelResponseDTO.fromEntity(channel);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{channelId}")
    public ResponseEntity<Void> deleteChannel(@PathVariable UUID serverId, @PathVariable UUID channelId, @AuthenticationPrincipal User user){

        channelService.deleteChannel(serverId, channelId, user.getId());

        return ResponseEntity.noContent().build();
    }
}
