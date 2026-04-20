package auction.repository;

import auction.model.Product;

import java.time.LocalDateTime;
import java.util.*;
import java.io.*;

public class ProductRepository {
    //Khai báo đường dẫn
    private static final String FILE_PATH = "database/products.txt";

    //Lưu sản phẩm
    public static void saveProduct(Product product) {
        try {
            File folder = new File("database");
            if (!folder.exists()) {
                folder.mkdir(); //Tạo folder nếu chưa có
            }

            //Mở file để ghi
            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(FILE_PATH, true) //true = append
            );

            writer.write(product.toFileString());
            writer.newLine();
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Đọc tất cả các sản phẩm (đã chuyển sang Product)
    public static List<Product> readAllProducts() {
        List<Product> list = new ArrayList<>();

        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) return list;

            BufferedReader reader = new BufferedReader(new FileReader(file));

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

    //Update thông tin sau khi lưu file
    // //Ghi đè file
    public static void writeAllProducts(List<Product> products) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false));
            for (Product p : products) {
                writer.write(p.toFileString());
                writer.newLine();
            }

            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Tìm kiếm sản phẩm theo ID khi cập nhật thông tin
    public static Product findById(String proId) {
        List<Product> products = readAllProducts();

        for (Product p : products) {
            if (p.getProId().equals(proId)) {
                return p;
            }
        }

        return null;
    }

    //Cập nhật thông tin
    public static void updateProductFlexible(
            String proId,
            String newProName,
            String newProType,
            String newDescription,
            Double newStartPrice,
            LocalDateTime newEndTime) {
        List<Product> products = readAllProducts();

        for (Product p : products) {
            if (p.getProId().equals(proId)) {
                //Cập nhật lại tên
                if (newProName != null && !newProName.trim().isEmpty()) {
                    p.setProName(newProName);
                }
                //Cập nhật lại kiểu
                if (newProType != null && !newProType.trim().isEmpty()) {
                    p.setProType(newProType);
                }
                //Cập nhật mô tả
                if (newDescription != null && !newDescription.trim().isEmpty()) {
                    p.setDescription(newDescription);
                }
                //Cập nhật giá khởi điểm
                if (newStartPrice != null && newStartPrice > 0) {
                    p.setStartPrice(newStartPrice);
                }
                if (newEndTime != null) {
                    p.setEndTime(newEndTime);
                }

                break;
            }
        }

        //Ghi đè lại file sau khi cập nhật
        writeAllProducts(products);
    }

    //Chức năng tìm kiếm sản phẩm theo tên
    public static List<Product> searchByName(String keyword) {
        List<Product> result = new ArrayList<>();
        List<Product> allProducts = readAllProducts();

        for (Product p : allProducts) {
            if (p.getProName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }
}
