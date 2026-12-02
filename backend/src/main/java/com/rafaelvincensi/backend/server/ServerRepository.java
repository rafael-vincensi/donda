package com.rafaelvincensi.backend.server;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServerRepository extends JpaRepository<Server, UUID> {

    Optional<Server> findByInviteCode(String inviteCode);
    boolean existsByInviteCode(String inviteCode);
    List<Server> findAllByOwnerId(UUID ownerId);
    long countByOwnerId(UUID ownerId);
}
