package com.foodshare.foodshare.repository;

import com.foodshare.foodshare.model.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    // get all achievements of a user (latest first)
    List<Achievement> findByUser_IdOrderByEarnedAtDesc(Long userId);

    // check if user already has a badge
    boolean existsByUser_IdAndBadgeName(Long userId, String badgeName);
}