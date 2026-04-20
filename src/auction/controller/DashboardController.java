package controller;

import view.MainDashboardView;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DashboardController {
    private MainDashboardView view;

    public DashboardController(MainDashboardView view) {
        this.view = view;
        initEventHandlers();
    }

    // Nơi gắn các sự kiện click chuột
    private void initEventHandlers() {
        view.getBtnLogout().setOnAction(event -> {
            System.out.println("Đang xử lý đăng xuất...");

            // 1. Lấy cái khung cửa sổ (Stage) hiện tại đang chứa nút Đăng xuất
            Stage currentStage = (Stage) view.getBtnLogout().getScene().getWindow();

            // 2. Đóng cửa sổ Dashboard lại
            currentStage.close();

            // 3. Khởi động lại ứng dụng (Mở lại giao diện Login mặc định ban đầu)
            try {
                new view.AuctionApp().start(new Stage());
                // Lưu ý: Nếu AuctionApp của bạn nằm ở package khác thì nhớ đổi tên package ở đây nhé
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        view.getBtnViewProfile().setOnAction(event -> {
            System.out.println("Mở trang Hồ sơ cá nhân!");
        });
    }
}