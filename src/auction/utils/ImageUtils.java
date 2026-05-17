package auction.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class ImageUtils {
    private static final String IMAGE_FOLDER = "database/images/";

    //Copy ảnh vào thư mục project
    public static String saveImage(File selectedImage) {
        if (selectedImage == null) {
            return null;
        }

        try {
            //Tạo folder nếu chưa có
            File folder = new File(IMAGE_FOLDER);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            //Đổi tên file tránh trùng
            String newFileName = UUID.randomUUID() + "_" + selectedImage.getName();

            File destination = new File(IMAGE_FOLDER + newFileName);

            //Copy file
            Files.copy(selectedImage.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            //Trả về path để lưu
            return destination.getPath();

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
