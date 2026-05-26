package auction.utils;

import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

public class ImageUtils {

    // Đọc file ảnh từ máy tính và biến thành chuỗi Base64
    public static String saveImage(File selectedImage) {
        if (selectedImage == null || !selectedImage.exists()) {
            return "NONE";
        }

        try {
            // Đọc toàn bộ dung lượng bức ảnh
            byte[] fileContent = Files.readAllBytes(selectedImage.toPath());

            // Mã hóa thành chuỗi văn bản để nhét vừa vào Firebase
            return Base64.getEncoder().encodeToString(fileContent);

        } catch (Exception e) {
            e.printStackTrace();
            return "NONE";
        }
    }
}