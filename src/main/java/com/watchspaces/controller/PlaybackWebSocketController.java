
package com.watchspaces.controller;

import com.watchspaces.dto.PlaybackUpdateRequest;
import com.watchspaces.entity.PlaybackState;
import com.watchspaces.service.PlaybackService;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;

import jakarta.validation.Validator;

import java.security.Principal;
import java.util.Map;

@Controller
public class PlaybackWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final PlaybackService playbackService;
    private final Validator validator;

    public PlaybackWebSocketController(
            SimpMessagingTemplate messagingTemplate,
            PlaybackService playbackService,
            Validator validator) {
        this.messagingTemplate = messagingTemplate;
        this.playbackService = playbackService;
        this.validator = validator;
    }

    @MessageMapping("/watch-spaces/{watchSpaceId}/playback")
    public void updatePlayback(
            @DestinationVariable Long watchSpaceId,
            PlaybackUpdateRequest request,
            Principal principal) {

        if (principal == null) {
            throw new AccessDeniedException("Authentication required");
        }

        if (!validator.validate(request).isEmpty()) {
            throw new IllegalArgumentException("Invalid playback data");
        }

        org.springframework.security.authentication.UsernamePasswordAuthenticationToken authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                principal.getName(), null, java.util.Collections.emptyList());

        PlaybackState state = playbackService.updatePlayback(
                watchSpaceId, request, authentication);
        Map<String, Object> response = Map.of(
                "watchSpaceId", watchSpaceId,
                "positionSeconds", state.getPositionSeconds(),
                "playing", state.isPlaying(),
                "updatedAt", state.getUpdatedAt());

        messagingTemplate.convertAndSend(
                "/topic/watch-spaces/" + watchSpaceId + "/playback",
                (Object) response);
    }
}
