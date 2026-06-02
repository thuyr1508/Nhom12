package auction.service;

import auction.dto.BidResult;
import auction.event.AuctionEventPublisher;
import auction.exception.BidTooLowException; //Giá đặt thấp hơn và giá bằng giá hiện tại
import auction.exception.InvalidBidAmountException; //Bid có số tiền âm và số tiền bằng 0
import auction.exception.ProductAuctionClosedException; //Bid khi phiên đã đóng
import auction.exception.ProductNotActiveException; //Bid khi phiên chưa duyệt
import auction.mode.ProductStatus;
import auction.model.BidTransaction;
import auction.model.Product;
import auction.repository.BidRepository;
import auction.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BidServiceTest {

    private BidService bidService;
    private BidRepository mockBidRepo;
    private RealtimeService mockRealtimeService;
    private AuctionEventPublisher mockPublisher;
    private UserRepository mockUserRepo;
    private NotificationService mockNotificationService;

    @BeforeEach
    void setUp() {
        // Mockito tạo các object giả — không kết nối Firebase thật
        mockBidRepo = Mockito.mock(BidRepository.class);
        mockRealtimeService = Mockito.mock(RealtimeService.class);
        mockPublisher = Mockito.mock(AuctionEventPublisher.class);
        mockUserRepo = Mockito.mock(UserRepository.class);
        mockNotificationService = Mockito.mock(NotificationService.class);

        bidService = new BidService(
                mockBidRepo,
                mockRealtimeService,
                mockPublisher,
                mockUserRepo,
                mockNotificationService
        );
    }

    // Hàm tiện ích tạo sản phẩm đang mở để dùng lại trong nhiều test
    private Product makeOpenProduct(String id, double currentPrice, LocalDateTime endTime) {
        return new Product(
                id, "Sản phẩm test", "Electronics", "Mô tả test",
                ProductStatus.OPEN,
                currentPrice, currentPrice,
                LocalDateTime.now().minusMinutes(5),
                endTime,
                null, "SELLER_01"
        );
    }

    // Test 1: Bid hợp lệ → thành công, giá được cập nhật
    @Test
    void placeBid_hopLe_thanhCong() {
        Product product = makeOpenProduct("P1", 100_000, LocalDateTime.now().plusMinutes(30));
        when(mockBidRepo.findLatestByProductId("P1")).thenReturn(null);

        BidResult result = bidService.placeBid(product, "USER_01", 200_000);

        assertTrue(result.isSuccess());
        assertEquals(200_000, product.getCurrentPrice());
        verify(mockBidRepo, times(1)).save(any(BidTransaction.class));
    }

    // Test 2: Bid thấp hơn giá hiện tại → ném BidTooLowException
    @Test
    void placeBid_giaTuaThap_nemException() {
        Product product = makeOpenProduct("P2", 100_000, LocalDateTime.now().plusMinutes(30));

        assertThrows(BidTooLowException.class, () ->
                bidService.placeBid(product, "USER_01", 50_000)
        );
    }

    // Test 3: Bid bằng đúng giá hiện tại → cũng phải bị từ chối
    @Test
    void placeBid_giaBang_nemException() {
        Product product = makeOpenProduct("P3", 100_000, LocalDateTime.now().plusMinutes(30));

        assertThrows(BidTooLowException.class, () ->
                bidService.placeBid(product, "USER_01", 100_000)
        );
    }

    // Test 4: Bid số tiền âm → ném InvalidBidAmountException
    @Test
    void placeBid_giaAm_nemException() {
        Product product = makeOpenProduct("P4", 100_000, LocalDateTime.now().plusMinutes(30));

        assertThrows(InvalidBidAmountException.class, () ->
                bidService.placeBid(product, "USER_01", -500)
        );
    }

    // Test 5: Bid số tiền bằng 0 → ném InvalidBidAmountException
    @Test
    void placeBid_giaZero_nemException() {
        Product product = makeOpenProduct("P5", 100_000, LocalDateTime.now().plusMinutes(30));

        assertThrows(InvalidBidAmountException.class, () ->
                bidService.placeBid(product, "USER_01", 0)
        );
    }

    // Test 6: Bid khi phiên đã đóng → ném ProductAuctionClosedException
    @Test
    void placeBid_phienDaDong_nemException() {
        Product product = new Product(
                "P6", "Sản phẩm cũ", "Art", "Mô tả",
                ProductStatus.CLOSED,
                100_000, 200_000,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusMinutes(10),
                null, "SELLER_01"
        );
        when(mockBidRepo.findLatestByProductId("P6")).thenReturn(null);

        assertThrows(ProductAuctionClosedException.class, () ->
                bidService.placeBid(product, "USER_01", 300_000)
        );
    }

    // Test 7: Bid khi phiên đang PENDING (chưa duyệt) → ném ProductNotActiveException
    @Test
    void placeBid_phienPending_nemException() {
        Product product = new Product(
                "P7", "Sản phẩm mới", "Vehicle", "Mô tả",
                ProductStatus.PENDING,
                100_000, 100_000,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(3),
                null, "SELLER_01"
        );

        assertThrows(ProductNotActiveException.class, () ->
                bidService.placeBid(product, "USER_01", 200_000)
        );
    }

    // Test 8: Anti-sniping — bid trong 10 giây cuối phải gia hạn thêm 60 giây
    @Test
    void placeBid_trong10GiayChot_giaHanThem60Giay() {
        LocalDateTime originalEnd = LocalDateTime.now().plusSeconds(5); // còn 5 giây
        Product product = makeOpenProduct("P8", 100_000, originalEnd);
        when(mockBidRepo.findLatestByProductId("P8")).thenReturn(null);

        bidService.placeBid(product, "USER_01", 150_000);

        // Thời gian kết thúc phải dài hơn thời gian gốc
        assertTrue(product.getEndTime().isAfter(originalEnd),
                "Phải gia hạn khi bid trong 10 giây cuối");
    }

    // Test 9: Bid bình thường (còn nhiều thời gian) → KHÔNG gia hạn
    @Test
    void placeBid_nhieuThoiGian_khongGiaHan() {
        LocalDateTime originalEnd = LocalDateTime.now().plusMinutes(30);
        Product product = makeOpenProduct("P9", 100_000, originalEnd);
        when(mockBidRepo.findLatestByProductId("P9")).thenReturn(null);

        bidService.placeBid(product, "USER_01", 150_000);

        assertEquals(originalEnd, product.getEndTime(),
                "Không được gia hạn khi còn nhiều thời gian");
    }

    // Test 10: Sau khi bid thành công, event phải được publish
    @Test
    void placeBid_thanhCong_phatEventBid() {
        Product product = makeOpenProduct("P10", 100_000, LocalDateTime.now().plusMinutes(30));
        when(mockBidRepo.findLatestByProductId("P10")).thenReturn(null);

        bidService.placeBid(product, "USER_01", 200_000);

        // Kiểm tra publishBidEvent được gọi đúng 1 lần
        verify(mockPublisher, times(1)).publishBidEvent(any());
    }
}