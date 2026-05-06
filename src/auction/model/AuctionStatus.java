package auction.model;

// trạng thái
public enum AuctionStatus {
    PENDING, // chờ admin duyệt
    APPROVED, // đã duyệt, chờ lên sàn
    ACTIVE, // đang đấu giá
    FINISHED, // đã kết thúc
    PAID, // người thắng đã thanh toán
    CANCELED, // bị hủy
    REJECTED // admin từ chối
}