
package com.watchspaces.controller;

import com.watchspaces.dto.JoinWatchSpaceRequest;
import com.watchspaces.entity.WatchSpaceMember;
import com.watchspaces.service.JoinWatchSpaceService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/watch-spaces")
public class JoinWatchSpaceController {

    private final JoinWatchSpaceService joinWatchSpaceService;

    public JoinWatchSpaceController(
            JoinWatchSpaceService joinWatchSpaceService) {
        this.joinWatchSpaceService = joinWatchSpaceService;
    }

    @PostMapping("/join")
    public Map<String, Object> joinWatchSpace(
            @Valid @RequestBody JoinWatchSpaceRequest request,
            Authentication authentication) {

        WatchSpaceMember member = joinWatchSpaceService.joinWatchSpace(request, authentication);

        return Map.of(
                "message", "Joined Watch Space successfully",
                "memberId", member.getId(),
                "watchSpaceId", member.getWatchSpace().getId(),
                "watchSpaceName", member.getWatchSpace().getName(),
                "username", member.getUser().getUsername(),
                "status", "JOINED");
    }
}
