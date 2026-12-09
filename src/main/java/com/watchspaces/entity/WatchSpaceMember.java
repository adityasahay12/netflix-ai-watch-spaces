
package com.watchspaces.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "watch_space_members", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "watch_space_id", "user_id" })
})
public class WatchSpaceMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watch_space_id", nullable = false)
    private WatchSpace watchSpace;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "DATETIME")
    private LocalDateTime joinedAt = LocalDateTime.now();

    public WatchSpaceMember() {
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
