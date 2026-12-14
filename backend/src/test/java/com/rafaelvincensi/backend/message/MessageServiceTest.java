package com.rafaelvincensi.backend.message;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelService;
import com.rafaelvincensi.backend.channel.ChannelType;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.exception.VoiceChannelTextMessageException;
import com.rafaelvincensi.backend.server.Server;
import com.rafaelvincensi.backend.server.ServerMemberRepository;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ChannelService channelService;

    @Mock
    private UserService userService;

    @Mock
    private ServerMemberRepository serverMemberRepository;

    @InjectMocks
    private MessageService messageService;

    @Test
    @DisplayName("Should send message successfully")
    void shouldSendMessageSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);
        channel.setType(ChannelType.TEXT);

        String message = " can we get much higher? ";

        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);
        when(userService.findUserById(user.getId())).thenReturn(user);
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Message result = messageService.sendMessage(channel.getId(), user.getId(), message);

        assertNotNull(result);
        assertEquals(server, result.getChannel().getServer());
        assertEquals(channel, result.getChannel());
        assertEquals(ChannelType.TEXT, result.getChannel().getType());
        assertEquals(user, result.getAuthor());
        assertEquals("can we get much higher?", result.getContent());
        assertNotNull(result.getCreatedAt());

        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(userService, times(1)).findUserById(user.getId());
        verify(messageRepository, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when content is null")
    void shouldThrowIllegalArgumentExceptionWhenContentIsNull() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> messageService.sendMessage(channel.getId(), user.getId(), null)
        );

        assertEquals("The message content cannot be empty or contain only spaces!", exception.getMessage());

       verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when message content is blank")
    void shouldThrowIllegalArgumentExceptionWhenMessageContentIsBlank() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());

        String message = "       ";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> messageService.sendMessage(channel.getId(), user.getId(), message)
        );

        assertEquals("The message content cannot be empty or contain only spaces!", exception.getMessage());

        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not a server member to send message")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAServerMemberToSendMessage() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        String message = "sometimes you gotta close a door to open a window";

        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(false);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> messageService.sendMessage(channel.getId(), user.getId(), message)
        );

        assertEquals("You are not a member of this server!", exception.getMessage());

        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw VoiceChannelTextMessageException when user attempts to send text in a voice channel")
    void shouldThrowVoiceChannelTextMessageExceptionWhenUserAttemptsToSendTextInAVoiceChannel() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);
        channel.setType(ChannelType.VOICE);

        String message = "find some time to do something";

        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);
        when(userService.findUserById(user.getId())).thenReturn(user);

        VoiceChannelTextMessageException exception = assertThrows(
                VoiceChannelTextMessageException.class,
                () -> messageService.sendMessage(channel.getId(), user.getId(), message)
        );

        assertEquals("You cannot send text messages in voice channels!", exception.getMessage());

        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(userService, times(1)).findUserById(user.getId());
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should find message by id successfully")
    void shouldFindMessageByIdSuccessfully() {
        User author = new User();
        author.setId(UUID.randomUUID());

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setAuthor(author);
        message.setContent("i know you want to cry all night");

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));

        Message result = messageService.findById(message.getId());

        assertNotNull(result);
        assertEquals(author, result.getAuthor());
        assertEquals("i know you want to cry all night", result.getContent());

        verify(messageRepository, times(1)).findById(message.getId());
    }

    @Test
    @DisplayName("Should throw NotFoundException when message not found")
    void shouldThrowNotFoundExceptionWhenMessageNotFound() {
        Message message = new Message();
        message.setId(UUID.randomUUID());

        when(messageRepository.findById(message.getId())).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> messageService.findById(message.getId())
        );

        assertEquals("Message not found!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
    }

    @Test
    @DisplayName("Should update message successfully")
    void shouldUpdateMessageSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setContent("burnin like a candlelight");
        message.setChannel(channel);
        message.setAuthor(user);

        String newContent = "FUK SUMN";

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(messageRepository.save(any(Message.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Message result = messageService.updateMessage(channel.getId(), user.getId(), message.getId(), newContent);

        assertNotNull(result);
        assertEquals("FUK SUMN", result.getContent());
        assertEquals(user, result.getAuthor());
        assertNotNull(result.getUpdatedAt());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(messageRepository, times(1)).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when message not found in channel")
    void shouldThrowNotFoundExceptionWhenMessageNotFoundInChannel() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Channel otherChannel = new Channel();
        otherChannel.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(otherChannel);
        message.setContent("wokeuplikethis");

        String newContent = "thinkin bout you";

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> messageService.updateMessage(channel.getId(), user.getId(), message.getId(), newContent)
        );

        assertEquals("Message not found in this channel!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not the message owner")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotTheMessageOwner() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User ownerMessage = new User();
        ownerMessage.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(channel);
        message.setAuthor(ownerMessage);
        message.setContent("runaway");

        String newContent = "IFHY";

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> messageService.updateMessage(channel.getId(), user.getId(), message.getId(), newContent)
        );

        assertEquals("You can only edit your own messages!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(messageRepository, never()).save(any(Message.class));
    }

    @Test
    @DisplayName("Should return paged messages successfully")
    void shouldReturnPagedMessagesSuccessfully() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Pageable pageable = PageRequest.of(0, 50);

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Message message1 = new Message();
        Message message2 = new Message();
        Page<Message> page = new PageImpl<>(List.of(message1, message2), pageable, 2);

        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);
        when(messageRepository.findAllByChannelIdOrderByCreatedAtDesc(channel.getId(), pageable)).thenReturn(page);

        Page<Message> result = messageService.listMessages(channel.getId(), user.getId(), pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(2, result.getTotalElements());
        assertEquals(0, result.getNumber());

        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, times(1)).findAllByChannelIdOrderByCreatedAtDesc(channel.getId(), pageable);
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not a member server to list messages")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAMemberServerToListMessages() {
        User user = new User();
        user.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Pageable pageable = PageRequest.of(0, 50);
        Message message1 = new Message();
        Message message2 = new Message();
        Page<Message> page = new PageImpl<>(List.of(message1, message2), pageable, 2);

        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(false);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> messageService.listMessages(channel.getId(), user.getId(), pageable)
        );

        assertEquals("You are not a member of this server!", exception.getMessage());

        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
    }

    @Test
    @DisplayName("Should delete message successfully")
    void shouldDeleteMessageSuccessfully() {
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

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(channel);
        message.setAuthor(user);
        message.setContent("Pyramids");

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);

        messageService.deleteMessage(user.getId(), channel.getId(), message.getId());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, times(1)).delete(message);
    }

    @Test
    @DisplayName("Should delete message successfully by server owner")
    void shouldDeleteMessageSuccessfullyByServerOwner() {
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

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(channel);
        message.setAuthor(user);
        message.setContent("come back to earth");

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), owner.getId())).thenReturn(true);

        messageService.deleteMessage(owner.getId(), channel.getId(), message.getId());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), owner.getId());
        verify(messageRepository, times(1)).delete(message);
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not a member server member to delete message")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotAMemberServerToDeleteMessage() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User authorMessage = new User();
        authorMessage.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(channel);
        message.setAuthor(authorMessage);

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(false);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> messageService.deleteMessage(user.getId(), channel.getId(), message.getId())
        );

        assertEquals("You are not a member of this server!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, never()).delete(any(Message.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when message not found in channel to delete")
    void shouldThrowNotFoundExceptionWhenMessageNotFoundInChannelToDelete() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Channel otherChannel = new Channel();
        otherChannel.setId(UUID.randomUUID());
        otherChannel.setServer(server);

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setAuthor(otherUser);
        message.setChannel(otherChannel);

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> messageService.deleteMessage(user.getId(), channel.getId(), message.getId())
        );

        assertEquals("Message not found in this channel!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, never()).delete(any(Message.class));
    }

    @Test
    @DisplayName("Should throw UnauthorizedException when user is not owner server or owner of message to delete")
    void shouldThrowUnauthorizedExceptionWhenUserIsNotOwnerServerIrOwnerOfMessageToDelete() {
        User user = new User();
        user.setId(UUID.randomUUID());

        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Server server = new Server();
        server.setId(UUID.randomUUID());
        server.setOwner(owner);

        Channel channel = new Channel();
        channel.setId(UUID.randomUUID());
        channel.setServer(server);

        Message message = new Message();
        message.setId(UUID.randomUUID());
        message.setChannel(channel);
        message.setAuthor(otherUser);

        when(messageRepository.findById(message.getId())).thenReturn(Optional.of(message));
        when(channelService.findById(channel.getId())).thenReturn(channel);
        when(serverMemberRepository.existsByServerIdAndUserId(server.getId(), user.getId())).thenReturn(true);

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> messageService.deleteMessage(user.getId(), channel.getId(), message.getId())
        );

        assertEquals("You can only delete your own messages!", exception.getMessage());

        verify(messageRepository, times(1)).findById(message.getId());
        verify(channelService, times(1)).findById(channel.getId());
        verify(serverMemberRepository, times(1)).existsByServerIdAndUserId(server.getId(), user.getId());
        verify(messageRepository, never()).delete(any(Message.class));
    }

    }
