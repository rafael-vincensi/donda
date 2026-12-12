package com.rafaelvincensi.backend.server;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelRepository;
import com.rafaelvincensi.backend.exception.*;
import com.rafaelvincensi.backend.server.dto.CreateServerRequestDTO;
import com.rafaelvincensi.backend.server.dto.UpdateServerRequestDTO;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServerServiceTest {

    @Mock
    private ServerRepository serverRepository;

    @Mock
    private UserService userService;

    @Mock
    private ServerMemberRepository serverMemberRepository;

    @Mock
    private ChannelRepository channelRepository;

    @InjectMocks
    private ServerService serverService;

    @Test
    @DisplayName("Should create server successfully")
    void shouldCreateServerSuccessfully(){
        User user = new User();
        user.setId(UUID.randomUUID());

        CreateServerRequestDTO request = new CreateServerRequestDTO("30PRAUM");

        when(userService.findUserById(user.getId())).thenReturn(user);
        when(serverRepository.save(any(Server.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(serverMemberRepository.save(any(ServerMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Server createdServer = serverService.createServer(request, user.getId());

        assertNotNull(createdServer);
        assertEquals("30PRAUM", createdServer.getName());
        assertEquals(user, createdServer.getOwner());
        assertNotNull(createdServer.getInviteCode());
        assertEquals(8, createdServer.getInviteCode().length());
        assertNotNull(createdServer.getCreatedAt());

        verify(userService, times(1)).findUserById(user.getId());
        verify(serverRepository, times(1)).save(any(Server.class));
        verify(serverMemberRepository, times(1)).save(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when user not found")
    void shouldThrowNotFoundExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();

        CreateServerRequestDTO request = new CreateServerRequestDTO("Channel Orange");

        when(userService.findUserById(userId)).thenThrow(new NotFoundException("User not found!"));

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.createServer(request, userId)
        );

        assertEquals("User not found!", exception.getMessage());

        verify(userService, times(1)).findUserById(userId);
        verify(serverRepository, never()).save(any(Server.class));
        verify(serverMemberRepository, never()).save(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should find server by id successfully")
    void shouldFindServerByIdSuccessfully(){
        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setName("BLONDED");
        server.setInviteCode("SZACLOCK");

        when(serverRepository.findById(server.getId())).thenReturn(Optional.of(server));

        Server result = serverService.findById(server.getId());

        assertNotNull(result);
        assertEquals("BLONDED", result.getName());
        assertEquals("SZACLOCK", result.getInviteCode());

        verify(serverRepository, times(1)).findById(server.getId());
    }

    @Test
    @DisplayName("Should throw NotFoundException when server not found")
    void shouldThrowNotFoundExceptionWhenServerNotFound(){
        UUID serverId = UUID.randomUUID();

        when(serverRepository.findById(serverId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.findById(serverId)
        );

        assertEquals("Server not found!", exception.getMessage());

        verify(serverRepository, times(1)).findById(serverId);
    }

    @Test
    @DisplayName("Should update server successfully")
    void shouldUpdateServerSuccessfully() {
        UUID serverId = UUID.randomUUID();

        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(serverId);
        server.setName("YE");
        server.setOwner(user);

        UpdateServerRequestDTO request = new UpdateServerRequestDTO("BULLY");

        when(serverRepository.findById(serverId)).thenReturn(Optional.of(server));
        when(serverRepository.save(any(Server.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Server updatedServer = serverService.updateServer(serverId, user.getId(), request);

        assertNotNull(updatedServer);
        assertEquals("BULLY", updatedServer.getName());
        assertNotNull(updatedServer.getUpdatedAt());

        verify(serverRepository, times(1)).findById(serverId);
        verify(serverRepository, times(1)).save(any(Server.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not the server owner")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotTheServerOwner() {
        UUID serverId = UUID.randomUUID();

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(serverId);
        server.setName("Flower Boy");
        server.setOwner(owner);

        UpdateServerRequestDTO request = new UpdateServerRequestDTO("CMIYGL");

        when(serverRepository.findById(serverId)).thenReturn(Optional.of(server));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> serverService.updateServer(serverId, otherUser.getId(), request)
        );

        assertEquals("Only the server owner can perform this action!", exception.getMessage());

        verify(serverRepository, times(1)).findById(serverId);
        verify(serverRepository, never()).save(any(Server.class));
    }

    @Test
    @DisplayName("Should find server by invite code successfully")
    void shouldFindServerByInviteCodeSuccessfully() {
        Server server = new Server();
        server.setInviteCode("ASAPASAP");

        when(serverRepository.findByInviteCode(server.getInviteCode())).thenReturn(Optional.of(server));

        Server result = serverService.findByInviteCode(server.getInviteCode());

        assertNotNull(result);
        assertEquals("ASAPASAP", result.getInviteCode());

        verify(serverRepository, times(1)).findByInviteCode(server.getInviteCode());
    }

    @Test
    @DisplayName("Should throw NotFoundException when server is not found with inviteCode")
    void shouldThrowNotFoundExceptionWhenServerIsNotFoundWithInviteCode() {
        Server server = new Server();
        server.setInviteCode("RUSTRUST");

        when(serverRepository.findByInviteCode(server.getInviteCode())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.findByInviteCode(server.getInviteCode())
        );

        assertEquals("Server not found!", exception.getMessage());

        verify(serverRepository, times(1)).findByInviteCode(server.getInviteCode());
    }

    @Test
    @DisplayName("Should join server successfully")
    void shouldJoinServerSuccessfully() {
        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setInviteCode("GTA6GTA6");

        User user = new User();
        user.setId(UUID.randomUUID());

        ServerMember membership = new ServerMember();
        membership.setUser(user);
        membership.setServer(server);
        membership.setRole(ServerRole.MEMBER);

        when(userService.findUserById(user.getId())).thenReturn(user);
        when(serverRepository.findByInviteCode(server.getInviteCode())).thenReturn(Optional.of(server));
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(false);
        when(serverMemberRepository.countByServerId(server.getId())).thenReturn(19L);
        when(serverMemberRepository.save(any(ServerMember.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ServerMember result = serverService.joinServer(user.getId(), server.getInviteCode());

        assertNotNull(result);
        verify(userService, times(1)).findUserById(user.getId());
        verify(serverRepository, times(1)).findByInviteCode(server.getInviteCode());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, times(1)).countByServerId(server.getId());
        verify(serverMemberRepository, times(1)).save(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when user is already a member of the server")
    void shouldThrowConflictExceptionWhenUserIsAlreadyAMemberOfTheServer() {
        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setInviteCode("GOATEDYE");

        User user = new User();
        user.setId(UUID.randomUUID());

        when(userService.findUserById(user.getId())).thenReturn(user);
        when(serverRepository.findByInviteCode(server.getInviteCode())).thenReturn(Optional.of(server));
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> serverService.joinServer(user.getId(), server.getInviteCode())
        );

        assertEquals("You are already a member of this server!", exception.getMessage());

        verify(userService, times(1)).findUserById(user.getId());
        verify(serverRepository, times(1)).findByInviteCode(server.getInviteCode());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, never()).save(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should throw ServerMaxCapacityException when the server reaches max capacity")
    void shouldThrowServerMaxCapacityExceptionWhenTheServerReachesMaxCapacity() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setInviteCode("YEYEYEYE");

        when(userService.findUserById(user.getId())).thenReturn(user);
        when(serverRepository.findByInviteCode(server.getInviteCode())).thenReturn(Optional.of(server));
        when(serverMemberRepository.countByServerId(server.getId())).thenReturn(20L);


        ServerMaxCapacityException exception = assertThrows(
                ServerMaxCapacityException.class,
                () -> serverService.joinServer(user.getId(), server.getInviteCode())
        );

        assertEquals("Server has reached its maximum capacity of " + server.getMaxMembers() + " members!", exception.getMessage());

        verify(userService, times(1)).findUserById(user.getId());
        verify(serverRepository, times(1)).findByInviteCode(server.getInviteCode());
        verify(serverMemberRepository, times(1)).countByServerId(server.getId());
        verify(serverMemberRepository, never()).save(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should leave server successfully")
    void shouldLeaveServerSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember membership = new ServerMember();
        membership.setServer(server);
        membership.setUser(user);
        membership.setRole(ServerRole.MEMBER);

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.of(membership));

        serverService.leaveServer(server.getId(), user.getId());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, times(1)).delete(membership);
    }

    @Test
    @DisplayName("Should throw NotFoundException when user is not a member of server")
    void shouldThrowNotFoundExceptionWhenUserIsNotAMemberOfServer() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.leaveServer(server.getId(), user.getId())
        );

        assertEquals("You are not a member of this Server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
    }

    @Test
    @DisplayName("Should throw OwnerCannotLeaveServerException when the owner tries to leave the server")
    void shouldThrowOwnerCannotLeaveServerExceptionWhenTheOwnerTriesToLeaveTheServer(){
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember membership = new ServerMember();
        membership.setUser(user);
        membership.setServer(server);
        membership.setRole(ServerRole.OWNER);

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.of(membership));

        OwnerCannotLeaveServerException exception = assertThrows(
                OwnerCannotLeaveServerException.class,
                () -> serverService.leaveServer(server.getId(), user.getId())
        );

        assertEquals("Server owner cannot leave the server. Delete it or transfer ownership first.", exception.getMessage());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, never()).delete(membership);
    }

    @Test
    @DisplayName("Should kick member successfully")
    void shouldKickMemberSuccessfully() {
        User owner = new User();
        owner.setId(UUID.randomUUID());

        User targetUser = new User();
        targetUser.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember ownerMembership = new ServerMember();
        ownerMembership.setServer(server);
        ownerMembership.setUser(owner);
        ownerMembership.setRole(ServerRole.OWNER);

        ServerMember targetMembership = new ServerMember();
        targetMembership.setServer(server);
        targetMembership.setUser(targetUser);
        targetMembership.setRole(ServerRole.MEMBER);

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), owner.getId())).thenReturn(Optional.of(ownerMembership));
        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), targetUser.getId())).thenReturn(Optional.of(targetMembership));

        serverService.kickMember(server.getId(), owner.getId(), targetUser.getId());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), owner.getId());
        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), targetUser.getId());
    }

    @Test
    @DisplayName("Should throw OwnerCannotLeaveServerException when the owner tries to kick himself")
    void shouldThrowOwnerCannotLeaveServerExceptionWhenTheOwnerTriesToKickHimself() {
        UUID serverId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();

        OwnerCannotLeaveServerException exception = assertThrows(
                OwnerCannotLeaveServerException.class,
                () -> serverService.kickMember(serverId, ownerId, ownerId)
        );

        assertEquals("Server owner cannot kick themselves!", exception.getMessage());

        verifyNoInteractions(serverMemberRepository);
    }

    @Test
    @DisplayName("Should throw NotFoundException when user try to kick someone without being a member of the server")
    void shouldThrowNotFoundExceptionWhenUserTryToKickSomeoneWithoutBeingAMemberOfTheServer() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User targetUser = new User();
        targetUser.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.kickMember(server.getId(), user.getId(), targetUser.getId())
        );

        assertEquals("You are not a member of this Server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, never()).delete(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user attempts to kick someone without being the server owner")
    void shouldThrowUnauthorizedExceptionWhenUserAttemptsKickSomeoneWithoutBeingTheServerOwner() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User target = new User();
        target.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember userMembership = new ServerMember();
        userMembership.setServer(server);
        userMembership.setUser(user);
        userMembership.setRole(ServerRole.MEMBER);

        ServerMember targetMembership = new ServerMember();
        targetMembership.setUser(target);
        targetMembership.setServer(server);
        targetMembership.setRole(ServerRole.MEMBER);

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.of(userMembership));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> serverService.kickMember(server.getId(), user.getId(), target.getId())
        );

        assertEquals("Only the server owner can kick members!", exception.getMessage());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, never()).delete(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when user try to kick someone who is not on the server")
    void shouldThrowNotFoundExceptionWhenUserTryToKickSomeoneWhoIsNotOnTheServer() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User target = new User();
        target.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember membership = new ServerMember();
        membership.setServer(server);
        membership.setUser(user);
        membership.setRole(ServerRole.OWNER);

        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), user.getId())).thenReturn(Optional.of(membership));
        when(serverMemberRepository.findByServerIdAndUserId(server.getId(), target.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> serverService.kickMember(server.getId(), user.getId(), target.getId())
        );

        assertEquals("User is not a member of this Server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, times(1)).findByServerIdAndUserId(server.getId(), target.getId());
        verify(serverMemberRepository, never()).delete(any(ServerMember.class));
    }

    @Test
    @DisplayName("Should list server members successfull")
    void shouldListServerMembersSuccessfully() {

        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        ServerMember memberOne = new ServerMember();
        ServerMember memberTwo = new ServerMember();

        List<ServerMember> members = List.of(memberOne, memberTwo);

        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);
        when(serverMemberRepository.findAllByServerId(server.getId())).thenReturn(members);

        List<ServerMember> result = serverService.listMembers(server.getId(), user.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(members, result);

        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(serverMemberRepository, times(1)).findAllByServerId(server.getId());
    }

    @Test
    @DisplayName("Should throw ForbiddenException when user is not a server member")
    void shouldThrowForbiddenExceptionWhenUserIsNotAServerMember(){
        User user = new User();
        user.setId(UUID.randomUUID());

        UUID serverId = UUID.randomUUID();

        when(serverMemberRepository.existsByServerIdAndUserId(serverId, user.getId())).thenReturn(false);

        ForbiddenException exception = assertThrows(
                ForbiddenException.class,
                () -> serverService.listMembers(serverId, user.getId())
        );

        assertEquals("You are not a member of this server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(serverId, user.getId());
    }

    @Test
    @DisplayName("Should list servers successfully")
    void shouldListServersSuccessfully(){
        User user = new User();
        user.setId(UUID.randomUUID());

        Server serverOne = new Server();
        serverOne.setId(UUID.randomUUID());
        serverOne.setName("DONDA");

        Server serverTwo = new Server();
        serverTwo.setId(UUID.randomUUID());
        serverTwo.setName("BLONDED");

        ServerMember membershipOne = new ServerMember();
        membershipOne.setUser(user);
        membershipOne.setServer(serverOne);

        ServerMember membershipTwo = new ServerMember();
        membershipTwo.setUser(user);
        membershipTwo.setServer(serverTwo);

        when(serverMemberRepository.findAllByUserId(user.getId())).thenReturn(List.of(membershipOne, membershipTwo));

        List<Server> result = serverService.listServers(user.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("DONDA", result.get(0).getName());
        assertEquals("BLONDED", result.get(1).getName());

        verify(serverMemberRepository, times(1)).findAllByUserId(user.getId());
    }

    @Test
    @DisplayName("Should return empty list when user has no server memberships")
    void shouldReturnEmptyListWhenUserHasNoServerMemberships() {
        User user = new User();
        user.setId(UUID.randomUUID());

        when(serverMemberRepository.findAllByUserId(user.getId())).thenReturn(List.of());

        List<Server> result = serverService.listServers(user.getId());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.size());

        verify(serverMemberRepository, times(1)).findAllByUserId(user.getId());
    }

    @Test
    @DisplayName("Should delete server successfully")
    void shouldDeleteServerSuccessfully() {
     User user = new User();
     user.setId(UUID.randomUUID());

     Server server = new Server();
     server.setId(UUID.randomUUID());
     server.setOwner(user);

    Channel channel = new Channel();
    channel.setId(UUID.randomUUID());
    channel.setServer(server);

    when(serverRepository.findById(server.getId())).thenReturn(Optional.of(server));

    serverService.deleteServer(server.getId(), user.getId());

    verify(serverRepository, times(1)).findById(server.getId());
    verify(serverMemberRepository, times(1)).deleteAllByServerId(server.getId());
    verify(serverRepository, times(1)).delete(server);
    verify(channelRepository, times(1)).deleteAllByServerId(server.getId());
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not the server owner to delete")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotTheServerOwnerToDelete() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        when(serverRepository.findById(server.getId())).thenReturn(Optional.of(server));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> serverService.deleteServer(server.getId(), user.getId())
        );

        assertEquals("Only the server owner can perform this action!", exception.getMessage());

        verify(serverRepository, times(1)).findById(server.getId());
        verify(serverMemberRepository, never()).deleteAllByServerId(any());
        verify(serverRepository, never()).delete(any(Server.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when userId is null")
    void shouldThrowUnauthorizedExceptionWhenUserIdIsNull() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        when(serverRepository.findById(server.getId())).thenReturn(Optional.of(server));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> serverService.deleteServer(server.getId(), null)
        );

        assertEquals("Only the server owner can perform this action!", exception.getMessage());

        verify(serverRepository, times(1)).findById(server.getId());
        verify(serverMemberRepository, never()).deleteAllByServerId(server.getId());
        verify(serverRepository, never()).delete(any(Server.class));
    }
}


