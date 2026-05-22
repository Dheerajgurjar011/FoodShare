package com.foodshare.foodshare.controller;

import jakarta.validation.Valid
;
import java.util.List;
import org.springframework.validation.BindingResult;
import com.foodshare.foodshare.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.foodshare.foodshare.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.enums.UserStatus;
import org.springframework.web.bind.annotation.RequestParam;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    private final String UPLOAD_DIR = "uploads/";

    // ================= AUTH =================

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }
    

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        try {
            User user = userService.login(email, password);
            session.setAttribute("user", user);
            return "redirect:/dashboard";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    // ================= PASSWORD RESET =================

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        userService.getUserByEmail(email).ifPresentOrElse(
            user -> {
                userService.createPasswordResetTokenForUser(user);
                redirectAttributes.addFlashAttribute("message", "We have sent a reset password link to your email. Please check.");
            },
            () -> {
                redirectAttributes.addFlashAttribute("error", "Could not find any user with that email.");
            }
        );
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam String token, Model model, RedirectAttributes redirectAttributes) {
        String result = userService.validatePasswordResetToken(token);
        if (result != null && !result.equals("valid")) {
            redirectAttributes.addFlashAttribute("error", "Invalid or expired token.");
            return "redirect:/login";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam String token, 
                                     @RequestParam String password,
                                     RedirectAttributes redirectAttributes) {
        String result = userService.validatePasswordResetToken(token);
        if (result != null && !result.equals("valid")) {
            redirectAttributes.addFlashAttribute("error", "Invalid or expired token.");
            return "redirect:/login";
        }

        User user = userService.getUserByPasswordResetToken(token);
        if (user != null) {
            userService.updatePassword(user, password);
            redirectAttributes.addFlashAttribute("message", "You have successfully changed your password.");
            return "redirect:/login";
        }
        
        redirectAttributes.addFlashAttribute("error", "Something went wrong.");
        return "redirect:/login";
    }

    // ================= PROFILE UPDATE =================

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam String phone,
                                @RequestParam(required = false) String newPassword,
                                @RequestParam(value = "profilePicture", required = false) MultipartFile profilePicture,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) return "redirect:/login";

        try {
            User user = userService.getUserById(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setName(name);
            user.setPhone(phone);

            if (newPassword != null && !newPassword.trim().isEmpty()) {
                user.setPassword(new BCryptPasswordEncoder().encode(newPassword));
            }

            if (profilePicture != null && !profilePicture.isEmpty()) {

                String originalFilename = profilePicture.getOriginalFilename();
                String fileExtension = originalFilename
                        .substring(originalFilename.lastIndexOf(".")).toLowerCase();

                if (!fileExtension.equals(".jpg") &&
                    !fileExtension.equals(".jpeg") &&
                    !fileExtension.equals(".png")) {
                    redirectAttributes.addFlashAttribute("error",
                            "Only JPG, JPEG, PNG allowed!");
                    return "redirect:/profile";
                }

                if (profilePicture.getSize() > 7 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error",
                            "File must be less than 7MB!");
                    return "redirect:/profile";
                }

                // delete old image
                if (user.getProfilePicturePath() != null) {
                    try {
                        String oldPath = user.getProfilePicturePath().replaceFirst("^/", "");
                        if (oldPath.startsWith("uploads/")) {
                            Files.deleteIfExists(Paths.get(oldPath));
                        }
                    } catch (Exception ignored) {}
                }

                String filename = UUID.randomUUID() + "_" + originalFilename;
                Path filePath = Paths.get("uploads/profile/" + filename);
                Files.createDirectories(filePath.getParent());
                Files.copy(profilePicture.getInputStream(), filePath,
                        StandardCopyOption.REPLACE_EXISTING);

                user.setProfilePicturePath("/uploads/profile/" + filename);
            }

            userService.saveUser(user);
            session.setAttribute("user", user);

            redirectAttributes.addFlashAttribute("message", "Profile updated!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    // ================= REGISTER =================

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute User user,
                           BindingResult bindingResult,
                           @RequestParam(value = "idProof", required = false) MultipartFile idProof,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .findFirst()
                    .orElse("Validation failed");

            redirectAttributes.addFlashAttribute("error", errorMessage);
            return "redirect:/register";
        }

        try {

            // file upload
            if (idProof != null && !idProof.isEmpty()) {
                String originalFilename = idProof.getOriginalFilename();
                String ext = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
                }

                if (!ext.equals(".jpg") && !ext.equals(".jpeg") &&
                    !ext.equals(".png") && !ext.equals(".pdf")) {

                    redirectAttributes.addFlashAttribute("error", "Invalid file type");
                    return "redirect:/register";
                }

                if (idProof.getSize() > 5 * 1024 * 1024) {
                    redirectAttributes.addFlashAttribute("error", "Max 5MB allowed");
                    return "redirect:/register";
                }

                String filename = UUID.randomUUID() + "_" + idProof.getOriginalFilename();
                Path path = Paths.get(UPLOAD_DIR + filename);
                Files.createDirectories(path.getParent());
                Files.copy(idProof.getInputStream(), path);

                user.setIdProofPath("/uploads/" + filename);
            }

            userService.register(user);

            redirectAttributes.addFlashAttribute("message", "Registration successful! Please check your email for the OTP.");
            return "redirect:/verify-otp?email=" + user.getEmail();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    // ================= OTP VERIFICATION =================

    @GetMapping("/verify-otp")
    public String showVerifyOtpForm(@RequestParam String email, Model model) {
        model.addAttribute("email", email);
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String processVerifyOtp(@RequestParam String email, @RequestParam String otp, RedirectAttributes redirectAttributes) {
        try {
            String result = userService.validateVerificationToken(otp, email);
            
            if ("valid".equals(result)) {
                User user = userService.getUserByEmail(email).get();
                if (user.getRole() == UserRole.DONOR) {
                    redirectAttributes.addFlashAttribute("isDonor", true);
                    redirectAttributes.addFlashAttribute("message", "Verification successful! Your account is approved. You can login.");
                } else {
                    redirectAttributes.addFlashAttribute("isDonor", false);
                    redirectAttributes.addFlashAttribute("message", "Verification successful! Please wait for admin approval.");
                }
                return "redirect:/success";
            } else if ("expired".equals(result)) {
                redirectAttributes.addFlashAttribute("error", "OTP has expired. Please request a new one.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid OTP.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/verify-otp?email=" + email;
    }

    @PostMapping("/resend-otp")
    public String resendOtp(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            userService.resendVerificationToken(email);
            redirectAttributes.addFlashAttribute("message", "A new OTP has been sent to your email.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/verify-otp?email=" + email;
    }

    // ================= ADMIN =================

    @GetMapping("/users")
    public String manageUsers(Model model, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        // ✅ ENUM FIX
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN) {
            return "redirect:/login";
        }

        model.addAttribute("user", currentUser);
        List<User> users = userService.getAllUsers()
                .stream()
                .filter(u -> u.getRole() != UserRole.ADMIN)
                .toList();

        model.addAttribute("users", users);

        long pendingCount = userService.getAllUsers().stream()
                .filter(u -> u.getStatus() == UserStatus.PENDING)
                .count();

        model.addAttribute("pendingCount", pendingCount);

        return "users";
    }

    @PostMapping("/admin/users/status")
    @ResponseBody
    public String changeUserStatus(@RequestParam Long userId, @RequestParam UserStatus status, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        if (currentUser != null && currentUser.getRole() == UserRole.ADMIN) {
            userService.updateUserStatus(userId, status);
            return "success";
        }

        return "error";
    }

    @PostMapping("/admin/users/approve")
    @ResponseBody
    public String approveUser(@RequestParam Long userId, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        if (currentUser != null && currentUser.getRole() == UserRole.ADMIN) {
            userService.updateUserStatus(userId, UserStatus.APPROVED);
            return "success";
        }

        return "error";
    }

    @PostMapping("/admin/users/reject")
    @ResponseBody
    public String rejectUser(@RequestParam Long userId, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        if (currentUser != null && currentUser.getRole() == UserRole.ADMIN) {
            userService.updateUserStatus(userId, UserStatus.REJECTED);
            return "success";
        }

        return "error";
    }

    @PostMapping("/admin/users/delete")
    @ResponseBody
    public String deleteUser(@RequestParam Long userId, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        if (currentUser != null && currentUser.getRole() == UserRole.ADMIN) {
            userService.deleteUser(userId); // ✅ REAL DELETE
            return "success";
        }

        return "error";
    }
    // ================= PROFILE =================

    @GetMapping("/profile")
    public String viewProfile(Model model, HttpSession session) {

        User currentUser = (User) session.getAttribute("user");

        if (currentUser == null) {
            return "redirect:/login";
        }

        User refreshedUser = userService.getUserById(currentUser.getId())
                .orElse(currentUser);

        session.setAttribute("user", refreshedUser);
        model.addAttribute("user", refreshedUser);

        return "profile";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/success")
    public String successPage() {
        return "success";
    }
}