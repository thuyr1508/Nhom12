package auction.repository;

import auction.model.Notification;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileNotificationRepository implements NotificationRepository{
    private static final String FILE_PATH = "database/notification.txt";

    @Override
    public void save(Notification notification) {
        try {
            File file = new File(FILE_PATH);

            //Tạo thư mục nếu chưa có
            file.getParentFile().mkdirs();

            BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));

            writer.write(notification.toFileString());
            writer.newLine();

            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Notification> findByReceiverId(String receiverId) {
        List<Notification> result = new ArrayList<>();
        List<Notification> all = findAll();

        for (Notification notification : all) {
            if (notification.getReceiverId().equals(receiverId)) {
                result.add(notification);
            }
        }
        return result;
    }

    @Override
    public List<Notification> findAll() {
        List<Notification> result = new ArrayList<>();

        File file = new File(FILE_PATH);

        if(!file.exists()) {
            return result;
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                result.add(Notification.fromFileString(line));
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
    }
}
