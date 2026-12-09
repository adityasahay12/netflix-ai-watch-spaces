package com.watchspaces.controller;

import com.watchspaces.dto.CreateWatchSpaceRequest;
import com.watchspaces.entity.WatchSpace;
import com.watchspaces.service.WatchSpaceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/watch-spaces")
public class WatchSpaceController {

    private final WatchSpaceService watchSpaceService;

    public WatchSpaceController(WatchSpaceService watchSpaceService) {
        this.watchSpaceService = watchSpaceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createWatchSpace(
            @Valid @RequestBody CreateWatchSpaceRequest request,
            Authentication authentication) {

        WatchSpace watchSpace = watchSpaceService.createWatchSpace(request, authentication);

        return Map.of(
                "message", "Watch Space created successfully",
                "id", watchSpace.getId(),
                "name", watchSpace.getName(),
                "inviteCode", watchSpace.getInviteCode(),
                "status", watchSpace.getStatus(),
                "host", watchSpace.getHost().getUsername());
    }
}