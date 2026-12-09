package com.watchspaces.repository;

import com.watchspaces.entity.WatchSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WatchSpaceRepository extends JpaRepository<WatchSpace, Long> {

    Optional<WatchSpace> findByInviteCode(String inviteCode);

    boolean existsByInviteCode(String inviteCode);
}