package auction.mode;

//Thêm trạng thái của sản phẩm khi gửi đến admin
public enum ProductStatus {
    PENDING("Chờ duyệt"),
    APPROVED("Đã duyệt"),
    REJECTED("Bị từ chối"),
    OPEN("Đang đấu giá"),
    CLOSED("Đã kết thúc");

    private final String vietnamese;

    //Constructor
    ProductStatus(String vietnamese) {
        this.vietnamese = vietnamese;
    }
    public String getVietnamese() {
        return vietnamese;
    }
}
