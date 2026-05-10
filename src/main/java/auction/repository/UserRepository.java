package auction.repository;

import auction.model.User;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private final String FILE_PATH = "users.txt";

    public List<User> loadUsers() {
        List<User> userList = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return userList;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");
                if (d.length == 7) {
                    userList.add(new User(d[0], d[1], d[2], d[3], d[4], d[5], d[6]));
                }
            }
        } catch (IOException e) {
            System.out.println("Lỗi đọc file: " + e.getMessage());
        }
        return userList;
    }

    public void saveUsers(List<User> userList) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (User u : userList) {
                pw.println(u.toString());
            }
        } catch (IOException e) {
            System.out.println("Lỗi ghi file: " + e.getMessage());
        }
    }
}
