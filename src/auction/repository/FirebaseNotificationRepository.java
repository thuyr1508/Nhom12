package auction.repository;

import auction.model.Notification;
import com.google.firebase.database.*;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.util.*;

public class FirebaseNotificationRepository implements NotificationRepository {
    private final DatabaseReference notifRef;
    private List<Notification> notificationsList = new ArrayList<>();
    private Runnable onNewNotificationCallback;
    private Notification latestNotif;

    public FirebaseNotificationRepository() {
        this.notifRef = FirebaseConfig.getRef().child("notifications");

        // Sử dụng ChildEventListener để bắt trúng khoảnh khắc có 1 thông báo vừa mới xuất hiện
        this.notifRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot dataSnapshot, String previousChildName) {
                try {
                    String receiverId = dataSnapshot.child("receiverId").getValue(String.class);
                    String message = dataSnapshot.child("message").getValue(String.class);
                    String timeStr = dataSnapshot.child("time").getValue(String.class);

                    Notification notif = new Notification(receiverId, message, LocalDateTime.parse(timeStr));
                    notificationsList.add(0, notif); // Đẩy thông báo mới lên đầu danh sách
                    latestNotif = notif;

                    // Kích hoạt cập nhật giao diện JavaFX ngay lập tức
                    if (onNewNotificationCallback != null) {
                        Platform.runLater(onNewNotificationCallback);
                    }
                } catch (Exception e) {
                    System.out.println("Lỗi parse thông báo đám mây: " + e.getMessage());
                }
            }

            @Override public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {}
            @Override public void onChildRemoved(DataSnapshot dataSnapshot) {}
            @Override public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) {}
            @Override public void onCancelled(DatabaseError databaseError) {}
        });
    }

    public void setOnNewNotification(Runnable callback) {
        this.onNewNotificationCallback = callback;
    }

    public Notification getLatestNotif() {
        return latestNotif;
    }

    @Override
    public void save(Notification notification) {
        String key = notifRef.push().getKey();
        if (key == null) key = UUID.randomUUID().toString();

        Map<String, Object> map = new HashMap<>();
        map.put("receiverId", notification.getReceiverId());
        map.put("message", notification.getMessage());
        map.put("time", notification.getTime().toString());

        notifRef.child(key).setValueAsync(map);
    }

    @Override
    public List<Notification> findByReceiverId(String receiverId) {
        List<Notification> result = new ArrayList<>();
        for (Notification n : notificationsList) {
            if (n.getReceiverId().equals(receiverId)) {
                result.add(n);
            }
        }
        return result;
    }

    @Override
    public List<Notification> findAll() {
        return notificationsList;
    }
}