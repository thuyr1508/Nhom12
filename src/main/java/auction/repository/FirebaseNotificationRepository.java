package auction.repository;

import auction.model.Notification;
import com.google.firebase.database.*;
import javafx.application.Platform;
import java.util.ArrayList;
import java.util.List;

public class FirebaseNotificationRepository {
    private List<Notification> notifications = new ArrayList<>();
    private Runnable onNewNotification;

    public FirebaseNotificationRepository() {
        // Lắng nghe dữ liệu thông báo từ Firebase theo chuẩn Model mới
        FirebaseConfig.getRef().child("notifications").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                notifications.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Notification n = data.getValue(Notification.class);
                    if (n != null) notifications.add(n);
                }

                // Sắp xếp tin mới nhất xuống cuối list để hàm getLatestNotif lấy đúng
                notifications.sort((n1, n2) -> Long.compare(n1.getTimestamp(), n2.getTimestamp()));

                if (onNewNotification != null) {
                    Platform.runLater(onNewNotification);
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Lỗi kết nối bảng Notifications: " + error.getMessage());
            }
        });
    }

    public List<Notification> findAll() {
        return notifications;
    }

    public Notification getLatestNotif() {
        if (notifications.isEmpty()) return null;
        return notifications.get(notifications.size() - 1);
    }

    public void setOnNewNotification(Runnable callback) {
        this.onNewNotification = callback;
    }
}