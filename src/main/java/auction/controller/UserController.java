package auction.controller;

import auction.model.User;
import auction.repository.UserRepository;
import java.util.List;

public class UserController {
    private UserRepository repo;
    private List<User> users;

    public UserController() {
        repo = new UserRepository();
        users = repo.loadUsers(); // Tự động load dữ liệu khi khởi tạo
    }

    // Xử lý Đăng nhập
    public boolean login(String input, String password) {
        return users.stream().anyMatch(u ->
                (u.getUsername().equals(input) || u.getCccd().equals(input)) && u.getPassword().equals(password)
        );
    }

    // Xử lý Đăng ký
    public String register(User newUser, String confirmPass) {
        if (newUser.getUsername().isEmpty() || newUser.getPassword().isEmpty()) {
            return "Vui lòng điền đầy đủ thông tin!";
        }
        if (!newUser.getPassword().equals(confirmPass)) {
            return "Mật khẩu xác thực không khớp!";
        }
        boolean exists = users.stream().anyMatch(u ->
                u.getUsername().equals(newUser.getUsername()) || u.getCccd().equals(newUser.getCccd())
        );
        if (exists) {
            return "Tên đăng nhập hoặc CCCD đã tồn tại!";
        }

        users.add(newUser);
        repo.saveUsers(users);
        return "SUCCESS";
    }

    // Xử lý Quên mật khẩu
    public boolean resetPassword(String cccd, String verifyInfo, String newPassword) {
        for (User u : users) {
            if (u.getCccd().equals(cccd) && (u.getPhone().equals(verifyInfo) || u.getEmail().equals(verifyInfo))) {
                u.setPassword(newPassword);
                repo.saveUsers(users);
                return true;
            }
        }
        return false;
    }
}