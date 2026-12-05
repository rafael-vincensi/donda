package com.rafaelvincensi.backend.server;

import com.rafaelvincensi.backend.server.dto.CreateServerRequestDTO;
import com.rafaelvincensi.backend.server.dto.ServerResponseDTO;
import com.rafaelvincensi.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/server")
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

}
