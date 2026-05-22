package com.foodshare.foodshare.repository;

import com.foodshare.foodshare.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    // get all ratings for a food item
    List<Rating> findByFoodId(Long foodId);

    // get all ratings given by a user
    List<Rating> findByRatedById(Long ratedById);

    // ✅ SECURITY FIX: check if user already rated this food
    Optional<Rating> findByFoodIdAndRatedById(Long foodId, Long ratedById);
}