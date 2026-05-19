package auction.model;

import java.time.LocalDateTime;

public class Notification {
    private String receiverId;
    private String message;
    private LocalDateTime time;

    public Notification(String receiverId,
                        String message,
                        LocalDateTime time) {
        this.receiverId = receiverId;
        this.message = message;
        this.time = time;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTime() {
        return time;
    }

    //Lưu file
    public String toFileString() {
        return receiverId + "|" +
                message + "|" +
                time;
    }

    //Đọc file
    public static Notification fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Notification(
                parts[0],
                parts[1],
                LocalDateTime.parse(parts[2])
        );
    }

    @Override
    public String toString() {
        return "[" + time + "]" + message;
    }
}
