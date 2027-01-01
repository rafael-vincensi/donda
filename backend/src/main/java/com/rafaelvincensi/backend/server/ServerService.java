package com.rafaelvincensi.backend.server;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelRepository;
import com.rafaelvincensi.backend.channel.ChannelService;
import com.rafaelvincensi.backend.channel.ChannelType;
import com.rafaelvincensi.backend.config.cloudinary.CloudinaryService;
import com.rafaelvincensi.backend.config.cloudinary.UploadResult;
import com.rafaelvincensi.backend.exception.*;
import com.rafaelvincensi.backend.message.MessageRepository;
import com.rafaelvincensi.backend.server.dto.CreateServerRequestDTO;
import com.rafaelvincensi.backend.server.dto.UpdateServerRequestDTO;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ServerService {

    private final ServerRepository serverRepository;
    private final UserService userService;
    private final ServerMemberRepository serverMemberRepository;
    private final ChannelRepository channelRepository;
    private final MessageRepository messageRepository;
    private final CloudinaryService cloudinaryService;

    public ServerService(ServerRepository serverRepository, UserService userService, ServerMemberRepository serverMemberRepository, ChannelRepository channelRepository, MessageRepository messageRepository, CloudinaryService cloudinaryService) {
        this.serverRepository = serverRepository;
        this.userService = userService;
        this.serverMemberRepository = serverMemberRepository;
        this.channelRepository = channelRepository;
        this.messageRepository = messageRepository;
        this.cloudinaryService = cloudinaryService;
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

        Channel channel = new Channel();
        channel.setType(ChannelType.TEXT);
        channel.setServer(savedServer);
        channel.setName("geral");
        channel.setCreatedAt(Instant.now());
        channelRepository.save(channel);

        return savedServer;
    }

    public Server findById(UUID serverId){
        return serverRepository.findById(serverId)
                .orElseThrow(() -> new NotFoundException("Server not found!"));
    }

    @Transactional
    public Server updateServer(UUID serverId, UUID userId, UpdateServerRequestDTO request, MultipartFile file) {
        Server server = findById(serverId);

        if (!userId.equals(server.getOwner().getId())) {
            throw new UnauthorizedException("Only the server owner can perform this action!");
        }

        if (request.name() != null && !request.name().isBlank()) {
            server.setName(request.name());
        }

        if (file != null && !file.isEmpty()) {
            UploadResult newIcon = cloudinaryService.upload(file, "server-icon", server.getId());
            server.setIconUrl(newIcon.url());
        }

        server.setUpdatedAt(Instant.now());

        return serverRepository.save(server);
    }

    public Server findByInviteCode(String code){
        return serverRepository.findByInviteCode(code.trim().toUpperCase())
                .orElseThrow(() -> new NotFoundException("Server not found!"));
    }

    @Transactional
    public ServerMember joinServer(UUID userId, String code){
        User user = userService.findUserById(userId);
        Server server = findByInviteCode(code);

        boolean inServer = serverMemberRepository.existsByServerIdAndUserId(server.getId(), userId);

        if (inServer) {
            throw new ConflictException("You are already a member of this server!");
        }

        long membersCount = serverMemberRepository.countByServerId(server.getId());

        if (membersCount >= server.getMaxMembers()){
            throw new ServerMaxCapacityException("Server has reached its maximum capacity of " + server.getMaxMembers() + " members!");
        }

        ServerMember membership = new ServerMember();
        membership.setUser(user);
        membership.setServer(server);
        membership.setRole(ServerRole.MEMBER);
        membership.setJoinedAt(Instant.now());

        return serverMemberRepository.save(membership);
    }

    @Transactional
    public void leaveServer(UUID serverId, UUID userId){
        ServerMember membership = serverMemberRepository.findByServerIdAndUserId(serverId, userId)
                        .orElseThrow(() -> new NotFoundException("You are not a member of this Server!"));

        if (membership.getRole() == ServerRole.OWNER){
            throw new OwnerCannotLeaveServerException("Server owner cannot leave the server. Delete it or transfer ownership first.");
        }

        serverMemberRepository.delete(membership);
    }

    @Transactional
    public void kickMember(UUID serverId, UUID ownerId, UUID targetUserId){
        if (ownerId.equals(targetUserId)){
            throw new OwnerCannotLeaveServerException("Server owner cannot kick themselves!");
        }

        ServerMember ownerMembership = serverMemberRepository.findByServerIdAndUserId(serverId, ownerId)
                .orElseThrow(() -> new NotFoundException("You are not a member of this Server!"));

        if (ownerMembership.getRole() != ServerRole.OWNER) {
            throw new UnauthorizedException("Only the server owner can kick members!");
        }

        ServerMember targetMembership = serverMemberRepository.findByServerIdAndUserId(serverId, targetUserId)
                .orElseThrow(() -> new NotFoundException("User is not a member of this Server!"));

        serverMemberRepository.delete(targetMembership);
    }

    public List<ServerMember> listMembers(UUID serverId, UUID userId){
        boolean inServer = serverMemberRepository.existsByServerIdAndUserId(serverId, userId);

        if (!inServer){
            throw new ForbiddenException("You are not a member of this server!");
        }

        return serverMemberRepository.findAllByServerId(serverId);
    }

    public List<Server> listServers(UUID userId) {
        return serverMemberRepository.findAllByUserId(userId).stream()
                .map(ServerMember::getServer)
                .toList();
    }

    @Transactional
    public void deleteServer(UUID serverId, UUID userId){
        Server server = findById(serverId);

        UUID ownerId = null;
        if (server.getOwner() != null){
            ownerId = server.getOwner().getId();
        }

        if (userId == null || ownerId == null || !userId.equals(ownerId)){
            throw new UnauthorizedException("Only the server owner can perform this action!");
        }

        messageRepository.deleteAllByChannelServerId(serverId);
        channelRepository.deleteAllByServerId(serverId);
        serverMemberRepository.deleteAllByServerId(serverId);
        serverRepository.delete(server);
    }
}
