package auction.service;

import java.time.LocalDateTime;
import java.util.concurrent.CopyOnWriteArrayList;

// THÔNG BÁO
// Gửi thông tin khi có bid mới, cập nhật cho tất cả client
public class RealtimeService {
    // danh sách client đang online
    private final CopyOnWriteArrayList<ClientSession> clients = new CopyOnWriteArrayList<>();

    // Đăng ký client
    // thêm client vào danh sách realtime
    public void register(ClientSession client) {
        clients.add(client);
    }

    // Hủy đăng ký
    // xóa client khỏi danh sách realtime
    public void remove(ClientSession client) {
        clients.remove(client);
    }

    // gửi realtime cho tất cả client khi có bid mới
    public void broadcastBidUpdate(String productId, String bidderId, double amount, LocalDateTime endTime) {
        for (ClientSession client : clients) {
            client.send("BID_UPDATE|" + productId + "|" + bidderId + "|" + amount + "|" + endTime);
        }
    }
    // gửi realtime khi đấu giá kết thúc
    public void broadcastAuctionResult(String productId, String winnerId, double finalPrice) {
        for (ClientSession client : clients) {
            client.send("AUCTION_RESULT|" + productId + "|" + winnerId + "|" + finalPrice);
        }
    }
}