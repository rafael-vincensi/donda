package com.rafaelvincensi.backend.server;

import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.server.dto.CreateServerRequestDTO;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class ServerService {

    private final ServerRepository serverRepository;
    private final UserService userService;
    private final ServerMemberRepository serverMemberRepository;

    public ServerService(ServerRepository serverRepository, UserService userService, ServerMemberRepository serverMemberRepository) {
        this.serverRepository = serverRepository;
        this.userService = userService;
        this.serverMemberRepository = serverMemberRepository;
    }

    @Transactional
    public Server createServer(CreateServerRequestDTO request, UUID userId){
        User user = userService.findUserById(userId);

        String inviteCode;
        do {
            inviteCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (serverRepository.existsByInviteCode(inviteCode));

        Server server = new Server();
        server.setOwner(user);
        server.setName(request.name());
        server.setInviteCode(inviteCode);
        server.setCreatedAt(Instant.now());

        Server savedServer = serverRepository.save(server);

        ServerMember membership = new ServerMember();
        membership.setUser(user);
        membership.setServer(savedServer);
        membership.setRole(ServerRole.OWNER);
        membership.setJoinedAt(Instant.now());

        serverMemberRepository.save(membership);

        return savedServer;
    }

    public Server findById(UUID serverId){
        return serverRepository.findById(serverId)
                .orElseThrow(() -> new NotFoundException("User not found!"));
    }

}
