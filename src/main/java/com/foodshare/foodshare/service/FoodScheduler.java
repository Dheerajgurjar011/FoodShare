package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.repository.FoodRepository;
import com.foodshare.foodshare.enums.FoodStatus; // ✅ IMPORT ENUM

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FoodScheduler {

    @Autowired
    private FoodRepository foodRepository;

    // runs every 30 minutes
    @Scheduled(fixedRate = 1800000)
    public void handleExpiredFoods() {

        System.out.println("Checking expired foods...");

        // ✅ ENUM FIX
        List<Food> foods = foodRepository.findByStatus(FoodStatus.AVAILABLE);

        LocalDateTime now = LocalDateTime.now();

        for (Food food : foods) {

            boolean isExpired = false;

            // PRIORITY 1: expiryTime
            if (food.getExpiryTime() != null) {
                if (food.getExpiryTime().isBefore(now)) {
                    isExpired = true;
                }
            }
            // PRIORITY 2: fallback
            else if (food.getAvailableDate() != null && food.getAvailableTime() != null) {

                LocalDateTime availableDateTime = LocalDateTime.of(
                        food.getAvailableDate(),
                        food.getAvailableTime()
                );

                if (availableDateTime.isBefore(now)) {
                    isExpired = true;
                }
            }
            // skip invalid data
            else {
                continue;
            }

            if (isExpired) {
                System.out.println("Marking expired: " + food.getFoodName());

                // ✅ ENUM FIX
                food.setStatus(FoodStatus.EXPIRED);

                foodRepository.save(food);
            }
        }

        System.out.println("Expiry check complete.");
    }
}