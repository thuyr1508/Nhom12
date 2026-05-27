package auction.service;

import auction.model.Notification;
import auction.repository.FirebaseConfig;
import java.util.HashMap;
import java.util.Map;

public class NotificationService {

    // 1. Hàm bắn thông báo lên đám mây
    public static void sendNotification(Notification noti) {
        FirebaseConfig.getRef().child("notifications")
                .child(noti.getNotificationId())
                .setValueAsync(noti);
    }

    // 2. Hàm đánh dấu Đã Đọc khi người dùng click vào
    public static void markAsRead(String notificationId) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isRead", true);

        FirebaseConfig.getRef().child("notifications")
                .child(notificationId)
                .updateChildrenAsync(updates);
    }
    // Thêm hàm này vào để tương thích ngược với code cũ của BidService
    public static void sendNotification(String targetUserId, String message) {
        // Tự động đóng gói thành chuẩn mới
        auction.model.Notification noti = new auction.model.Notification(targetUserId, "SYSTEM", "SYSTEM_MSG", message);
        sendNotification(noti);
    }
}