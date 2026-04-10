package auction.model;

// hệ thống đấu giá
import java.time.LocalDateTime;
import java.util.*;

public class Auction {
    private String id; // mã phiên đấu giá
    private double currentPrice; // giá hiện tại
    private String highestBidder; // người bid cao nhất
    private LocalDateTime endTime; // thời gian kết thúc
    private AuctionStatus status; // trạng thái
    private List<BidTransaction> bidHistory; // lịch sử bid

    public Auction(String id, double currentPrice, LocalDateTime endTime) {
        this.id = id;
        this.currentPrice = currentPrice;
        this.endTime = endTime;
        this.status = AuctionStatus.RUNNING; // mặc định đang chạy
        this.bidHistory = new ArrayList<>();
    }

    // getter
    public String getId() {
        return id;
    }
    public double getCurrentPrice() {
        return currentPrice;
    }
    public String getHighestBidder() {
        return highestBidder;
    }
    public LocalDateTime getEndTime() {
        return endTime;
    }
    public AuctionStatus getStatus() {
        return status;
    }
    public List<BidTransaction> getBidHistory() {
        return bidHistory;
    }

    // setter
    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }
    public void setHighestBidder(String highestBidder) {
        this.highestBidder = highestBidder;
    }
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    public void setStatus(AuctionStatus status) {
        this.status = status;
    }

    // lưu lịch sử bid
    public void addBid(BidTransaction bid) {
        this.bidHistory.add(bid);
    }
    @Override
    public String toString() {
        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return "Auction ID: " + id +
                " | Price: " + currentPrice +
                " | Winner: " + highestBidder +
                " | End Time: " + endTime.format(formatter) +
                " | Status: " + status;
    }
}