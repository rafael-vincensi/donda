package com.rafaelvincensi.backend.server;

import com.rafaelvincensi.backend.server.dto.CreateServerRequestDTO;
import com.rafaelvincensi.backend.server.dto.ServerMemberResponseDTO;
import com.rafaelvincensi.backend.server.dto.ServerResponseDTO;
import com.rafaelvincensi.backend.server.dto.UpdateServerRequestDTO;
import com.rafaelvincensi.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/servers")
public class ServerController {

    private final ServerService serverService;

    public ServerController(ServerService serverService) {
        this.serverService = serverService;
    }

    @PostMapping
    public ResponseEntity<ServerResponseDTO> createServer(@RequestBody @Valid CreateServerRequestDTO request,
                                                          @AuthenticationPrincipal User user){
        Server server = serverService.createServer(request, user.getId());
        var response = ServerResponseDTO.fromEntity(server);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/invite/{inviteCode}")
    public ResponseEntity<ServerResponseDTO> findByInviteCode(@PathVariable String inviteCode) {
        Server server = serverService.findByInviteCode(inviteCode);
        var response = ServerResponseDTO.fromEntity(server);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/join/{inviteCode}")
    public ResponseEntity<ServerMemberResponseDTO> joinServer(@AuthenticationPrincipal User user,
                                                              @PathVariable String inviteCode){
        ServerMember server = serverService.joinServer(user.getId(), inviteCode);
        var response = ServerMemberResponseDTO.fromEntity(server);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{serverId}")
    public ResponseEntity<ServerResponseDTO> updateServer(@PathVariable UUID serverId,
                                                          @AuthenticationPrincipal User user,
                                                          @RequestPart("data") @Valid UpdateServerRequestDTO request,
                                                          @RequestPart(value = "file", required = false) MultipartFile file){
        Server server = serverService.updateServer(serverId, user.getId(), request, file);
        var response = ServerResponseDTO.fromEntity(server);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{serverId}/leave")
    public ResponseEntity<Void> leaveServer(@PathVariable UUID serverId,
                                            @AuthenticationPrincipal User user){
        serverService.leaveServer(serverId, user.getId());

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{serverId}/kick/{targetUserId}")
    public ResponseEntity<Void> kickMember(@PathVariable UUID serverId,
                                           @PathVariable UUID targetUserId,
                                           @AuthenticationPrincipal User owner){

        serverService.kickMember(serverId, owner.getId(), targetUserId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{serverId}/members")
    public ResponseEntity<List<ServerMemberResponseDTO>> listMembers(@PathVariable UUID serverId,
                                                               @AuthenticationPrincipal User user){
        List<ServerMemberResponseDTO> response = serverService.listMembers(serverId, user.getId()).stream()
                .map(ServerMemberResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ServerResponseDTO>> listServers(@AuthenticationPrincipal User user){
        List<ServerResponseDTO> response = serverService.listServers(user.getId()).stream()
                .map(ServerResponseDTO::fromEntity)
                .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{serverId}")
    public ResponseEntity<Void> deleteServer(@PathVariable UUID serverId,
                                             @AuthenticationPrincipal User user){
        serverService.deleteServer(serverId, user.getId());

        return ResponseEntity.noContent().build();
    }

}
