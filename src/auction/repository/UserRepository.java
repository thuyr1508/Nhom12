package auction.repository;

import auction.model.User;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final String FILE_PATH = "database/users.txt";

    // Danh sách lưu trữ tạm thời trên RAM (Của nhóm)
    private List<User> users = new ArrayList<>();

    // THÊM MỚI: Tự động tải danh sách User từ file ngay khi hệ thống khởi động
    public UserRepository() {
        loadUsers();
    }

    // ==============================
    // 1. ĐỌC / GHI FILE (Của bạn Huy)
    // ==============================

    public List<User> loadUsers() {
        List<User> userList = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            this.users = userList;
            return userList;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // Bỏ qua dòng trống

                // NÂNG CẤP: Dùng hàm fromFileString để tự động phân biệt được ADMIN và BUYER
                User u = User.fromFileString(line);
                userList.add(u);
            }
        } catch (IOException e) {
            System.out.println("Lỗi đọc file: " + e.getMessage());
        }

        this.users = userList; // Cập nhật luôn vào danh sách nội bộ của Repository
        return userList;
    }

    public void saveUsers(List<User> userList) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (User u : userList) {
                // Sẽ tự động gọi hàm toString() đã được phân quyền (ra đuôi |ADMIN hoặc |BUYER)
                pw.println(u.toString());
            }
        } catch (IOException e) {
            System.out.println("Lỗi ghi file: " + e.getMessage());
        }
        this.users = userList; // Cập nhật đồng bộ
    }

    // ==============================
    // 2. CÁC HÀM TÌM KIẾM & THÊM (Của nhánh main)
    // ==============================

    public void addUser(User user) {
        users.add(user);
        saveUsers(users); // THÊM MỚI: Ghi đè xuống file luôn để không bị mất dữ liệu khi tắt app
    }

    public List<User> getAllUsers() {
        return users;
    }

    //Tìm kiếm bởi Id
    public User findById(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }

        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    //Tìm kiếm bởi userName
    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}