
package com.watchspaces.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class PlaybackUpdateRequest {

    @NotNull(message = "Position is required")
    @Min(value = 0, message = "Position cannot be negative")
    private Long positionSeconds;

    @NotNull(message = "Playing status is required")
    private Boolean playing;

    public Long getPositionSeconds() {
        return positionSeconds;
    }

    public void setPositionSeconds(Long positionSeconds) {
        this.positionSeconds = positionSeconds;
    }

    public Boolean getPlaying() {
        return playing;
    }

    public void setPlaying(Boolean playing) {
        this.playing = playing;
    }
}
