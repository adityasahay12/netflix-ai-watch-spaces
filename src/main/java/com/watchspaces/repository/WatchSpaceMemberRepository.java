package com.watchspaces.repository;

import com.watchspaces.entity.WatchSpaceMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchSpaceMemberRepository
        extends JpaRepository<WatchSpaceMember, Long> {

    boolean existsByWatchSpace_IdAndUser_Id(
            Long watchSpaceId,
            Long userId);
}