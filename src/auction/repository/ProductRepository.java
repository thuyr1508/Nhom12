package auction.repository;

import auction.model.Product;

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
