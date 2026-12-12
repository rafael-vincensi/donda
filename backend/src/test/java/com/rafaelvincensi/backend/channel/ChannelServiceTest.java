package com.rafaelvincensi.backend.channel;

import com.rafaelvincensi.backend.channel.dto.CreateChannelRequestDTO;
import com.rafaelvincensi.backend.channel.dto.UpdateChannelRequestDTO;
import com.rafaelvincensi.backend.exception.MinimumChannelsException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.server.Server;
import com.rafaelvincensi.backend.server.ServerMemberRepository;
import com.rafaelvincensi.backend.server.ServerService;
import com.rafaelvincensi.backend.user.User;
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
public class ChannelServiceTest {

    @Mock
    private ServerService serverService;

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private ServerMemberRepository serverMemberRepository;

    @InjectMocks
    private ChannelService channelService;

    @Test
    @DisplayName("Should create channel successfully")
    void shouldCreateChannelSuccessfully(){
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        CreateChannelRequestDTO request = new CreateChannelRequestDTO("umbigos", ChannelType.TEXT);

        when(serverService.findById(server.getId())).thenReturn(server);
        when(channelRepository.save(any(Channel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Channel result = channelService.createChannel(server.getId(), user.getId(), request);

        assertNotNull(result);
        assertEquals("umbigos", result.getName());
        assertEquals(server, result.getServer());
        assertEquals(ChannelType.TEXT, result.getType());
        assertNotNull(result.getCreatedAt());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, times(1)).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not owner server to create channel")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotOwnerServer(){
        User randomUser = new User();
        randomUser.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        CreateChannelRequestDTO request = new CreateChannelRequestDTO("CHAT GERAL", ChannelType.TEXT);

        when(serverService.findById(server.getId())).thenReturn(server);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> channelService.createChannel(server.getId(), randomUser.getId(), request)
        );

        assertEquals("Only the server owner can perform this action", exception.getMessage());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, never()).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is null to create channel")
    void shouldThrowUnauthorizedExceptionWhenUserIsNull(){
        Server server = new Server();
        server.setId(UUID.randomUUID());

        CreateChannelRequestDTO request = new CreateChannelRequestDTO("OCTANE", ChannelType.VOICE);

        when(serverService.findById(server.getId())).thenReturn(server);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> channelService.createChannel(server.getId(), null, request)
        );

        assertEquals("Only the server owner can perform this action", exception.getMessage());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, never()).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should find channel by id successfully")
    void shouldFindChannelByIdSuccessfully() {
        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setName("ye GOAT");
        channel.setServer(server);
        channel.setType(ChannelType.VOICE);

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));

        Channel result = channelService.findById(channel.getId());

        assertNotNull(result);
        assertEquals("ye GOAT", result.getName());
        assertEquals(server, result.getServer());
        assertEquals(ChannelType.VOICE, result.getType());

        verify(channelRepository, times(1)).findById(channel.getId());
    }

    @Test
    @DisplayName("Should throw NotFoundException when channel not found by id")
    void shouldThrowNotFoundExceptionWhenChannelNotFoundById() {
        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> channelService.findById(channel.getId())
        );

        assertEquals("Channel not found!", exception.getMessage());
        verify(channelRepository, times(1)).findById(channel.getId());
    }

    @Test
    @DisplayName("Should list channels successfully")
    void shouldListChannelsSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channelOne = new Channel();
        channelOne.setId(UUID.randomUUID());
        channelOne.setName("Geral");

        Channel channelTwo = new Channel();
        channelTwo.setId(UUID.randomUUID());
        channelTwo.setName("MHW");

        List<Channel> channelList = List.of(channelOne, channelTwo);

        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);
        when(channelRepository.findAllByServerIdOrderByCreatedAtAsc(server.getId())).thenReturn(channelList);

        List<Channel> result = channelService.listChannels(server.getId(), user.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Geral", result.getFirst().getName());
        assertEquals("MHW", result.getLast().getName());

        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(channelRepository, times(1)).findAllByServerIdOrderByCreatedAtAsc(server.getId());
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not a server member to list channels")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAServerMemberToListChannels() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(false);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> channelService.listChannels(server.getId(), user.getId())
        );

        assertEquals("You are not a member of this server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
    }

    @Test
    @DisplayName("Should update channel successfully")
    void shouldUpdateChannelSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setName("OPIUM");
        channel.setServer(server);

        UpdateChannelRequestDTO request = new UpdateChannelRequestDTO("BULLY - 1");

        when(serverService.findById(server.getId())).thenReturn(server);
        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));
        when(channelRepository.save(any(Channel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Channel result = channelService.updateChannel(channel.getId(), server.getId(), user.getId(), request);

        assertNotNull(result);
        assertEquals("BULLY - 1", result.getName());
        assertEquals(server, result.getServer());
        assertNotNull(result.getUpdatedAt());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, times(1)).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when channel not found to update")
    void shouldThrowNotFoundExceptionWhenChannelNotFoundToUpdate() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        UpdateChannelRequestDTO request = new UpdateChannelRequestDTO("NITROUS");

        when(serverService.findById(server.getId())).thenReturn(server);
        when(channelRepository.findById(channel.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> channelService.updateChannel(channel.getId(), server.getId(), user.getId(), request)
        );

        assertEquals("Channel not found!", exception.getMessage());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, never()).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when channel not found in server")
    void shouldThrowNotFoundExceptionWhenChannelNotFoundInServer() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Server otherServer = new Server();
        otherServer.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(otherServer);

        UpdateChannelRequestDTO request = new UpdateChannelRequestDTO("VOICE");

        when(serverService.findById(server.getId())).thenReturn(server);
        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> channelService.updateChannel(channel.getId(), server.getId(), user.getId(), request)
        );

        assertEquals("Channel not found in this server!", exception.getMessage());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, never()).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not owner server to update channel")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotOwnerServerToUpdateChannel() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        UpdateChannelRequestDTO request = new UpdateChannelRequestDTO("Channel Orange");

        when(serverService.findById(server.getId())).thenReturn(server);
        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> channelService.updateChannel(channel.getId(), server.getId(), user.getId(), request)
        );

        assertEquals("Only the server owner can perform this action!", exception.getMessage());

        verify(serverService, times(1)).findById(server.getId());
        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, never()).save(any(Channel.class));
    }

    @Test
    @DisplayName("Should delete channel successfully")
    void shouldDeleteChannelSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));
        when(channelRepository.countByServerId(server.getId())).thenReturn(4L);

        channelService.deleteChannel(server.getId(), channel.getId(), user.getId());

        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, times(1)).countByServerId(server.getId());
        verify(channelRepository, times(1)).delete(channel);
    }

    @Test
    @DisplayName("Should throw NotFoundException when channel not found to delete")
    void shouldThrowNotFoundExceptionWhenChannelNotFoundToDelete() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Server otherServer = new Server();
        otherServer.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(otherServer);

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));
        when(channelRepository.countByServerId(server.getId())).thenReturn(6L);

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> channelService.deleteChannel(server.getId(), channel.getId(), user.getId())
        );

        assertEquals("Channel not found in this server!", exception.getMessage());

        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, times(1)).countByServerId(server.getId());
        verify(channelRepository, never()).delete(any(Channel.class));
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

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));
        when(channelRepository.countByServerId(server.getId())).thenReturn(9L);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> channelService.deleteChannel(server.getId(), channel.getId(), user.getId())
        );

        assertEquals("Only the server owner can perform this action!", exception.getMessage());

        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, times(1)).countByServerId(server.getId());
        verify(channelRepository, never()).delete(channel);
    }

    @Test
    @DisplayName("Should throw MinimumChannelsException when server has only 1 channel")
    void shouldThrowMinimumChannelsExceptionWhenServerHasOnlyOneChannel() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(user);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        when(channelRepository.findById(channel.getId())).thenReturn(Optional.of(channel));
        when(channelRepository.countByServerId(server.getId())).thenReturn(1L);

        MinimumChannelsException exception = assertThrows(
                MinimumChannelsException.class,
                () -> channelService.deleteChannel(server.getId(), channel.getId(), user.getId())
        );

        assertEquals("A server must have at least one channel!", exception.getMessage());

        verify(channelRepository, times(1)).findById(channel.getId());
        verify(channelRepository, times(1)).countByServerId(server.getId());
        verify(channelRepository, never()).delete(channel);
    }
}
