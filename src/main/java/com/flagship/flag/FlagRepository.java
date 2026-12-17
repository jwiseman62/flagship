package com.flagship.flag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FlagRepository extends JpaRepository<Flag, UUID> {
    List<Flag> findByProjectIdAndArchivedFalseOrderByCreatedAtAsc(UUID projectId);
    Optional<Flag> findByProjectIdAndKey(UUID projectId, String key);
    boolean existsByProjectIdAndKey(UUID projectId, String key);
}
