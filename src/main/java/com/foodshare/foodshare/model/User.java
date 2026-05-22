package com.foodshare.foodshare.model;

import jakarta.validation.constraints.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// ✅ Import ENUMS
import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.enums.UserStatus;

@Entity
@Table(name = "users")
public class User {

    // ─────────────────────────────
    // 🔑 PRIMARY KEY
    // ─────────────────────────────
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─────────────────────────────
    // 👤 BASIC USER INFO
    // ─────────────────────────────

    // Full name (only letters allowed)
    @NotBlank(message = "Name is required")
    @Size(min = 5, max = 50, message = "Name must be between 5 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z ]+$", message = "Name can only contain letters and spaces")
    private String name;

    // Unique email (used for login)
    @NotBlank(message = "Email is required")
    @com.foodshare.foodshare.validation.ValidEmail
    @Column(unique = true, nullable = false)
    private String email;

    // Password (stored as BCrypt hash)
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$",
        message = "Password must have 8+ chars, 1 uppercase, 1 number and 1 special character"
    )
    private String password;

    // ─────────────────────────────
    // 🧠 ENUM-BASED FIELDS (IMPORTANT)
    // ─────────────────────────────

    // User role (ADMIN, DONOR, NGO, VOLUNTEER)
    @Enumerated(EnumType.STRING) // store as text in DB
    @Column(nullable = false)
    private UserRole role;

    // Account status (PENDING, APPROVED, REJECTED)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    // ─────────────────────────────
    // 📞 CONTACT INFO
    // ─────────────────────────────

    // Indian mobile number validation
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
             message = "Enter valid 10 digit Indian mobile number")
    private String phone;

    // ─────────────────────────────
    // 📁 FILES (UPLOADS)
    // ─────────────────────────────

    // ID proof (for NGO / Volunteer)
    private String idProofPath;

    // Profile image
    private String profilePicturePath;

    // ─────────────────────────────
    // ✅ VERIFICATION & STATS
    // ─────────────────────────────

    // Admin verification flag
    private boolean isVerified;

    // Leaderboard stats
    private int totalDonations;
    private int totalDeliveries;

    // Reward points system
    @Column(nullable = false)
    private int creditPoints = 0;

    // ─────────────────────────────
    // 🕒 TIMESTAMP
    // ─────────────────────────────

    // Account creation time
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // ─────────────────────────────
    // ⚙️ AUTO-SET BEFORE SAVE
    // ─────────────────────────────
    @PrePersist
    public void prePersist() {

        // Set current time when user is created
        this.createdAt = LocalDateTime.now();

        // Default status = PENDING
        if (this.status == null) {
            this.status = UserStatus.PENDING;
        }
    }

    // ─────────────────────────────
    // 🔁 GETTERS & SETTERS
    // ─────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // ✅ ENUM getters/setters
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getIdProofPath() { return idProofPath; }
    public void setIdProofPath(String idProofPath) { this.idProofPath = idProofPath; }

    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    public int getTotalDeliveries() { return totalDeliveries; }
    public void setTotalDeliveries(int totalDeliveries) { this.totalDeliveries = totalDeliveries; }

    public int getCreditPoints() { return creditPoints; }
    public void setCreditPoints(int creditPoints) { this.creditPoints = creditPoints; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getProfilePicturePath() { return profilePicturePath; }
    public void setProfilePicturePath(String profilePicturePath) { this.profilePicturePath = profilePicturePath; }
}