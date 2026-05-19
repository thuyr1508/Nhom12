package auction.repository;

import auction.model.Notification;

import java.util.List;

public interface NotificationRepository {
    //Lưu notification
    void save(Notification notification);

    //Lấy notification theo user
    List<Notification> findByReceiverId(String receiverId);

    //Lấy tất cả
    List<Notification> findAll();
}
