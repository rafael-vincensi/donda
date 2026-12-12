package com.rafaelvincensi.backend.channel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChannelRepository extends JpaRepository<Channel, UUID> {

    List<Channel> findAllByServerId(UUID serverId);
    List<Channel> findAllByServerIdOrderByCreatedAtAsc(UUID serverId);
    void deleteAllByServerId(UUID serverId);
    long countByServerId(UUID serverId);
}
