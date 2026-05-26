package auction.mode;

public enum ProductStatus {
    PENDING("Chờ duyệt"),
    APPROVED("Đã duyệt"),
    REJECTED("Bị từ chối"),
    OPEN("Đang đấu giá"),
    CLOSED("Chờ thanh toán"),
    PAID("Đã thanh toán"),
    CANCELED("Bị hủy");

    private final String vietnamese;

    ProductStatus(String vietnamese) {
        this.vietnamese = vietnamese;
    }
    public String getVietnamese() {
        return vietnamese;
    }
}