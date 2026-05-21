package auction.network;

import java.io.*;
import java.net.*;
import java.util.*;

public class AuctionServer {
    private static final Set<PrintWriter> clientWriters = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        System.out.println("🚀 TRẠM MÁY CHỦ 'INNOVATION FIVE' ĐANG TRỰC TUYẾN...");

        try (ServerSocket serverSocket = new ServerSocket(8888)) {
            System.out.println("✅ Đang lắng nghe kết nối trên Port 8888...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                clientWriters.add(out);

                System.out.println("🌐 Thiết bị mới đã kết nối: " + socket.getInetAddress().getHostAddress());

                String message;
                // Nhận tín hiệu đấu giá từ giao diện của một người dùng...
                while ((message = in.readLine()) != null) {
                    System.out.println("📥 Nhận được: " + message);

                    // ... Lập tức phát (broadcast) cho TẤT CẢ các giao diện khác để nảy số
                    synchronized (clientWriters) {
                        for (PrintWriter writer : clientWriters) {
                            writer.println(message);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("🔌 Một thiết bị đã ngắt kết nối.");
            } finally {
                if (out != null) {
                    clientWriters.remove(out);
                }
            }
        }
    }
}
