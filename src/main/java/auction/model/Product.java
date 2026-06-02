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

    // THÊM MỚI: Thuộc tính bổ sung cho UI và Phân quyền
    private String imagePath;
    private String sellerId;

    //Khởi tạo constructor (Đã bổ sung imagePath và sellerId)
    // Constructor đầy đủ 9 biến dùng để thêm sản phẩm mới
    public Product(String proId, String proName, String proType, String description, double startPrice, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sellerId, String imagePath) {
        this.proId = proId;
        this.proName = proName;
        this.proType = proType;
        this.description = description;
        this.startPrice = startPrice;
        this.currentPrice = startPrice; // Khi mới tạo, giá hiện tại bằng giá khởi điểm
        this.startTime = startTime;
        this.endTime = endTime;
        this.sellerId = sellerId;
        this.imagePath = imagePath;
    }

    // Constructor đọc từ file (giữ nguyên ID khi tải lại app) - Đã bổ sung imagePath và sellerId
    public Product(String proId, String proName, String proType, String description, ProductStatus status, double startPrice, double currentPrice, LocalDateTime startTime, LocalDateTime endTime, String imagePath, String sellerId) {
        this.proId = proId;
        this.proName = proName;
        this.proType = proType;
        this.description = description;
        this.status = status;
        this.startPrice = startPrice;
        this.currentPrice = currentPrice;
        this.startTime = startTime;
        this.endTime = endTime;

        // Gán giá trị mới
        this.imagePath = imagePath;
        this.sellerId = sellerId;
    }



    //Chuyển dữ liệu từ String trong .txt -> object
    public static Product fromFileString(String line) {
        String[] parts = line.split("\\|");


        // THÊM MỚI: Xử lý an toàn trường hợp file cũ chưa có ảnh và ID người bán
        String imgPath = (parts.length > 9) ? parts[9] : "NONE";
        if (imgPath.equals("NONE")) imgPath = null;

        String sId = (parts.length > 10) ? parts[10] : "NONE";
        if (sId.equals("NONE")) sId = null;

        return new Product(
                parts[0], //proId
                parts[1], //proName
                parts[2], //proType
                parts[3], //description
                ProductStatus.valueOf(parts[4]), //status
                Double.parseDouble(parts[5]), //startPrice
                Double.parseDouble(parts[6]), //currentPrice
                LocalDateTime.parse(parts[7]), //startTime
                LocalDateTime.parse(parts[8]), //endTime
                imgPath,  //imagePath (Thêm mới)
                sId       //sellerId (Thêm mới)
        );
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
        // NGĂN CHẶN CẬP NHẬT NẾU ĐANG CHỜ DUYỆT HOẶC ĐÃ CHỐT SỔ (PAID/CANCELED/REJECTED)
        if (status == ProductStatus.PENDING || status == ProductStatus.PAID || status == ProductStatus.CANCELED || status == ProductStatus.REJECTED) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(startTime)) {
            status = ProductStatus.APPROVED;
        } else if (now.isAfter(endTime)) {
            long minutesPassed = java.time.Duration.between(endTime, now).toMinutes();
            if (minutesPassed >= 60) {
                status = ProductStatus.CANCELED; // Quá 1 tiếng không thanh toán -> Hủy
            } else {
                status = ProductStatus.CLOSED;   // Trong vòng 1 tiếng -> Chờ thanh toán
            }
        } else {
            status = ProductStatus.OPEN;
        }
    }

    public void setStatus(ProductStatus status) {
        this.status = status;
    }
    //Gọi thuộc tính cơ bản
    public String getProId() {return proId;}
    public String getProName() {return proName;}
    public String getProType() {return proType;}
    public String getDescription() {return description;}
    public ProductStatus getStatus() {return status;}

    //Gọi thuộc tính cần thiết
    public double getStartPrice() {return startPrice;}
    public double getCurrentPrice() {return currentPrice;}
    public LocalDateTime getStartTime() {return startTime;}
    public LocalDateTime getEndTime() {return endTime;}

    // THÊM MỚI: Getter cho ảnh và người bán
    public String getImagePath() {return imagePath;}
    public String getSellerId() {return sellerId;}

    //Thay đổi thuộc tính sau khi lưu
    public void setProName(String proName) {
        this.proName = proName;
    }
    public void setProType(String proType) {
        this.proType = proType;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setStartPrice(double startPrice) {
        this.startPrice = startPrice;
    }

    //Thuộc tính cần thiết cho đấu giá
    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    // =======================================================
    // TÍNH NĂNG MỚI: Bổ sung hàm setStartTime để sửa lỗi ở file AuctionApp
    // =======================================================
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    // THÊM MỚI: Setter cho ảnh và người bán
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    //Định dạng lưu thông tin vào file
    public String toFileString() {
        // Xử lý an toàn null trước khi lưu
        String img = (imagePath != null && !imagePath.isEmpty()) ? imagePath : "NONE";
        String sId = (sellerId != null && !sellerId.isEmpty()) ? sellerId : "NONE";

        return proId + "|" +
                proName + "|" +
                proType + "|" +
                description + "|" +
                status + "|" +
                startPrice + "|" +
                currentPrice + "|" +
                startTime + "|" +
                endTime + "|" +
                img + "|" +   // Nối thêm ảnh
                sId;          // Nối thêm ID người bán
    }
}