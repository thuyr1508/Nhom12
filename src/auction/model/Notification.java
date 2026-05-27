package auction.model;

public class Notification {
    private String notificationId;
    private String targetUserId;
    private String referenceId;
    private String type;
    private String message;
    private boolean isRead;
    private long timestamp;

    // Constructor rỗng (Bắt buộc phải có để Firebase đọc dữ liệu)
    public Notification() {}

    // Constructor để tạo thông báo mới
    public Notification(String targetUserId, String referenceId, String type, String message) {
        this.notificationId = "NOTI_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
        this.targetUserId = targetUserId;
        this.referenceId = referenceId;
        this.type = type;
        this.message = message;
        this.isRead = false;
        this.timestamp = System.currentTimeMillis();
    }

    // --- Getter và Setter ---
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { this.isRead = read; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}