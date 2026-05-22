package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.repository.UserRepository;
import com.foodshare.foodshare.repository.FoodRepository;
import com.foodshare.foodshare.enums.FoodStatus;
import com.foodshare.foodshare.enums.NotificationType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FoodService {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private EmailService emailService;

    // ================= ADD FOOD =================
    public Food addFood(Food food) {

        if (food.getAvailableDate() != null && food.getAvailableTime() != null) {
            LocalDateTime availableDateTime = LocalDateTime.of(
                    food.getAvailableDate(),
                    food.getAvailableTime()
            );

            food.setExpiryTime(availableDateTime.plusHours(4));
        }

        // ✅ DEFAULT STATUS
        food.setStatus(FoodStatus.AVAILABLE);
        food.setCreatedAt(LocalDateTime.now());
        Food savedFood = foodRepository.save(food);

        // ================= EMAIL NOTIFICATION =================
        try {
            User donor = userRepository.findById(food.getAddedById()).orElse(null);
            if (donor != null) {
                emailService.sendFoodDonationCreatedEmail(donor, food);
            }
        } catch (Exception e) {
            System.err.println("Failed to send donation creation email: " + e.getMessage());
        }

        return savedFood;
    }

    // ================= FETCH =================
    public List<Food> getAllFoods() {
        return foodRepository.findAll();
    }

    public List<Food> getAvailableFoods() {
        return foodRepository.findByStatus(FoodStatus.AVAILABLE);
    }

    public List<Food> getFoodsByDonor(Long donorId) {
        return foodRepository.findByAddedById(donorId);
    }

    // Fixed method name here
    public List<Food> getInProgressFoodsByVolunteer(Long volunteerId) {
        return foodRepository.findByClaimedByIdAndStatus(volunteerId, FoodStatus.IN_PROGRESS);
    }

    public Optional<Food> getFoodById(Long id) {
        return foodRepository.findById(id);
    }

    // ================= CLAIM =================
    @Transactional
    public Food claimFood(Long foodId, Long volunteerId, String volunteerName) {

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        if (food.getStatus() != FoodStatus.AVAILABLE) {
            throw new RuntimeException("Food is not available");
        }

        food.setStatus(FoodStatus.IN_PROGRESS);
        food.setClaimedById(volunteerId);
        food.setClaimedByName(volunteerName);
        food.setClaimedAt(LocalDateTime.now());

        Food savedFood = foodRepository.save(food);

        // ================= NOTIFICATION =================
        try {
            if (food.getAddedById() != null) {
                notificationService.createNotification(
                        food.getAddedById(),
                        "Your food has been claimed by " + volunteerName,
                        NotificationType.INFO
                );
            }
        } catch (Exception e) {
            System.out.println("Notification failed: " + e.getMessage());
        }

        // ================= EMAIL TO DONOR =================
        try {
            if (food.getAddedById() != null) {
                userRepository.findById(food.getAddedById()).ifPresent(donor -> {
                    emailService.sendFoodClaimedEmail(donor.getEmail(), donor.getName(), volunteerName);
                });
            }
        } catch (Exception e) {
            System.err.println("Claim email failed: " + e.getMessage());
        }

        return savedFood;
    }
    // ================= MARK DELIVERED =================
    @Transactional
    public Food markDelivered(Long foodId, String imagePath) {

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        food.setStatus(FoodStatus.COMPLETED);
        food.setDeliveryImagePath(imagePath);
        food.setDeliveredAt(LocalDateTime.now());

        Food saved = foodRepository.save(food);

        // increment volunteer deliveries
        if (food.getClaimedById() != null) {
            userRepository.findById(food.getClaimedById()).ifPresent(user -> {
                user.setTotalDeliveries(user.getTotalDeliveries() + 1);
                userRepository.save(user);
            });
        }

        // ================= NOTIFY DONOR =================
        try {
            if (food.getAddedById() != null) {
                notificationService.createNotification(
                        food.getAddedById(),
                        "Your food has been successfully delivered",
                        NotificationType.SUCCESS
                );
            }
        } catch (Exception e) {
            System.out.println("Notification failed: " + e.getMessage());
        }

        // ================= EMAIL TO DONOR =================
        try {
            if (food.getAddedById() != null) {
                userRepository.findById(food.getAddedById()).ifPresent(donor -> {
                    emailService.sendFoodDeliveredEmail(donor.getEmail(), donor.getName());
                });
            }
        } catch (Exception e) {
            System.err.println("Delivery email failed: " + e.getMessage());
        }

        // ================= NOTIFY VOLUNTEER =================
        try {
            if (food.getClaimedById() != null) {
                notificationService.createNotification(
                        food.getClaimedById(),
                        "Delivery completed! You earned points.",
                        NotificationType.SUCCESS
                );
            }
        } catch (Exception e) {
            System.out.println("Notification failed: " + e.getMessage());
        }

        return saved;
    }
    // ================= QUALITY =================
    public Food updateQualityStatus(Long foodId, String qualityStatus, String note) {

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        // keep as String (for now)
        food.setQualityStatus(qualityStatus);
        food.setQualityNote(note);

        return foodRepository.save(food);
    }

    // ================= RATING =================
    public Food rateFood(Long foodId, Double rating) {

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        food.setRating(rating);

        return foodRepository.save(food);
    }

    // ================= DELETE =================
    public void deleteFood(Long foodId) {
        foodRepository.deleteById(foodId);
    }
}