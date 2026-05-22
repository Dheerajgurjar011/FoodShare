package com.foodshare.foodshare.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.foodshare.foodshare.model.Food;
import com.foodshare.foodshare.model.User;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true = HTML

            mailSender.send(message);
            System.out.println("✅ Async HTML Email sent to " + to + " | Subject: " + subject);

        } catch (Exception e) {
            System.err.println("❌ Email sending failed to " + to + ": " + e.getMessage());
            e.printStackTrace(); // Log full stack trace for better debugging
        }
    }

    // ================= SPECIFIC EMAIL TEMPLATES =================

    @Async
    public void sendLoginAlert(User user) {
        String subject = "New Login Alert - FoodShare 🔐";
        String html = buildTemplate("Security Alert", 
            "Hello <b>" + user.getName() + "</b>,", 
            "We detected a new login to your FoodShare account.",
            "If this was you, you can safely ignore this email. If you did not authorize this login, please change your password immediately."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendWelcomeEmail(User user) {
        String subject = "Welcome to FoodShare! 🎉";
        String html = buildTemplate("Welcome to FoodShare!", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Thank you for joining the FoodShare community as a <b>" + user.getRole() + "</b>.",
            "Your account is active. You can now start using our platform to make a difference!"
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendAccountPendingEmail(User user) {
        String subject = "Registration Submitted - FoodShare ⏳";
        String html = buildTemplate("Account Pending Approval", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Your registration as a <b>" + user.getRole() + "</b> was successful and is currently under review.",
            "Our admin team will review your details soon. You will receive an email once your account is approved."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendAccountApprovedEmail(User user) {
        String subject = "Account Approved - FoodShare ✅";
        String html = buildTemplate("Account Approved!", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Great news! Your FoodShare account has been approved.",
            "You can now log in and access all features of the platform."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendAccountRejectedEmail(User user) {
        String subject = "Account Update - FoodShare ❌";
        String html = buildTemplate("Account Rejected", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Unfortunately, your account request has been rejected.",
            "Please ensure you meet all verification criteria. Contact support if you believe this is a mistake."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendFoodDonationCreatedEmail(User user, Food food) {
        String subject = "Thank You for Your Donation! 🍽";
        String html = buildTemplate("Donation Received", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Thank you for donating <b>" + food.getFoodName() + "</b> (Quantity: " + food.getQuantity() + ").",
            "Your contribution will help feed those in need. We will notify you once a volunteer claims it."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendFoodClaimedEmail(String donorEmail, String donorName, String volunteerName) {
        String subject = "Your Donation was Claimed! 🚚";
        String html = buildTemplate("Donation Claimed", 
            "Hello <b>" + donorName + "</b>,", 
            "Your recent food donation has been claimed by volunteer <b>" + volunteerName + "</b>.",
            "They will be picking it up soon. Thank you for your generosity!"
        );
        sendHtmlEmail(donorEmail, subject, html);
    }

    @Async
    public void sendFoodDeliveredEmail(String donorEmail, String donorName) {
        String subject = "Donation Delivered Successfully! 🎉";
        String html = buildTemplate("Delivery Completed", 
            "Hello <b>" + donorName + "</b>,", 
            "Your food donation has been successfully delivered to those in need!",
            "Thank you for making a real impact in the community today. You have earned reward points for this donation."
        );
        sendHtmlEmail(donorEmail, subject, html);
    }

    @Async
    public void sendPasswordResetEmail(User user, String resetLink) {
        String subject = "Password Reset Request - FoodShare 🔑";
        String html = buildTemplate("Reset Your Password", 
            "Hello <b>" + user.getName() + "</b>,", 
            "We received a request to reset your password.",
            "<a href='" + resetLink + "' style='display:inline-block; padding:10px 20px; color:#fff; background-color:#28a745; text-decoration:none; border-radius:5px;'>Reset Password</a><br><br>If you did not request this, please ignore this email."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    @Async
    public void sendOtpEmail(User user, String otp) {
        String subject = "Verify Your Email - FoodShare 🔑";
        String html = buildTemplate("Email Verification", 
            "Hello <b>" + user.getName() + "</b>,", 
            "Your 6-digit OTP to verify your email address is:",
            "<span style='font-size:24px; font-weight:bold; letter-spacing:5px; color:#28a745;'>" + otp + "</span><br><br>This OTP is valid for 10 minutes. Please do not share it with anyone."
        );
        sendHtmlEmail(user.getEmail(), subject, html);
    }

    // ================= BASE TEMPLATE BUILDER =================

    private String buildTemplate(String title, String greeting, String mainContent, String subContent) {
        return "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 10px; background-color: #ffffff;'>"
             + "<div style='text-align: center; padding-bottom: 20px; border-bottom: 2px solid #28a745;'>"
             + "<h2 style='color: #28a745; margin: 0;'>FoodShare</h2>"
             + "<p style='color: #777; margin: 5px 0 0;'>Nourishing Communities Together</p>"
             + "</div>"
             + "<div style='padding: 20px 0; color: #333; line-height: 1.6;'>"
             + "<h3 style='color: #444;'>" + title + "</h3>"
             + "<p>" + greeting + "</p>"
             + "<p style='font-size: 16px;'>" + mainContent + "</p>"
             + "<p style='color: #555; background-color: #f9f9f9; padding: 15px; border-left: 4px solid #28a745;'>" + subContent + "</p>"
             + "</div>"
             + "<div style='text-align: center; padding-top: 20px; border-top: 1px solid #e0e0e0; color: #999; font-size: 12px;'>"
             + "<p>This is an automated message, please do not reply.</p>"
             + "<p>&copy; 2026 FoodShare. All rights reserved.</p>"
             + "</div>"
             + "</div>";
    }
}