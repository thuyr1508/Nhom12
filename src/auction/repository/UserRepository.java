package auction.repository;

import auction.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private List<User> users = new ArrayList<>();

    // Thêm user
    public void addUser(User user) {
        users.add(user);
    }

    // Lấy danh sách user
    public List<User> getAllUsers() {
        return users;
    }

    // Tìm theo userId
    public User findById(String userId) {

        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }

        return null;
    }

    // Tìm theo userName
    public User findByUserName(String userName) {

        for (User user : users) {
            if (user.getUserName().equals(userName)) {
                return user;
            }
        }

        return null;
    }

}