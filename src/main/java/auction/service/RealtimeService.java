package auction.service;

import java.time.LocalDateTime;
import java.util.concurrent.CopyOnWriteArrayList;

// THÔNG BÁO
// Gửi thông tin khi có bid mới, cập nhật cho tất cả client
public class RealtimeService {
    private final CopyOnWriteArrayList<ClientSession> clients = new CopyOnWriteArrayList<>();

    // Đăng ký client
    public void register(ClientSession client) {
        clients.add(client);
    }

    // Hủy đăng ký
    public void remove(ClientSession client) {
        clients.remove(client);
    }

    // gửi realtime cho tất cả client
    public void broadcastBidUpdate(String productId, String bidderId, double amount, LocalDateTime endTime) {
        for (ClientSession client : clients) {
            client.send("BID_UPDATE|" + productId + "|" + bidderId + "|" + amount + "|" + endTime);
        }
    }
}