package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.User;
import jakarta.annotation.PostConstruct;
import com.foodshare.foodshare.repository.UserRepository;
import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.enums.UserStatus;
import com.foodshare.foodshare.enums.NotificationType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDateTime;
import com.foodshare.foodshare.model.PasswordResetToken;
import com.foodshare.foodshare.repository.PasswordResetTokenRepository;
import com.foodshare.foodshare.model.VerificationToken;
import com.foodshare.foodshare.repository.VerificationTokenRepository;
import org.springframework.transaction.annotation.Transactional;
import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.enums.FoodStatus;
import com.foodshare.foodshare.repository.FoodRepository;

@Service
public class UserService {
	
	
	@Transactional
	public void deleteUser(Long userId) {

	    User user = userRepository.findById(userId)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // Cleanup foods added by user
	    List<Food> foodsAdded = foodRepository.findByAddedById(userId);
	    if (foodsAdded != null && !foodsAdded.isEmpty()) {
	        foodRepository.deleteAll(foodsAdded);
	    }

	    // Cleanup foods claimed by user (unclaim them)
	    List<Food> foodsClaimed = foodRepository.findByClaimedById(userId);
	    if (foodsClaimed != null && !foodsClaimed.isEmpty()) {
	        for (Food f : foodsClaimed) {
	            f.setClaimedById(null);
	            f.setClaimedByName(null);
	            f.setClaimedAt(null);
	            if (f.getStatus() == FoodStatus.IN_PROGRESS) {
	                f.setStatus(FoodStatus.AVAILABLE);
	            }
	            foodRepository.save(f);
	        }
	    }

	    try {
	        notificationService.deleteByUserId(userId);
	    } catch (Exception e) {
	        System.out.println("Notification cleanup failed: " + e.getMessage());
	    }
	    
	    try {
	        verificationTokenRepository.findByUser(user).ifPresent(t -> verificationTokenRepository.delete(t));
	        tokenRepository.findByUser(user).ifPresent(t -> tokenRepository.delete(t));
	    } catch (Exception e) {
	        System.out.println("Token cleanup failed: " + e.getMessage());
	    }

	    userRepository.delete(user);
	}
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ================= REGISTER =================
    public User register(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // ALWAYS unverified and pending initially until OTP
        user.setStatus(UserStatus.PENDING);
        user.setVerified(false);

        // ✅ SAVE FIRST
        User savedUser = userRepository.save(user);

        // Generate OTP
        createVerificationTokenForUser(savedUser);

        return savedUser;
    }
    @PostConstruct
    public void createAdmin() {

        if (!userRepository.existsByEmail("admin@gmail.com")) {

            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@gmail.com");

            // 🔐 CORRECT PASSWORD (encoded)
            admin.setPassword(new BCryptPasswordEncoder().encode("Admin@123"));

            admin.setRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.APPROVED);
            admin.setVerified(true);
            admin.setPhone("9999999999");

            userRepository.save(admin);

            System.out.println("✅ Admin created successfully");
        }
    }
    
 
    // ================= LOGIN =================
    public User login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String dbPassword = user.getPassword();

        // hashed password
        if (dbPassword.startsWith("$2a$")) {
            if (!passwordEncoder.matches(password, dbPassword)) {
                throw new RuntimeException("Invalid password");
            }
        } else {
            // old plain text
            if (!dbPassword.equals(password)) {
                throw new RuntimeException("Invalid password");
            }

            // auto convert
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
        }

        // ✅ ENUM FIX
     // ❌ FIRST BLOCK REJECTED USERS
        if (user.getStatus() == UserStatus.REJECTED) {
            throw new RuntimeException("Your account has been rejected.");
        }

        // ✅ THEN NORMAL APPROVAL CHECK
        if (!user.isVerified() && user.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Please verify your email first.");
        }
        
        if (user.getRole() != UserRole.ADMIN &&
            user.getRole() != UserRole.DONOR &&
            user.getStatus() != UserStatus.APPROVED) {

            throw new RuntimeException("Account not approved yet.");
        }

        // ================= EMAIL ALERT =================
        try {
            emailService.sendLoginAlert(user);
        } catch (Exception e) {
            System.err.println("Failed to send login alert: " + e.getMessage());
        }

        return user;
    }

    // ================= FETCH =================
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ================= ROLE FILTER =================
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    // ================= ADMIN =================
    @Transactional
    public User updateUserStatus(Long userId, UserStatus status) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(status);

        if (status == UserStatus.APPROVED) {
            user.setVerified(true);
        } else if (status == UserStatus.REJECTED) {
            user.setVerified(false);
        } else if (status == UserStatus.DELETED) {
            user.setVerified(false);
        }

        User saved = userRepository.save(user);

        // ================= NOTIFICATION + EMAIL =================
        try {

            if (status == UserStatus.APPROVED) {
                // Notification
                notificationService.createNotification(
                        userId,
                        "Your account has been approved!",
                        NotificationType.SUCCESS
                );

                // Email
                emailService.sendAccountApprovedEmail(user);

            } else if (status == UserStatus.REJECTED) {
                // Notification
                notificationService.createNotification(
                        userId,
                        "Your account was rejected.",
                        NotificationType.ALERT
                );

                // Email
                emailService.sendAccountRejectedEmail(user);

            } else if (status == UserStatus.DELETED) {
                // Notification
                notificationService.createNotification(
                        userId,
                        "Your account has been deleted.",
                        NotificationType.ALERT
                );

                // Email
                // Keeping existing generic email for delete since it wasn't requested in features
                emailService.sendHtmlEmail(
                        user.getEmail(),
                        "FoodShare Account Deleted 🗑",
                        "Hello " + user.getName() + ",\n\n" +
                        "Your account has been removed from the system.\n\n" +
                        "Thank you."
                );
            }

        } catch (Exception e) {
            System.out.println("Notification/Email failed: " + e.getMessage());
        }

        return saved;
    }

    // ================= POINTS =================
    @Transactional
    public User addCreditPoints(Long userId, int points) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setCreditPoints(user.getCreditPoints() + points);

        return userRepository.save(user);
    }

    // ================= LEADERBOARD =================
    public List<User> getTopDonors() {
        return userRepository.findTop10ByRoleOrderByTotalDonationsDesc(UserRole.DONOR);
    }

    public List<User> getTopVolunteers() {
        return userRepository.findTop10ByRoleOrderByTotalDeliveriesDesc(UserRole.VOLUNTEER);
    }

    // ================= SAVE =================
    @Transactional
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // ================= OTP VERIFICATION =================
    @Transactional
    public void createVerificationTokenForUser(User user) {
        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));
        
        verificationTokenRepository.findByUser(user).ifPresent(t -> verificationTokenRepository.delete(t));
        
        VerificationToken myToken = new VerificationToken(otp, user, LocalDateTime.now().plusMinutes(10));
        verificationTokenRepository.save(myToken);
        
        emailService.sendOtpEmail(user, otp);
    }

    @Transactional
    public String validateVerificationToken(String otp, String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return "invalidUser";

        Optional<VerificationToken> tokenOpt = verificationTokenRepository.findByUser(user);
        if (!tokenOpt.isPresent() || !tokenOpt.get().getToken().equals(otp)) {
            return "invalidToken";
        }

        VerificationToken passToken = tokenOpt.get();
        if (passToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            verificationTokenRepository.delete(passToken);
            return "expired";
        }

        user.setVerified(true);
        if (user.getRole() == UserRole.DONOR) {
            user.setStatus(UserStatus.APPROVED);
            emailService.sendWelcomeEmail(user);
        } else {
            user.setStatus(UserStatus.PENDING);
            emailService.sendAccountPendingEmail(user);
        }
        
        userRepository.save(user);
        verificationTokenRepository.delete(passToken);
        
        return "valid";
    }

    public void resendVerificationToken(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.isVerified()) throw new RuntimeException("User already verified");
        createVerificationTokenForUser(user);
    }

    // ================= PASSWORD RESET =================
    public void createPasswordResetTokenForUser(User user) {
        String token = UUID.randomUUID().toString();
        
        // Remove any existing token for this user
        tokenRepository.findByUser(user).ifPresent(t -> tokenRepository.delete(t));
        
        PasswordResetToken myToken = new PasswordResetToken(token, user, LocalDateTime.now().plusMinutes(15));
        tokenRepository.save(myToken);
        
        String resetUrl = "http://localhost:8080/reset-password?token=" + token;
        emailService.sendPasswordResetEmail(user, resetUrl);
    }

    public String validatePasswordResetToken(String token) {
        Optional<PasswordResetToken> passTokenOpt = tokenRepository.findByToken(token);
        if (!passTokenOpt.isPresent()) {
            return "invalidToken";
        }

        PasswordResetToken passToken = passTokenOpt.get();
        if (passToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(passToken);
            return "expired";
        }

        return "valid";
    }

    public User getUserByPasswordResetToken(String token) {
        return tokenRepository.findByToken(token).map(PasswordResetToken::getUser).orElse(null);
    }

    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // Delete token after successful reset
        tokenRepository.findByUser(user).ifPresent(t -> tokenRepository.delete(t));
    }
}