package com.foodshare.foodshare.repository;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.enums.FoodStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    // ================= STATUS =================

    // ✅ ENUM-based
    List<Food> findByStatus(FoodStatus status);

    // ================= USER RELATION =================

    List<Food> findByAddedById(Long addedById);

    List<Food> findByClaimedById(Long claimedById);

    List<Food> findByClaimedByIdAndStatus(Long claimedById, FoodStatus status);

    // ================= FILTER =================

    // (keep as String for now)
    List<Food> findByFoodType(String foodType);

    List<Food> findByQualityStatus(String qualityStatus);

    // ================= SPECIAL =================

    List<Food> findByExpiryTimeIsNull();
}