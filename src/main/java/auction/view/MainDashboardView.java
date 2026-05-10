package auction.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainDashboardView {
    private BorderPane root;
    private BidTabView bidTabView;
    private SellTabView sellTabView;
    // Định nghĩa các nút là các trường lớp
    private Button btnLogout;
    private Button btnViewProfile;

    public MainDashboardView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6f9;");
        bidTabView = new BidTabView();
        sellTabView = new SellTabView();
        initUI();
        setupLogic();
    }

    private void initUI() {
        HBox topNavBar = new HBox(20);
        topNavBar.setPadding(new Insets(15, 30, 15, 30));
        topNavBar.setStyle("-fx-background-color: #2c3e50;");
        topNavBar.setAlignment(Pos.CENTER_LEFT);

        Label logoLabel = new Label("HỆ THỐNG ĐẤU GIÁ");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logoLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Khởi tạo các trường lớp
        btnViewProfile = new Button("Hồ sơ (User)");
        btnLogout = new Button("Đăng xuất");

        topNavBar.getChildren().addAll(logoLabel, spacer, btnViewProfile, btnLogout);
        root.setTop(topNavBar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab bidTab = new Tab("Sàn Đấu Giá");
        bidTab.setContent(bidTabView.getView());

        Tab sellTab = new Tab("Đăng Bán");
        sellTab.setContent(sellTabView.getView());

        tabPane.getTabs().addAll(bidTab, sellTab);
        root.setCenter(tabPane);
    }

    private void setupLogic() {
        sellTabView.getBtnSubmit().setOnAction(e -> {
            String name = sellTabView.getTxtProductName().getText();
            String price = sellTabView.getTxtStartPrice().getText();
            String startTime = sellTabView.getStartTime();
            String endTime = sellTabView.getEndTime();
            String path = sellTabView.getImagePath();

            bidTabView.addProductCard(name, price, startTime, endTime, path);
        });
    }

    // Các phương thức getter công khai
    public BorderPane getRoot() { return root; }
    public Button getBtnLogout() { return btnLogout; }
    public Button getBtnViewProfile() { return btnViewProfile; }
}