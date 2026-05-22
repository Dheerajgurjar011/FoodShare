package com.foodshare.foodshare.controller;

import com.foodshare.foodshare.model.Notification;
import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public String viewNotifications(Model model, HttpSession session) {

        // get logged-in user
        User user = (User) session.getAttribute("user");

        // redirect if not logged in
        if (user == null) {
            return "redirect:/login";
        }

        // fetch all notifications for user
        List<Notification> notifications = notificationService.getUserNotifications(user.getId());

        model.addAttribute("notifications", notifications);
        model.addAttribute("user", user);

        return "notifications";
    }
    
    @PostMapping("/notifications/delete")
    @ResponseBody
    public String deleteNotification(@RequestParam Long id) {

        notificationService.deleteNotification(id);
        return "deleted";
    }

    @PostMapping("/read/{id}")
    @ResponseBody
    public ResponseEntity<?> markAsRead(@PathVariable Long id, HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        try {
            // mark single notification as read
            notificationService.markAsRead(id);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating notification");
        }
    }

    @PostMapping("/readAll")
    @ResponseBody
    public ResponseEntity<?> markAllAsRead(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        try {
            // mark all notifications for this user
            notificationService.markAllAsRead(user.getId());

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating notifications");
        }
    }

    @GetMapping("/unreadCount")
    @ResponseBody
    public ResponseEntity<?> getUnreadCount(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return ResponseEntity.status(403).body(0);
        }

        // get unread count (used for bell icon)
        int count = notificationService.getUnreadNotifications(user.getId()).size();

        return ResponseEntity.ok(count);
    }
}