package com.rafaelvincensi.backend.channel;

import com.rafaelvincensi.backend.channel.dto.CreateChannelRequestDTO;
import com.rafaelvincensi.backend.server.Server;
import com.rafaelvincensi.backend.server.ServerService;
import com.rafaelvincensi.backend.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChannelServiceTest {

    @Mock
    private ServerService serverService;

    @Mock
    private ChannelRepository channelRepository;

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

}
