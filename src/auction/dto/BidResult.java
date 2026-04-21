package auction.dto;

import java.time.LocalDateTime;

public class BidResult {

    private boolean success;
    private double currentPrice;
    private String message;
    private LocalDateTime endTime;

    public BidResult(boolean success, double currentPrice, String message, LocalDateTime endTime) {
        this.success = success;
        this.currentPrice = currentPrice;
        this.message = message;
        this.endTime = endTime;
    }

    public boolean isSuccess() {
        return success;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}