package auction.model;

public class User {
    private int userId;
    private String userName;
    private String userEmail;
    private String password;
    private boolean isLoggedIn;

    //Khởi tạo User
    public User(int userId, String userName, String userEmail, String password, boolean isLoggedIn) {
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.password = password;
        this.isLoggedIn = false;
    }

    public int getUserId() {return userId;}

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() { return userEmail;}

    public String getPassword() {return password;}

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    //login
    public boolean login(String userName, String password) {
        if (this.userName.equals(userName) && this.password.equals(password)) {
            isLoggedIn = true;
            System.out.println("Đăng nhập thành công!");
            return true;
        } else {
            System.out.println("Tên đăng nhập hoặc mật khẩu không đúng. Vui lòng nhập lại!");
            return false;
        }
    }

    //logout
    public void logout() {
        if (isLoggedIn) {
            isLoggedIn = false;
            System.out.println("Đăng xuất hệ thống thành công!");
        } else {
            System.out.println("Bạn chưa đăng nhập hệ thống!");
        }
    }
}
