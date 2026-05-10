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
    private final String FILE_PATH = "users.txt";

    // Danh sách lưu trữ tạm thời trên RAM (Của nhóm)
    private List<User> users = new ArrayList<>();

    // ==============================
    // 1. ĐỌC / GHI FILE (Của bạn Huy)
    // ==============================

    public List<User> loadUsers() {
        List<User> userList = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return userList;

        // Đã lôi phần đọc file ra khỏi hàm findById
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                // Kiểm tra đủ 7 thông tin như trong hàm toString() của User
                if (d.length == 7) {
                    userList.add(new User(d[0], d[1], d[2], d[3], d[4], d[5], d[6]));
                }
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
                pw.println(u.toString()); // Ghi vào file theo chuẩn phân cách |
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
    }

    public List<User> getAllUsers() {
        return users;
    }

    public User findById(String userId) {
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    // Đã sửa lại tên hàm thành findByUsername (chữ n thường)
    public User findByUsername(String username) {
        for (User user : users) {
            // Đã đổi getUserName() thành getUsername() để khớp với class User
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}