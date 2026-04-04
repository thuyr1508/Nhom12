package auction.model;

public class User {
    private int userId;
    private String userName;
    private String userEmail;
    private String password;

    //Khởi tạo User
    public User(int userId, String userName, String userEmail, String password) {
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.password = password;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserName() {
        return userName;
    }


}
