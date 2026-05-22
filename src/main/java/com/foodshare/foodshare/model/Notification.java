package com.foodshare.foodshare.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.foodshare.foodshare.enums.NotificationType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto id
    private Long id;

    // notification belongs to a user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // message shown to user
    @Column(nullable = false, length = 500)
    private String message;

    // type of notification (INFO, ALERT, SUCCESS)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    // read/unread status
    @Column(name = "is_read", nullable = false)
    private boolean isRead = false;

    // when notification was created
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        // set time automatically
        this.createdAt = LocalDateTime.now();
    }

    // ─── Getters and Setters ───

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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
