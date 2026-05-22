package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.Achievement;
import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.repository.AchievementRepository;
import com.foodshare.foodshare.repository.UserRepository;
import com.foodshare.foodshare.enums.NotificationType; // ✅ IMPORT ADDED
import com.foodshare.foodshare.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AchievementService {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    // check user stats and award badges
    public void checkAndAwardBadges(Long userId) {

        // get user safely
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int deliveries = user.getTotalDeliveries();

        // badge rules
        if (deliveries >= 1) {
            awardBadgeIfNotExists(user, "First Delivery 🏅");
        }

        if (deliveries >= 10) {
            awardBadgeIfNotExists(user, "10 Deliveries Done 🏅");
        }

        if (deliveries >= 50) {
            awardBadgeIfNotExists(user, "50 Deliveries Hero 🏅");
        }

        if (deliveries >= 100) {
            awardBadgeIfNotExists(user, "100 Deliveries Legend 🏅");
        }
    }

    // create badge only if not already assigned
    private void awardBadgeIfNotExists(User user, String badgeName) {

        // 🔐 SECURITY: prevent duplicate badges
        if (!achievementRepository.existsByUser_IdAndBadgeName(user.getId(), badgeName)) {

            Achievement achievement = new Achievement();
            achievement.setUser(user);
            achievement.setBadgeName(badgeName);

            achievementRepository.save(achievement);

            try {
                // ✅ ENUM FIX HERE
                notificationService.createNotification(
                        user.getId(),
                        "Congratulations! You earned a new badge: " + badgeName,
                        NotificationType.SUCCESS
                );
            } catch (Exception e) {
                // log error (optional)
                System.out.println("Notification failed: " + e.getMessage());
            }
        }
    }

    // get all achievements for user
    public List<Achievement> getUserAchievements(Long userId) {

        // 🔐 SECURITY: ensure user exists
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return achievementRepository.findByUser_IdOrderByEarnedAtDesc(userId);
    }
}