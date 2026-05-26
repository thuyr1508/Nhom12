package auction.repository;

import auction.model.User;
import auction.model.Admin;
import com.google.firebase.database.*;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepository {
    private final DatabaseReference userRef;
    private List<User> users = new ArrayList<>();
    private Runnable onDataChangedCallback;

    public UserRepository() {
        this.userRef = FirebaseConfig.getRef().child("users");

        this.userRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<User> newList = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    try {
                        String userId = snapshot.child("userId").getValue(String.class);
                        String username = snapshot.child("username").getValue(String.class);
                        String fullName = snapshot.child("fullName").getValue(String.class);
                        String dob = snapshot.child("dob").getValue(String.class);
                        String cccd = snapshot.child("cccd").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String password = snapshot.child("password").getValue(String.class);
                        Boolean isActive = snapshot.child("active").getValue(Boolean.class);
                        Double balance = snapshot.child("balance").getValue(Double.class);

                        User user;
                        if ("admin".equals(username)) {
                            user = new Admin(userId, username, fullName, dob, cccd, phone, email, password);
                        } else {
                            user = new User(userId, username, fullName, dob, cccd, phone, email, password);
                        }

                        if (isActive != null) user.setActive(isActive);
                        if (balance != null) user.setBalance(balance);

                        newList.add(user);
                    } catch (Exception e) {
                        System.out.println("Lỗi parse User: " + e.getMessage());
                    }
                }
                users = newList;
                System.out.println("🔄 Dữ liệu User đồng bộ từ Firebase! Tổng: " + users.size());

                if (onDataChangedCallback != null) {
                    Platform.runLater(onDataChangedCallback);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {}
        });
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChangedCallback = callback;
    }

    public void loadUsers() {
        // Không cần code vì Firebase tự động load liên tục
    }

    public void saveUsers(List<User> userList) {
        for (User u : userList) {
            addUser(u);
        }
        this.users = userList;
    }

    public void addUser(User user) {
        // Đóng gói thủ công để tương thích tuyệt đối với Firebase
        Map<String, Object> map = new HashMap<>();
        map.put("userId", user.getUserId());
        map.put("username", user.getUsername());
        map.put("fullName", user.getFullName());
        map.put("dob", user.getDob());
        map.put("cccd", user.getCccd());
        map.put("phone", user.getPhone());
        map.put("email", user.getEmail());
        map.put("password", user.getPassword());
        map.put("active", user.isActive());
        map.put("balance", user.getBalance());

        userRef.child(user.getUserId()).setValueAsync(map);
    }

    public List<User> getAllUsers() {
        return users;
    }

    public User findById(String userId) {
        if (userId == null) return null;
        for (User u : users) {
            if (userId.equals(u.getUserId())) return u;
        }
        return null;
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        for (User u : users) {
            if (username.equals(u.getUsername())) return u;
        }
        return null;
    }
}