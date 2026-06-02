package auction.model;

// hệ thống đấu giá
import java.time.LocalDateTime;
import java.util.*;

public class Auction {
    // thông tin cơ bản
    private String id; // mã phiên đấu giá
    private double currentPrice; // giá hiện tại
    private String highestBidder; // người bid cao nhất
    // thời gian
    private LocalDateTime startTime; // thời gian bắt đầu
    private LocalDateTime endTime; // thời gian kết thúc
    // trạng thái
    private AuctionStatus status; // trạng thái
    // lịch sử đấu giá
    private List<BidTransaction> bidHistory; // lưu tất cả các lần bid

    public Auction(String id,
                   double currentPrice,
                   LocalDateTime startTime,
                   LocalDateTime endTime) {
        this.id = id;
        this.currentPrice = currentPrice;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = AuctionStatus.PENDING; // mặc định khi tạo, chờ duyệt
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
    public LocalDateTime getStartTime() {
        return startTime;
    }
    public LocalDateTime getEndTime() {
        return endTime;
    }
    public AuctionStatus getStatus() {
        return status;
    }
    public List<BidTransaction> getBidHistory() {
        return Collections.unmodifiableList(bidHistory); // trả về list chỉ đọc, tránh bị sửa
    }

    // setter
    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }
    public void setHighestBidder(String highestBidder) {
        this.highestBidder = highestBidder;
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
                " | Winner: " + (highestBidder == null ? "None" : highestBidder) + // khi chưa ai bid trả về None
                " | Start: " + startTime.format(formatter) +
                " | End: " + endTime.format(formatter) +
                " | Status: " + status;
    }
}