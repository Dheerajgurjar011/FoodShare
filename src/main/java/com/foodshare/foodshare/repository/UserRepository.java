package com.foodshare.foodshare.repository;

import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.enums.UserStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ================= AUTH =================

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // ================= FILTER =================

    // ✅ ENUM-based role
    List<User> findByRole(UserRole role);

    // ✅ ENUM-based status
    List<User> findByStatus(UserStatus status);

    // ================= LEADERBOARD =================

    List<User> findTop10ByRoleOrderByTotalDonationsDesc(UserRole role);

    List<User> findTop10ByRoleOrderByTotalDeliveriesDesc(UserRole role);

    // ================= COUNT =================

    long countByRole(UserRole role);

    long countByStatus(UserStatus status);
}