package com.foodshare.foodshare.controller;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.service.AchievementService;
import com.foodshare.foodshare.service.FoodService;
import com.foodshare.foodshare.service.RatingService;
import com.foodshare.foodshare.service.UserService;
import com.foodshare.foodshare.enums.UserRole;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class FoodController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private UserService userService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private AchievementService achievementService;

    private final String UPLOAD_DIR = "uploads/";
    
    @Autowired
    private com.foodshare.foodshare.repository.UserRepository userRepository;

    @GetMapping("/setup-qa")
    @ResponseBody
    public String setupQaData() {
        if (!userRepository.existsByEmail("qa_donor@gmail.com")) {
            User donor = new User();
            donor.setName("QA Donor");
            donor.setEmail("qa_donor@gmail.com");
            donor.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("Password@123"));
            donor.setRole(UserRole.DONOR);
            donor.setStatus(com.foodshare.foodshare.enums.UserStatus.APPROVED);
            donor.setVerified(true);
            donor.setPhone("1111111111");
            userRepository.save(donor);
        }
        
        if (!userRepository.existsByEmail("qa_vol@gmail.com")) {
            User vol = new User();
            vol.setName("QA Volunteer");
            vol.setEmail("qa_vol@gmail.com");
            vol.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("Password@123"));
            vol.setRole(UserRole.VOLUNTEER);
            vol.setStatus(com.foodshare.foodshare.enums.UserStatus.APPROVED);
            vol.setVerified(true);
            vol.setPhone("2222222222");
            userRepository.save(vol);
        }
        
        User donor = userRepository.findByEmail("qa_donor@gmail.com").get();
        Food food = new Food();
        food.setFoodName("QA Test Pizza");
        food.setFoodType("VEG");
        food.setServings(5);
        food.setQuantity("5");
        food.setLocation("QA Testing Center");
        food.setContact("1111111111");
        food.setAvailableDate(java.time.LocalDate.now().plusDays(1));
        food.setAvailableTime(java.time.LocalTime.of(12, 0));
        food.setStatus(com.foodshare.foodshare.enums.FoodStatus.AVAILABLE);
        food.setTermsAccepted(true);
        food.setAddedById(donor.getId());
        food.setAddedByName(donor.getName());
        food.setAddedByRole(donor.getRole());
        foodService.addFood(food);
        
        return "QA Data Setup Complete. You can login with qa_vol@gmail.com / Password@123";
    }

    // ================= ADD FOOD =================

    @GetMapping("/addFood")
    public String showAddFoodForm(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null || user.getRole() != UserRole.DONOR) {
            return "redirect:/login";
        }

        model.addAttribute("food", new Food());
        model.addAttribute("user", user);

        return "addFood";
    }

    @PostMapping("/addFood")
    public String addFood(@Valid @ModelAttribute Food food,
                          BindingResult bindingResult,
                          @RequestParam(value = "foodImage", required = false) MultipartFile foodImage,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .findFirst()
                    .orElse("Please fill all fields correctly");

            redirectAttributes.addFlashAttribute("error", errorMessage);
            return "redirect:/addFood";
        }

        User user = (User) session.getAttribute("user");

        if (user != null && user.getRole() == UserRole.DONOR) {

            try {
                if (foodImage != null && !foodImage.isEmpty()) {
                    String originalFilename = foodImage.getOriginalFilename();
                    String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

                    if (!fileExtension.equals(".jpg") && !fileExtension.equals(".jpeg") &&
                        !fileExtension.equals(".png") && !fileExtension.equals(".webp") &&
                        !fileExtension.equals(".heic") && !fileExtension.equals(".heif")) {
                        redirectAttributes.addFlashAttribute("error", "Only image files allowed!");
                        return "redirect:/addFood";
                    }

                    if (foodImage.getSize() > 200 * 1024 * 1024) {
                        redirectAttributes.addFlashAttribute("error", "File must be less than 200MB!");
                        return "redirect:/addFood";
                    }

                    String filename = UUID.randomUUID() + "_" + originalFilename;
                    Path filePath = Paths.get(UPLOAD_DIR + filename);
                    Files.createDirectories(filePath.getParent());
                    Files.copy(foodImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                    food.setFoodImagePath("/uploads/" + filename);
                }
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "Image upload failed: " + e.getMessage());
                return "redirect:/addFood";
            }

            food.setAddedById(user.getId());
            food.setAddedByName(user.getName());
            food.setAddedByRole(user.getRole());

            foodService.addFood(food);

            User updatedUser = userService.addCreditPoints(user.getId(), 10);
            session.setAttribute("user", updatedUser);

            redirectAttributes.addFlashAttribute("message", "Food added successfully!");
            return "redirect:/foodSuccess";
        }

        return "redirect:/login";
    }

    @GetMapping("/foodSuccess")
    public String foodSuccessPage() {
        return "foodSuccess";
    }

    // ================= VIEW FOODS =================

    @GetMapping("/foods")
    public String viewFoods(Model model, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        if (user.getRole() == UserRole.DONOR) {
            model.addAttribute("foods", foodService.getFoodsByDonor(user.getId()));
        } else if (user.getRole() == UserRole.ADMIN) {
            model.addAttribute("foods", foodService.getAllFoods());
        } else {
            java.util.List<com.foodshare.foodshare.model.Food> foods = new java.util.ArrayList<>();
            foods.addAll(foodService.getAvailableFoods());
            if (user.getRole() == UserRole.VOLUNTEER || user.getRole() == UserRole.NGO) {
                foods.addAll(foodService.getInProgressFoodsByVolunteer(user.getId()));
            }
            model.addAttribute("foods", foods);
        }

        model.addAttribute("user", user);

        return "foods";
    }

    // ================= CLAIM FOOD =================

    @PostMapping("/foods/claim")
    public String claimFood(@RequestParam Long foodId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        if (user == null ||
                (user.getRole() != UserRole.VOLUNTEER &&
                 user.getRole() != UserRole.NGO)) {
            return "redirect:/login";
        }

        try {
            foodService.claimFood(foodId, user.getId(), user.getName());
            redirectAttributes.addFlashAttribute("message", "Food claimed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/foods";
    }

    // ================= DELIVERY PROOF =================

    @GetMapping("/deliveryProof")
    public String showDeliveryProofForm(@RequestParam Long foodId,
                                        Model model,
                                        HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null || (user.getRole() != UserRole.VOLUNTEER && user.getRole() != UserRole.NGO)) {
            return "redirect:/login";
        }

        Food food = foodService.getFoodById(foodId).orElse(null);

        if (food == null || !user.getId().equals(food.getClaimedById())) {
            return "redirect:/dashboard";
        }

        model.addAttribute("food", food);
        model.addAttribute("user", user);

        return "deliveryProof";
    }

    // ================= DELIVER FOOD =================

    @PostMapping("/foods/deliver")
    public String deliverFood(@RequestParam Long foodId,
                              @RequestParam("deliveryImage") MultipartFile deliveryImage,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null || (user.getRole() != UserRole.VOLUNTEER && user.getRole() != UserRole.NGO)) {
            return "redirect:/login";
        }

        try {

            String filename = null;

            if (deliveryImage != null && !deliveryImage.isEmpty()) {

                String originalFilename = deliveryImage.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

                if (!fileExtension.equals(".jpg") &&
                        !fileExtension.equals(".jpeg") &&
                        !fileExtension.equals(".png") &&
                        !fileExtension.equals(".webp") &&
                        !fileExtension.equals(".heic") &&
                        !fileExtension.equals(".heif")) {

                    redirectAttributes.addFlashAttribute("error",
                            "Only JPG, JPEG, PNG, WEBP, HEIC files allowed!");
                    return "redirect:/deliveryProof?foodId=" + foodId;
                }

                if (deliveryImage.getSize() > 200 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error", "File must be less than 200MB!");
                    return "redirect:/deliveryProof?foodId=" + foodId;
                }

                filename = UUID.randomUUID() + "_" + originalFilename;
                Path filePath = Paths.get(UPLOAD_DIR + filename);

                Files.createDirectories(filePath.getParent());
                Files.copy(deliveryImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            foodService.markDelivered(foodId, "/uploads/" + filename);

            achievementService.checkAndAwardBadges(user.getId());

            User updatedUser = userService.addCreditPoints(user.getId(), 20);
            session.setAttribute("user", updatedUser);

            redirectAttributes.addFlashAttribute("message",
                    "Delivery completed! You earned +20 points!");

            return "redirect:/dashboard";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/deliveryProof?foodId=" + foodId;
        }
    }

    // ================= RATING =================

    @PostMapping("/foods/rate")
    public String rateFood(@RequestParam Long foodId,
                           @RequestParam int rating,
                           @RequestParam(required = false) String comment,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            ratingService.submitRating(foodId, user.getId(), rating, comment);
            redirectAttributes.addFlashAttribute("message", "Rating submitted!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/foods";
    }

    // ================= DELETE =================

    @PostMapping("/foods/delete")
    public String deleteFood(@RequestParam Long foodId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            Food food = foodService.getFoodById(foodId)
                    .orElseThrow(() -> new RuntimeException("Food not found"));

            if (user.getRole() == UserRole.ADMIN ||
                    (user.getId().equals(food.getAddedById()) && food.getStatus() == com.foodshare.foodshare.enums.FoodStatus.AVAILABLE)) {

                foodService.deleteFood(foodId);
                redirectAttributes.addFlashAttribute("message", "Food deleted!");

            } else {
                redirectAttributes.addFlashAttribute("error", "No permission to delete or food is already in progress/completed");
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/foods";
    }
}