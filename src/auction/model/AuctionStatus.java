package auction.model;

// trạng thái
public enum AuctionStatus {
    OPEN, // vừa tạo
    RUNNING, // đang đấu giá
    FINISHED, // đã kết thúc
    PAID, // đã thanh toán
    CANCELED // bị hủy
}