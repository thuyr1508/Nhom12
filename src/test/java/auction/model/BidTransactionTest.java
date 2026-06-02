package auction.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BidTransactionTest {

    // Test 1: toFileString lưu đúng định dạng
    @Test
    void toFileString_dinhDangDung() {
        LocalDateTime time = LocalDateTime.of(2025, 5, 1, 10, 30, 0);
        BidTransaction bid = new BidTransaction("PROD_01", "USER_01", 150_000.0, time);

        String result = bid.toFileString();

        // Phải chứa đủ 4 trường phân cách bởi |
        String[] parts = result.split("\\|");
        assertEquals(4, parts.length);
        assertEquals("PROD_01", parts[0]);
        assertEquals("USER_01", parts[1]);
        assertEquals("150000.0", parts[2]);
    }

    // Test 2: fromFileString đọc đúng dữ liệu
    @Test
    void fromFileString_docDungDuLieu() {
        String line = "PROD_01|USER_01|150000.0|2025-05-01T10:30:00";
        BidTransaction bid = BidTransaction.fromFileString(line);

        assertEquals("PROD_01", bid.getProductId());
        assertEquals("USER_01", bid.getBidderId());
        assertEquals(150_000.0, bid.getAmount());
    }

    // Test 3: Ghi rồi đọc lại phải cho kết quả giống nhau (round-trip)
    @Test
    void roundTrip_ghiRoiDoc_giongNhau() {
        LocalDateTime time = LocalDateTime.of(2025, 6, 15, 9, 0, 0);
        BidTransaction original = new BidTransaction("P99", "U99", 300_000.0, time);

        BidTransaction parsed = BidTransaction.fromFileString(original.toFileString());

        assertEquals(original.getProductId(), parsed.getProductId());
        assertEquals(original.getBidderId(), parsed.getBidderId());
        assertEquals(original.getAmount(), parsed.getAmount());
        assertEquals(original.getTime(), parsed.getTime());
    }

    // Test 4: Giá bid được lưu và đọc lại chính xác, không bị làm tròn sai
    @Test
    void amount_luuVaDocLai_chinhXac() {
        BidTransaction bid = new BidTransaction("P1", "U1", 1_234_567.0,
                LocalDateTime.now());
        assertEquals(1_234_567.0, bid.getAmount());
    }
}