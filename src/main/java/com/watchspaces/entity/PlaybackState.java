
package com.watchspaces.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "playback_states")
public class PlaybackState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watch_space_id", nullable = false, unique = true)
    private WatchSpace watchSpace;

    @Column(nullable = false)
    private Long positionSeconds = 0L;

    @Column(nullable = false)
    private boolean playing = false;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public PlaybackState() {
    }

    public Long getId() {
        return id;
    }

    public WatchSpace getWatchSpace() {
        return watchSpace;
    }

    public void setWatchSpace(WatchSpace watchSpace) {
        this.watchSpace = watchSpace;
    }

    public Long getPositionSeconds() {
        return positionSeconds;
    }

    public void setPositionSeconds(Long positionSeconds) {
        this.positionSeconds = positionSeconds;
    }

    public boolean isPlaying() {
        return playing;
    }

    public void setPlaying(boolean playing) {
        this.playing = playing;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
