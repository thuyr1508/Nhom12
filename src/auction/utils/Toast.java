package auction.utils;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Toast {
    public static void show(String message, Stage ownerStage) {
        Popup popup = new Popup();
        popup.setAutoFix(true);
        popup.setAutoHide(true);

        Label label = new Label(message);
        // Style cho khung Toast giống mấy app xịn: Nền đen mờ, chữ trắng, bo góc
        label.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75); -fx-text-fill: white; " +
                "-fx-padding: 12px 20px; -fx-font-size: 14px; -fx-background-radius: 8px;");

        popup.getContent().add(label);

        // Hiển thị ở góc dưới cùng bên phải màn hình
        popup.setOnShown(e -> {
            popup.setX(ownerStage.getX() + ownerStage.getWidth() - popup.getWidth() - 20);
            popup.setY(ownerStage.getY() + ownerStage.getHeight() - popup.getHeight() - 20);
        });

        popup.show(ownerStage);

        // Đếm ngược 3 giây rồi tự động biến mất
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), evt -> popup.hide()));
        timeline.play();
    }
}