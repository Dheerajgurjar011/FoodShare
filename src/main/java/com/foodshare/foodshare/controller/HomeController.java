package com.foodshare.foodshare.controller;

import com.foodshare.foodshare.service.FoodService;
import com.foodshare.foodshare.service.UserService;
import com.foodshare.foodshare.enums.FoodStatus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute("availableFoods", foodService.getAvailableFoods());

        model.addAttribute("totalFoods", foodService.getAllFoods().size());
        model.addAttribute("totalUsers", userService.getAllUsers().size());

        // ✅ FIXED ENUM
        model.addAttribute("totalDeliveries", foodService.getAllFoods()
                .stream()
                .filter(f -> f.getStatus() == FoodStatus.COMPLETED)
                .count());

        model.addAttribute("totalCities", 12);

        return "index";
    }
}