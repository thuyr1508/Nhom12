package auction.repository;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseConfig {
    private static DatabaseReference databaseReference;

    public static void initFirebase() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                // Đọc chiếc chìa khóa JSON ông vừa tải về
                FileInputStream serviceAccount = new FileInputStream("firebase-key.json");

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        // ⚠️ QUAN TRỌNG: SỬA LẠI ĐƯỜNG LINK DATABASE CỦA ÔNG VÀO ĐÂY
                        .setDatabaseUrl("https://app-dau-gia-default-rtdb.firebaseio.com/")
                        .build();

                FirebaseApp.initializeApp(options);
                databaseReference = FirebaseDatabase.getInstance().getReference();
                System.out.println("🔥 Kết nối Đám mây Firebase thành công!");
            }
        } catch (IOException e) {
            System.out.println("❌ Lỗi khởi tạo Firebase: " + e.getMessage());
        }
    }

    public static DatabaseReference getRef() {
        if (databaseReference == null) {
            initFirebase();
        }
        return databaseReference;
    }
}