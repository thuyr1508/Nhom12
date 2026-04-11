package auction.repository;

import auction.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private List<User> danhSachUser = new ArrayList<>();

    // Thêm user
    public void themUser(User user) {
        danhSachUser.add(user);
    }

    // Lấy tất cả user
    public List<User> layTatCaUser() {
        return danhSachUser;
    }

    // Tìm user theo id
    public User timTheoId(String id) {
        for (User user : danhSachUser) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    // Tìm user theo tên đăng nhập
    public User timTheoTenDangNhap(String tenDangNhap) {
        for (User user : danhSachUser) {
            if (user.getTenDangNhap().equals(tenDangNhap)) {
                return user;
            }
        }
        return null;
    }

    // Xóa user
    public void xoaUser(User user) {
        danhSachUser.remove(user);
    }
}