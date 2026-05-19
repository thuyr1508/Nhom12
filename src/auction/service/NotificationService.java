package auction.service;

import auction.model.Notification;
import auction.repository.NotificationRepository;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationService {
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    //Gửi notification
    public void sendNotification(String receiverId, String message) {
        Notification notification = new Notification(receiverId, message, LocalDateTime.now());

        repository.save(notification);
    }

    //Lấy notification của user
    public List<Notification> getUserNotification(String userId) {
        return repository.findByReceiverId(userId);
    }
}
