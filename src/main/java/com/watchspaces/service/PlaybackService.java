
package com.watchspaces.service;

import com.watchspaces.dto.PlaybackUpdateRequest;
import com.watchspaces.entity.PlaybackState;
import com.watchspaces.entity.User;
import com.watchspaces.entity.WatchSpace;
import com.watchspaces.repository.PlaybackStateRepository;
import com.watchspaces.repository.UserRepository;
import com.watchspaces.repository.WatchSpaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class PlaybackService {

    private final PlaybackStateRepository playbackRepository;
    private final WatchSpaceRepository watchSpaceRepository;
    private final UserRepository userRepository;

    public PlaybackService(
            PlaybackStateRepository playbackRepository,
            WatchSpaceRepository watchSpaceRepository,
            UserRepository userRepository) {
        this.playbackRepository = playbackRepository;
        this.watchSpaceRepository = watchSpaceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PlaybackState updatePlayback(
            Long watchSpaceId,
            PlaybackUpdateRequest request,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        WatchSpace watchSpace = watchSpaceRepository.findById(watchSpaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Watch Space not found"));

        if (!watchSpace.getHost().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the host can control playback");
        }

        PlaybackState state = playbackRepository
                .findByWatchSpace_Id(watchSpaceId)
                .orElseGet(PlaybackState::new);

        state.setWatchSpace(watchSpace);
        state.setPositionSeconds(request.getPositionSeconds());
        state.setPlaying(request.getPlaying());
        state.setUpdatedAt(LocalDateTime.now());

        return playbackRepository.save(state);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPlayback(Long watchSpaceId) {

        PlaybackState state = playbackRepository
                .findByWatchSpace_Id(watchSpaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Playback state not found"));

        return Map.of(
                "watchSpaceId", watchSpaceId,
                "positionSeconds", state.getPositionSeconds(),
                "playing", state.isPlaying(),
                "updatedAt", state.getUpdatedAt());
    }
}
