package com.foodshare.foodshare.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ratings")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto id
    private Long id;

    // rating is linked to a food item
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    // who gave the rating (user id)
    @Column(name = "rated_by_id", nullable = false)
    private Long ratedById;

    // rating value (1 to 5)
    @Column(nullable = false)
    private int rating;

    // optional comment
    @Column(length = 500)
    private String comment;

    // when rating was created
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        // set time automatically
        this.createdAt = LocalDateTime.now();
    }

    // getters & setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Food getFood() {
        return food;
    }

    public void setFood(Food food) {
        this.food = food;
    }

    public Long getRatedById() {
        return ratedById;
    }

    public void setRatedById(Long ratedById) {
        this.ratedById = ratedById;
    }

    public int getRating() {
        return rating;
    }

    // validate rating before setting
    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}