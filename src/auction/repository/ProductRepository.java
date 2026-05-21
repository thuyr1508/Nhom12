package auction.repository;

import auction.model.Product;

import java.time.LocalDateTime;
import java.util.*;
import java.io.*;

public class ProductRepository {

    private static final String FILE_PATH = "database/products.txt";

    // ==========================================
    // LƯU SẢN PHẨM
    // ==========================================
    public static void saveProduct(Product product) {

        try {

            File folder = new File("database");

            if (!folder.exists()) {
                folder.mkdir();
            }

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(FILE_PATH, true)
            );

            writer.write(product.toFileString());

            writer.newLine();

            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // ĐỌC TOÀN BỘ SẢN PHẨM
    // ==========================================
    public static List<Product> readAllProducts() {

        List<Product> list = new ArrayList<>();

        try {

            File file = new File(FILE_PATH);

            if (!file.exists()) {
                return list;
            }

            BufferedReader reader =
                    new BufferedReader(
                            new FileReader(file)
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                list.add(Product.fromFileString(line));
            }

            reader.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ==========================================
    // GHI ĐÈ FILE
    // ==========================================
    public static void writeAllProducts(List<Product> products) {

        try {

            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter(FILE_PATH, false)
                    );

            for (Product p : products) {

                writer.write(p.toFileString());

                writer.newLine();
            }

            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // TÌM SẢN PHẨM THEO ID
    // ==========================================
    public static Product findById(String proId) {

        List<Product> products = readAllProducts();

        for (Product p : products) {

            if (p.getProId().equals(proId)) {
                return p;
            }
        }

        return null;
    }

    // ==========================================
    // CẬP NHẬT SẢN PHẨM
    // ==========================================
    public static void updateProductFlexible(
            String proId,
            String newProName,
            String newProType,
            String newDescription,
            Double newStartPrice,
            LocalDateTime newEndTime,
            String newImagePath) {

        List<Product> products = readAllProducts();

        for (Product p : products) {

            if (p.getProId().equals(proId)) {

                // cập nhật tên
                if (newProName != null
                        && !newProName.trim().isEmpty()) {

                    p.setProName(newProName);
                }

                // cập nhật loại
                if (newProType != null
                        && !newProType.trim().isEmpty()) {

                    p.setProType(newProType);
                }

                // cập nhật mô tả
                if (newDescription != null
                        && !newDescription.trim().isEmpty()) {

                    p.setDescription(newDescription);
                }

                // cập nhật giá
                if (newStartPrice != null
                        && newStartPrice > 0) {

                    p.setStartPrice(newStartPrice);
                }

                // cập nhật thời gian
                if (newEndTime != null) {

                    p.setEndTime(newEndTime);
                }

                // cập nhật ảnh
                if (newImagePath != null
                        && !newImagePath.trim().isEmpty()) {

                    p.setImagePath(newImagePath);
                }

                break;
            }
        }

        // ghi đè file
        writeAllProducts(products);
    }

    // ==========================================
    // TÌM KIẾM SẢN PHẨM
    // ==========================================
    public static List<Product> searchByName(String keyword) {

        List<Product> result = new ArrayList<>();

        List<Product> allProducts = readAllProducts();

        for (Product p : allProducts) {

            if (p.getProName()
                    .toLowerCase()
                    .contains(keyword.toLowerCase())) {

                result.add(p);
            }
        }

        return result;
    }
}