package com.watchspaces.service;

import com.watchspaces.dto.CreateWatchSpaceRequest;
import com.watchspaces.entity.User;
import com.watchspaces.entity.WatchSpace;
import com.watchspaces.repository.UserRepository;
import com.watchspaces.repository.WatchSpaceRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WatchSpaceService {

    private final WatchSpaceRepository watchSpaceRepository;
    private final UserRepository userRepository;

    public WatchSpaceService(
            WatchSpaceRepository watchSpaceRepository,
            UserRepository userRepository) {
        this.watchSpaceRepository = watchSpaceRepository;
        this.userRepository = userRepository;
    }

    public WatchSpace createWatchSpace(
            CreateWatchSpaceRequest request,
            Authentication authentication) {

        User host = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        WatchSpace watchSpace = new WatchSpace();

        watchSpace.setName(request.getName().trim());
        watchSpace.setHost(host);
        watchSpace.setInviteCode(generateInviteCode());

        return watchSpaceRepository.save(watchSpace);
    }

    private String generateInviteCode() {
        String code;

        do {
            code = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase();
        } while (watchSpaceRepository.existsByInviteCode(code));

        return code;
    }
}