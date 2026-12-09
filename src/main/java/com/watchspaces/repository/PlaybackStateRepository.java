package com.watchspaces.repository;

import com.watchspaces.entity.PlaybackState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlaybackStateRepository
        extends JpaRepository<PlaybackState, Long> {

    Optional<PlaybackState> findByWatchSpace_Id(Long watchSpaceId);
}