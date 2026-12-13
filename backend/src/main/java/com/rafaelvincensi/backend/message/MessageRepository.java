package com.rafaelvincensi.backend.message;

import com.rafaelvincensi.backend.channel.Channel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    Page<Message> findAllByChannelIdOrderByCreatedAtDesc(UUID channelId, Pageable pageable);
    void deleteAllByChannelId(UUID channelId);
    UUID channel(Channel channel);
    void deleteAllByChannelServerId(UUID serverId);
}
