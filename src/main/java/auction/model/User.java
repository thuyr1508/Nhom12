package auction.model;

public class User {
    private String username, fullName, dob, cccd, phone, email, password;

    public User(String username, String fullName, String dob, String cccd, String phone, String email, String password) {
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.cccd = cccd;
        this.phone = phone;
        this.email = email;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getCccd() { return cccd; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return username + "|" + fullName + "|" + dob + "|" + cccd + "|" + phone + "|" + email + "|" + password;
    }
}
