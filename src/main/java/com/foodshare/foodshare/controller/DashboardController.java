package com.foodshare.foodshare.controller;

import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.service.AchievementService;
import com.foodshare.foodshare.service.FoodService;
import com.foodshare.foodshare.service.UserService;

import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.enums.FoodStatus;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private FoodService foodService;

    @Autowired
    private AchievementService achievementService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        // ✅ ENUM FIX
        if (user.getRole() == UserRole.ADMIN) {

            model.addAttribute("totalUsers", userService.getAllUsers().size());
            model.addAttribute("totalFoods", foodService.getAllFoods().size());
            model.addAttribute("recentFoods", foodService.getAllFoods());

        } 
        else if (user.getRole() == UserRole.DONOR) {

            model.addAttribute("myFoods", foodService.getFoodsByDonor(user.getId()));

        } 
        else if (user.getRole() == UserRole.NGO ||
                 user.getRole() == UserRole.VOLUNTEER) {

            model.addAttribute("availableFoods", foodService.getAvailableFoods());
            model.addAttribute("inProgressFoods", foodService.getInProgressFoodsByVolunteer(user.getId()));
            
            // Stats for NGO
            model.addAttribute("ngoTotalAvailable", foodService.getAvailableFoods().size());
            
            long ngoInProgress = foodService.getInProgressFoodsByVolunteer(user.getId()).size();
            model.addAttribute("ngoInProgress", ngoInProgress);
            
            long ngoDelivered = foodService.getAllFoods().stream()
                .filter(f -> f.getStatus() == FoodStatus.COMPLETED && user.getId().equals(f.getClaimedById()))
                .count();
            model.addAttribute("ngoDelivered", ngoDelivered);
            
            model.addAttribute("ngoTotalClaimed", ngoInProgress + ngoDelivered);
            
            // Completed foods
            java.util.List<com.foodshare.foodshare.model.Food> completedFoods = foodService.getAllFoods().stream()
                .filter(f -> f.getStatus() == FoodStatus.COMPLETED && user.getId().equals(f.getClaimedById()))
                .collect(java.util.stream.Collectors.toList());
            model.addAttribute("completedFoods", completedFoods);
        }

        return "dashboard";
    }

    @GetMapping("/analytics")
    public String analytics(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        // ✅ ENUM FIX
        if (user == null || user.getRole() != UserRole.ADMIN) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalFoods", foodService.getAllFoods().size());

        // ✅ ENUM FIX
        long totalDeliveries = foodService.getAllFoods()
                .stream()
                .filter(f -> f.getStatus() == FoodStatus.COMPLETED)
                .count();

        model.addAttribute("totalDeliveries", totalDeliveries);

        // ✅ ENUM FIX
        model.addAttribute("donorCount", userService.getUsersByRole(UserRole.DONOR).size());
        model.addAttribute("ngoCount", userService.getUsersByRole(UserRole.NGO).size());
        model.addAttribute("volunteerCount", userService.getUsersByRole(UserRole.VOLUNTEER).size());

        // ✅ ENUM FIX
        long availableCount = foodService.getAllFoods()
                .stream().filter(f -> f.getStatus() == FoodStatus.AVAILABLE).count();

        long claimedCount = foodService.getAllFoods()
                .stream().filter(f -> f.getStatus() == FoodStatus.IN_PROGRESS).count();

        long deliveredCount = foodService.getAllFoods()
                .stream().filter(f -> f.getStatus() == FoodStatus.COMPLETED).count();

        model.addAttribute("availableCount", availableCount);
        model.addAttribute("claimedCount", claimedCount);
        model.addAttribute("deliveredCount", deliveredCount);

        return "analytics";
    }

    @GetMapping("/leaderboard")
    public String leaderboard(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("topDonors", userService.getTopDonors());
        model.addAttribute("topVolunteers", userService.getTopVolunteers());

        return "leaderboard";
    }

    @GetMapping("/achievements")
    public String achievements(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("achievements",
                achievementService.getUserAchievements(user.getId()));

        return "achievements";
    }
}