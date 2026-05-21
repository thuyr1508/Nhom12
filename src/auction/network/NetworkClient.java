package auction.network;

import java.io.*;
import java.net.Socket;

public class NetworkClient {
    private Socket socket;
    private PrintWriter out;

    public void connect(String serverIp, int port, MessageListener listener) {
        new Thread(() -> {
            try {
                socket = new Socket(serverIp, port);
                out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                System.out.println("✅ Giao diện đã kết nối vào Sàn Đấu Giá Trung Tâm!");

                String message;
                // Bắt sóng: Khi Server gửi giá mới, lập tức báo cho Giao diện
                while ((message = in.readLine()) != null) {
                    listener.onMessageReceived(message);
                }
            } catch (Exception e) {
                System.out.println("❌ Không tìm thấy Server! Hãy kiểm tra lại IP.");
            }
        }).start();
    }

    // Gửi lệnh đấu giá từ UI lên Server
    public void sendBid(String productId, double amount, String bidderId) {
        if (out != null) {
            // Định dạng: BID|Mã_Sản_Phẩm|Số_Tiền|Người_Đặt
            out.println("BID|" + productId + "|" + amount + "|" + bidderId);
        }
    }

    public interface MessageListener {
        void onMessageReceived(String message);
    }
}