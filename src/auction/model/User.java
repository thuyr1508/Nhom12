package auction.model;

import java.util.UUID;

public class User {

    protected String userId;
    protected String userName;
    protected String email;
    protected String password;

    public User(String userName, String email, String password) {
        this.userId = UUID.randomUUID().toString();
        this.userName = userName;
        this.email = email;
        this.password = password;
    }

    public void login() {
        System.out.println("User đăng nhập: " + userName);
    }

    public void logout() {
        System.out.println("User đăng xuất: " + userName);
    }

    // Getter
    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }
}