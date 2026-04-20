package auction.model;

import auction.mode.ProductStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public class Product {

    //Thuộc tính cơ bản
    private String proId;
    private String proName;
    private String proType;
    private String description;
    private ProductStatus status;

    //Thuộc tính cần thiết
    private double startPrice;
    private double currentPrice;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    //Khởi tạo constructor
    public Product(String proName, String proType, String description,double startPrice, LocalDateTime startTime, LocalDateTime endTime) {
        this.proId = UUID.randomUUID().toString();
        this.proName = proName;
        this.proType = proType;
        this.description = description;


        this.startPrice = startPrice;
        this.currentPrice = startPrice;

        this.startTime = startTime;
        this.endTime = endTime;

        this.status = ProductStatus.PENDING;
    }

    //Admin duyệt
    public void approve() {
        this.status = ProductStatus.APPROVED; //Đã duyệt
    }
    public void reject() {
        this.status = ProductStatus.REJECTED;
    }

    //Update trạng thái sản phẩm
    public void updateStatus() {
        if (status != ProductStatus.APPROVED && status != ProductStatus.OPEN) return;

        //Thời gian hiện tại
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(startTime)) {
            status = ProductStatus.APPROVED;
        } else if (now.isAfter(endTime)) {
            status = ProductStatus.CLOSED;
        } else {
            status = ProductStatus.OPEN;
        }
    }

    //Gọi thuộc tính
    public String getProName() {
        return proName;
    }
    public ProductStatus getStatus() {
        return status;
    }

    // lấy id sản phẩm
    public String getProId() {
        return proId;
    }

    // lấy giá hiện tại
    public double getCurrentPrice() {
        return currentPrice;
    }

    // cập nhật giá khi có bid mới
    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    // lấy thời gian kết thuc
    public LocalDateTime getEndTime() {
        return endTime;
    }

    // cập nhật thời gian kết thúc (dùng cho anti-sniping)
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

}