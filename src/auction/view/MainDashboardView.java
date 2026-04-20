package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainDashboardView {
    private BorderPane root;
    private Button btnLogout;
    private Button btnViewProfile;
    // Khai báo thêm các nút cần thiết khác...

    public MainDashboardView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9;");
        initUI();
    }

    private void initUI() {
        // --- THANH ĐIỀU HƯỚNG ---
        HBox topNavBar = new HBox(20);
        topNavBar.setPadding(new Insets(15, 30, 15, 30));
        topNavBar.setStyle("-fx-background-color: #2c3e50;");
        topNavBar.setAlignment(Pos.CENTER_LEFT);

        Label logoLabel = new Label("HỆ THỐNG ĐẤU GIÁ");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logoLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Khởi tạo các nút
        btnViewProfile = new Button("Hồ sơ (User)");
        btnLogout = new Button("Đăng xuất");

        topNavBar.getChildren().addAll(logoLabel, spacer, btnViewProfile, btnLogout);
        root.setTop(topNavBar);

        // --- KHU VỰC SẢN PHẨM ---
        FlowPane productContainer = new FlowPane();
        // ... (Đưa phần code vòng lặp tạo 6 thẻ sản phẩm vào đây) ...

        ScrollPane scrollPane = new ScrollPane(productContainer);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);
    }

    // Các hàm Getter để Controller có thể "gọi" được các nút này
    public BorderPane getRoot() { return root; }
    public Button getBtnLogout() { return btnLogout; }
    public Button getBtnViewProfile() { return btnViewProfile; }
}
