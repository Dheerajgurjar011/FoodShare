package com.foodshare.foodshare.model;
import jakarta.validation.constraints.*;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import com.foodshare.foodshare.enums.FoodStatus;
import com.foodshare.foodshare.enums.UserRole;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
@Entity
@Table(name = "foods")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto id
    private Long id;

    // basic food details
    @NotBlank(message = "Food name is required")
    @Size(min = 5, max = 100, message = "Food name must be between 5 and 100 characters")
    private String foodName;

    //servings - how many people can eat.
    @NotNull(message = "Servings is required")
    @Min(value = 5, message = "Servings must be at least 5")
    @Max(value = 1000, message = "Servings cannot exceed 1000")
    private Integer servings;

    //location
    @NotBlank(message = "Location is required")
    @Size(min = 10, max = 200, message = "Location must be between 10 and 200 characters")
    private String location;

    //contact number
    @NotBlank(message = "Contact is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
             message = "Enter valid 10 digit Indian mobile number")
    private String contact;

    //Food Type VEG OR NON-VEG
    @NotBlank(message = "Food type is required")
    @Pattern(regexp = "^(VEG|NON_VEG)$", message = "Food type must be VEG or NON_VEG")
    private String foodType;  // VEG / NON_VEG

    // user must accept before posting
    @NotNull(message = "Please accept terms and conditions")
    @Column(nullable = false)
    private Boolean termsAccepted;
    
    //Food Quantity
    @Size(max = 100, message = "Quantity cannot exceed 100 characters")
    private String quantity;

    // when food is available
    private LocalDate availableDate;
    private LocalTime availableTime;

    // flow: AVAILABLE → IN_PROGRESS → COMPLETED
    @Enumerated(EnumType.STRING)
    private FoodStatus status;
   
    // Food Image Path
    private String foodImagePath;
   

    // ─── Who Added ───
    private Long addedById;
    private String addedByName;
    @Enumerated(EnumType.STRING)
    private UserRole addedByRole;
    // ─── Who Claimed ───
    private Long claimedById;
    private String claimedByName;
    private LocalDateTime claimedAt;

    // ─── Delivery Proof ───
    private String deliveryImagePath;
    private LocalDateTime deliveredAt;

    // ─── Quality Check ───
    private String qualityStatus; // PENDING, APPROVED, REJECTED
    private String qualityNote;

    // rating given after delivery
    private Double rating;

    // extra fields
    private String area; // locality
    private LocalDateTime expiryTime; // for expiry countdown

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        // set created time automatically
        this.createdAt = LocalDateTime.now();

        // default status if not set
        if (this.status == null) {
        	this.status = FoodStatus.AVAILABLE;
        }

        // default quality status
        if (this.qualityStatus == null) {
            this.qualityStatus = "PENDING";
        }

        // ✅ AUTO CALCULATE expiryTime
        if (this.expiryTime == null && this.availableDate != null && this.availableTime != null) {
            this.expiryTime = LocalDateTime.of(this.availableDate, this.availableTime).plusHours(4);
        }
    }

    @PreUpdate
    public void preUpdate() {
        // ✅ RECALCULATE expiryTime if missing and dates are available
        if (this.expiryTime == null && this.availableDate != null && this.availableTime != null) {
            this.expiryTime = LocalDateTime.of(this.availableDate, this.availableTime).plusHours(4);
        }
    }

	    // ─── Getters and Setters ───
	
	    public Long getId() { return id; }
	    public void setId(Long id) { this.id = id; }
	
	    public String getFoodName() { return foodName; }
	    public void setFoodName(String foodName) { this.foodName = foodName; }
	
	    public String getQuantity() { return quantity; }
	    public void setQuantity(String quantity) { this.quantity = quantity; }
	
	    public Integer getServings() { return servings; }
	    public void setServings(Integer servings) { this.servings = servings; }
	
	    public String getLocation() { return location; }
	    public void setLocation(String location) { this.location = location; }
	
	    public String getContact() { return contact; }
	    public void setContact(String contact) { this.contact = contact; }
	
	    public String getFoodType() { return foodType; }
	    public void setFoodType(String foodType) { this.foodType = foodType; }
	
	    public LocalDate getAvailableDate() { return availableDate; }
	    public void setAvailableDate(LocalDate availableDate) { this.availableDate = availableDate; }
	
	    public LocalTime getAvailableTime() { return availableTime; }
	    public void setAvailableTime(LocalTime availableTime) { this.availableTime = availableTime; }
	
	    public FoodStatus getStatus() { return status; }
	    public void setStatus(FoodStatus status) { this.status = status; }
	
	    public String getFoodImagePath() { return foodImagePath; }
	    public void setFoodImagePath(String foodImagePath) { this.foodImagePath = foodImagePath; }
	
	    public Boolean getTermsAccepted() { return termsAccepted; }
	    public void setTermsAccepted(Boolean termsAccepted) { this.termsAccepted = termsAccepted; }
	
	    public Long getAddedById() { return addedById; }
	    public void setAddedById(Long addedById) { this.addedById = addedById; }
	
	    public String getAddedByName() { return addedByName; }
	    public void setAddedByName(String addedByName) { this.addedByName = addedByName; }
	
	    public UserRole getAddedByRole() {
	        return addedByRole;
	    }

	    public void setAddedByRole(UserRole addedByRole) {
	        this.addedByRole = addedByRole;
	    }
	
	    public Long getClaimedById() { return claimedById; }
	    public void setClaimedById(Long claimedById) { this.claimedById = claimedById; }
	
	    public String getClaimedByName() { return claimedByName; }
	    public void setClaimedByName(String claimedByName) { this.claimedByName = claimedByName; }
	
	    public LocalDateTime getClaimedAt() { return claimedAt; }
	    public void setClaimedAt(LocalDateTime claimedAt) { this.claimedAt = claimedAt; }
	
	    public String getDeliveryImagePath() { return deliveryImagePath; }
	    public void setDeliveryImagePath(String deliveryImagePath) { this.deliveryImagePath = deliveryImagePath; }
	
	    public LocalDateTime getDeliveredAt() { return deliveredAt; }
	    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
	
	    public String getQualityStatus() { return qualityStatus; }
	    public void setQualityStatus(String qualityStatus) { this.qualityStatus = qualityStatus; }
	
	    public String getQualityNote() { return qualityNote; }
	    public void setQualityNote(String qualityNote) { this.qualityNote = qualityNote; }
	
	    public Double getRating() { return rating; }
	    public void setRating(Double rating) { this.rating = rating; }
	
	    public LocalDateTime getCreatedAt() { return createdAt; }
	    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	    
	    public String getArea() { return area; }
	    public void setArea(String area) { this.area = area; }
	
	    public LocalDateTime getExpiryTime() { return expiryTime; }
	    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
	}