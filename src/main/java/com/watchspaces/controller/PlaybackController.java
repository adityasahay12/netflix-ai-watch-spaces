
package com.watchspaces.controller;

import com.watchspaces.dto.PlaybackUpdateRequest;
import com.watchspaces.entity.PlaybackState;
import com.watchspaces.service.PlaybackService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/watch-spaces/{watchSpaceId}/playback")
public class PlaybackController {

    private final PlaybackService playbackService;

    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    @PutMapping
    public Map<String, Object> updatePlayback(
            @PathVariable Long watchSpaceId,
            @Valid @RequestBody PlaybackUpdateRequest request,
            Authentication authentication) {

        PlaybackState state = playbackService.updatePlayback(
                watchSpaceId, request, authentication);

        return Map.of(
                "message", "Playback updated successfully",
                "watchSpaceId", watchSpaceId,
                "positionSeconds", state.getPositionSeconds(),
                "playing", state.isPlaying(),
                "updatedAt", state.getUpdatedAt());
    }

    @GetMapping
    public Map<String, Object> getPlayback(
            @PathVariable Long watchSpaceId) {

        return playbackService.getPlayback(watchSpaceId);
    }
}
