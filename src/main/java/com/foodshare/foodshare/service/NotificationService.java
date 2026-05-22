package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.Notification;
import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.repository.NotificationRepository;
import com.foodshare.foodshare.repository.UserRepository;
import com.foodshare.foodshare.enums.NotificationType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

	public void deleteByUserId(Long userId) {
	    notificationRepository.deleteByUserId(userId);
	}
    @Autowired
    private NotificationRepository notificationRepository;
    
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }
    
    

    @Autowired
    private UserRepository userRepository;

    public Notification createNotification(Long userId, String message, NotificationType type) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    public void markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        notification.ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unread =
                notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
    
}
