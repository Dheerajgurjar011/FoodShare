package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.model.Rating;
import com.foodshare.foodshare.repository.FoodRepository;
import com.foodshare.foodshare.repository.RatingRepository;
import com.foodshare.foodshare.enums.FoodStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository; 

    @Autowired
    private FoodRepository foodRepository;

    public Rating submitRating(Long foodId, Long ratedById, int ratingValue, String comment) {

        if (ratingRepository.findByFoodIdAndRatedById(foodId, ratedById).isPresent()) {
            throw new RuntimeException("You have already rated this food");
        }

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found"));

        // ✅ FIXED ENUM
        if (food.getStatus() != FoodStatus.COMPLETED) {
            throw new RuntimeException("Only completed food can be rated");
        }

        Rating rating = new Rating();
        rating.setFood(food);
        rating.setRatedById(ratedById);
        rating.setRating(ratingValue);
        rating.setComment(comment);

        Rating saved = ratingRepository.save(rating);

        updateFoodAverageRating(foodId);

        return saved;
    }

    private void updateFoodAverageRating(Long foodId) {

        List<Rating> ratings = ratingRepository.findByFoodId(foodId);

        if (!ratings.isEmpty()) {
            double avg = ratings.stream()
                    .mapToInt(Rating::getRating)
                    .average()
                    .orElse(0.0);

            Food food = foodRepository.findById(foodId).orElse(null);

            if (food != null) {
                food.setRating(avg);
                foodRepository.save(food);
            }
        }
    }

    public List<Rating> getRatingsByFood(Long foodId) {
        return ratingRepository.findByFoodId(foodId);
    }

    public List<Rating> getRatingsByUser(Long userId) {
        return ratingRepository.findByRatedById(userId);
    }
}