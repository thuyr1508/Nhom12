package auction.repository;

import auction.model.Notification;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class InMemoryNotificationRepository implements NotificationRepository {

    private final List<Notification> notifications = new ArrayList<>();

    @Override
    public void save(Notification notification) {
        notifications.add(notification);
    }

    @Override
    public List<Notification> findByReceiverId(String receiverId) {
        return notifications.stream()
                .filter(n -> n.getReceiverId().equals(receiverId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> findAll() {
        return notifications;
    }
}