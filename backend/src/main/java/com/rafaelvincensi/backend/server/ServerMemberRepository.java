package com.rafaelvincensi.backend.server;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServerMemberRepository extends JpaRepository<ServerMember, UUID> {

    boolean existsByServerIdAndUserId(UUID serverId, UUID userId);
    Optional<ServerMember> findByServerIdAndUserId(UUID serverId, UUID userId);
    long countByServerId(UUID serverId);
    List<ServerMember> findAllByUserId(UUID userId);
    List<ServerMember> findAllByServerId(UUID serverId);
    void deleteAllByServerId(UUID serverId);
}

