package auction.model;

import auction.mode.ProductStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {

    // Hàm tiện ích tạo product
    private Product makeProduct(ProductStatus status, LocalDateTime start, LocalDateTime end) {
        return new Product(
                "P_TEST", "Sản phẩm test", "Electronics", "Mô tả",
                status, 100_000, 100_000,
                start, end, null, "S1"
        );
    }

    // Test 1: Sản phẩm đang trong thời gian mở → OPEN
    @Test
    void updateStatus_dangTrongThoiGian_trangThaiOpen() {
        Product p = makeProduct(
                ProductStatus.APPROVED,
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusMinutes(30)
        );
        p.updateStatus();
        assertEquals(ProductStatus.OPEN, p.getStatus());
    }

    // Test 2: Hết giờ nhưng chưa quá 60 phút → CLOSED (chờ thanh toán)
    @Test
    void updateStatus_vuaHetGio_trangThaiClosed() {
        Product p = makeProduct(
                ProductStatus.OPEN,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusMinutes(10)
        );
        p.updateStatus();
        assertEquals(ProductStatus.CLOSED, p.getStatus());
    }

    // Test 3: Quá 60 phút sau khi kết thúc → CANCELED
    @Test
    void updateStatus_qua60Phut_trangThaiCanceled() {
        Product p = makeProduct(
                ProductStatus.OPEN,
                LocalDateTime.now().minusHours(5),
                LocalDateTime.now().minusHours(2)
        );
        p.updateStatus();
        assertEquals(ProductStatus.CANCELED, p.getStatus());
    }

    // Test 4: Sản phẩm PENDING → không bị thay đổi trạng thái
    @Test
    void updateStatus_dangPending_khongThayDoi() {
        Product p = makeProduct(
                ProductStatus.PENDING,
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusMinutes(30)
        );
        p.updateStatus();
        assertEquals(ProductStatus.PENDING, p.getStatus());
    }

    // Test 5: Sản phẩm PAID → không bị thay đổi trạng thái
    @Test
    void updateStatus_daPaid_khongThayDoi() {
        Product p = makeProduct(
                ProductStatus.PAID,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1)
        );
        p.updateStatus();
        assertEquals(ProductStatus.PAID, p.getStatus());
    }

    // Test 6: Sản phẩm CANCELED → không bị thay đổi trạng thái
    @Test
    void updateStatus_daCanceled_khongThayDoi() {
        Product p = makeProduct(
                ProductStatus.CANCELED,
                LocalDateTime.now().minusHours(3),
                LocalDateTime.now().minusHours(2)
        );
        p.updateStatus();
        assertEquals(ProductStatus.CANCELED, p.getStatus());
    }

    // Test 7: setCurrentPrice cập nhật đúng
    @Test
    void setCurrentPrice_capNhatDung() {
        Product p = makeProduct(
                ProductStatus.OPEN,
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusMinutes(30)
        );
        p.setCurrentPrice(500_000);
        assertEquals(500_000, p.getCurrentPrice());
    }
}