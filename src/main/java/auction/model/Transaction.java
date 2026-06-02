package auction.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String transId;
    private String userId;
    private String type; // NẠP TIỀN, RÚT TIỀN, THANH TOÁN, NHẬN TIỀN
    private double amount;
    private LocalDateTime time;
    private String note;

    public Transaction(String userId, String type, double amount, String note) {
        this.transId = UUID.randomUUID().toString();
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.note = note;
    }

    public Transaction(String transId, String userId, String type, double amount, LocalDateTime time, String note) {
        this.transId = transId; this.userId = userId; this.type = type;
        this.amount = amount; this.time = time; this.note = note;
    }

    public String getUserId() { return userId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTime() { return time; }
    public String getNote() { return note; }

    public String toFileString() {
        return transId + "|" + userId + "|" + type + "|" + amount + "|" + time + "|" + note;
    }

    public static Transaction fromFileString(String line) {
        String[] p = line.split("\\|");
        return new Transaction(p[0], p[1], p[2], Double.parseDouble(p[3]), LocalDateTime.parse(p[4]), p[5]);
    }
}