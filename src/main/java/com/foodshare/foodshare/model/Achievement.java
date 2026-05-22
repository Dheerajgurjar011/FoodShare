package com.foodshare.foodshare.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity // maps this class to DB table
@Table(name = "achievements")
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto increment id
    private Long id;

    // each achievement belongs to a user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // name of badge (e.g. "First Delivery", "Top Donor")
    @Column(name = "badge_name", nullable = false)
    private String badgeName;

    // when achievement was earned
    @Column(name = "earned_at", updatable = false)
    private LocalDateTime earnedAt;

    // automatically set time before saving
    @PrePersist
    public void prePersist() {
        this.earnedAt = LocalDateTime.now();
    }

    // ─── getters and setters ───

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getBadgeName() {
        return badgeName;
    }

    public void setBadgeName(String badgeName) {
        this.badgeName = badgeName;
    }

    public LocalDateTime getEarnedAt() {
        return earnedAt;
    }

    public void setEarnedAt(LocalDateTime earnedAt) {
        this.earnedAt = earnedAt;
    }
}