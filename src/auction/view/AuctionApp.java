package view;

import controller.UserController;
import model.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Parent;
public class AuctionApp extends Application {

    // Khai báo Controller để xử lý logic
    private UserController userController = new UserController();
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        showLogin();
    }

    // =====================================================================
    // HÀM XỬ LÝ CHUYỂN MÀN HÌNH MƯỢT MÀ (KHÔNG BỊ GIẬT/RESIZE CỬA SỔ)
    // =====================================================================
    private void switchView(Parent newRoot) {
        if (stage.getScene() == null) {
            // Lần khởi động đầu tiên: Tạo Scene gốc với kích thước chuẩn 900x700
            Scene scene = new Scene(newRoot, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Ứng dụng Đấu Giá");
            stage.show();
        } else {
            // Các lần chuyển form tiếp theo: Chỉ thay ruột, giữ nguyên khung Scene hiện tại
            stage.getScene().setRoot(newRoot);
        }
    }

    // =====================================================================
    // 1. GIAO DIỆN ĐĂNG NHẬP
    // =====================================================================
    public void showLogin() {
        VBox form = createFormLayout();

        Label lblTitle = new Label("ĐĂNG NHẬP");
        lblTitle.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 20 0;");

        TextField txtLoginInfo = new TextField();
        PasswordField txtPass = new PasswordField();

        Button btnLogin = new Button("Đăng nhập");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Hyperlink hlForgot = new Hyperlink("Quên mật khẩu?");
        Hyperlink hlReg = new Hyperlink("Chưa có tài khoản? Đăng ký ngay");

        // Xử lý sự kiện nút Đăng nhập
        btnLogin.setOnAction(e -> {
            boolean success = userController.login(txtLoginInfo.getText().trim(), txtPass.getText());
            if (success) {
                showAlert("Thông báo", "Đăng nhập thành công vào hệ thống đấu giá!");
                showMainDashboard();
            } else {
                showAlert("Lỗi", "Sai tên đăng nhập/CCCD hoặc mật khẩu!");
            }
        });

        // Xử lý sự kiện chuyển trang
        hlReg.setOnAction(e -> showRegister());
        hlForgot.setOnAction(e -> showForgotPassword());

        form.getChildren().addAll(lblTitle,
                createInputGroup("Tên đăng nhập hoặc CCCD:", txtLoginInfo),
                createInputGroup("Mật khẩu:", txtPass),
                btnLogin, hlForgot, hlReg);

        StackPane root = createRoot();
        root.getChildren().add(form);

        // GỌI HÀM CHUYỂN TRANG
        switchView(root);
    }

    // =====================================================================
    // 2. GIAO DIỆN ĐĂNG KÝ
    // =====================================================================
    public void showRegister() {
        VBox form = createFormLayout();

        Label lblTitle = new Label("ĐĂNG KÝ TÀI KHOẢN");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 15 0;");

        TextField txtUser = new TextField(); txtUser.setPromptText("Viết liền không dấu");
        TextField txtName = new TextField();
        TextField txtDob = new TextField();
        TextField txtCccd = new TextField();
        TextField txtSdt = new TextField();
        TextField txtMail = new TextField();
        PasswordField txtPass = new PasswordField();
        PasswordField txtConfirm = new PasswordField();

        Button btnReg = new Button("Hoàn tất Đăng ký");
        btnReg.setMaxWidth(Double.MAX_VALUE);
        btnReg.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Button btnBack = new Button("Quay lại Đăng nhập");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;");

        // Nút quay lại
        btnBack.setOnAction(e -> showLogin());

        // Nút đăng ký
        btnReg.setOnAction(e -> {
            User newUser = new User(txtUser.getText(), txtName.getText(), txtDob.getText(), txtCccd.getText(), txtSdt.getText(), txtMail.getText(), txtPass.getText());
            String result = userController.register(newUser, txtConfirm.getText());
            if (result.equals("SUCCESS")) {
                showAlert("Thành công", "Đăng ký thành công!");
                showLogin();
            } else {
                showAlert("Lỗi", result);
            }
        });

        form.getChildren().addAll(lblTitle,
                createInputGroup("Tên đăng nhập:", txtUser),
                createInputGroup("Họ và tên:", txtName),
                createInputGroup("Ngày tháng năm sinh:", txtDob),
                createInputGroup("Số CCCD:", txtCccd),
                createInputGroup("Số điện thoại:", txtSdt),
                createInputGroup("Email:", txtMail),
                createInputGroup("Mật khẩu:", txtPass),
                createInputGroup("Xác nhận mật khẩu:", txtConfirm),
                btnReg, btnBack);

        StackPane centerWrapper = new StackPane(form);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.setPadding(new Insets(30, 0, 30, 0));

        ScrollPane scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

// THAY BẰNG DÒNG NÀY: Ép JavaFX làm trong suốt toàn bộ lõi (viewport) của thanh cuộn
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane root = createRoot();
        root.getChildren().add(scrollPane);

        // GỌI HÀM CHUYỂN TRANG
        switchView(root);
    }

    // =====================================================================
    // 3. GIAO DIỆN QUÊN MẬT KHẨU
    // =====================================================================
    public void showForgotPassword() {
        VBox form = createFormLayout();

        Label lblTitle = new Label("QUÊN MẬT KHẨU");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 15 0;");

        TextField txtCccd = new TextField();
        TextField txtVerify = new TextField();

        Button btnCheck = new Button("Xác thực thông tin");
        btnCheck.setMaxWidth(Double.MAX_VALUE);
        btnCheck.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        VBox vbNewPass = new VBox(10);
        PasswordField newPass = new PasswordField();
        Button btnSave = new Button("Lưu mật khẩu mới");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        vbNewPass.getChildren().addAll(createInputGroup("Nhập mật khẩu mới:", newPass), btnSave);
        vbNewPass.setVisible(false);

        Button btnBack = new Button("Quay lại Đăng nhập");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;");
        btnBack.setOnAction(e -> showLogin());

        // Kiểm tra logic xác thực
        btnCheck.setOnAction(e -> {
            vbNewPass.setVisible(true);
            btnCheck.setDisable(true);
        });

        // Xử lý đổi mật khẩu
        btnSave.setOnAction(e -> {
            if (newPass.getText().isEmpty()) return;
            boolean success = userController.resetPassword(txtCccd.getText(), txtVerify.getText(), newPass.getText());
            if (success) {
                showAlert("Thành công", "Mật khẩu đã được cập nhật!");
                showLogin();
            } else {
                showAlert("Lỗi", "Thông tin CCCD hoặc SĐT/Email không chính xác!");
                vbNewPass.setVisible(false);
                btnCheck.setDisable(false);
            }
        });

        form.getChildren().addAll(lblTitle,
                createInputGroup("Nhập số CCCD:", txtCccd),
                createInputGroup("Nhập Email/SĐT để xác thực:", txtVerify),
                btnCheck, vbNewPass, btnBack);

        StackPane root = createRoot();
        root.getChildren().add(form);

        // GỌI HÀM CHUYỂN TRANG
        switchView(root);
    }

    // =====================================================================
    // CÁC HÀM HỖ TRỢ GIAO DIỆN
    // =====================================================================
    private VBox createFormLayout() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(40));
        form.setMaxWidth(400);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        return form;
    }

    private VBox createInputGroup(String labelText, Control inputControl) {
        VBox group = new VBox(5);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");
        inputControl.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");
        group.getChildren().addAll(label, inputControl);
        return group;
    }

    private StackPane createRoot() {
        StackPane root = new StackPane();
        try {
            // Đường dẫn ảnh
            Image img = new Image(getClass().getResourceAsStream("/dau-gia.jpg"));
            root.setBackground(new Background(new BackgroundImage(img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, false, true))));
        } catch (Exception e) {
            root.setStyle("-fx-background-color: #34495e;");
        }
        return root;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    public void showMainDashboard() {
        // Gọi giao diện từ file MainDashboardView (file mới bạn sẽ tạo)
        MainDashboardView dashboardView = new MainDashboardView();

        // Tạo Scene mới
        Scene dashboardScene = new Scene(dashboardView.getRoot(), 1000, 700);

        // Chuyển màn hình
        this.stage.setTitle("Trang Chủ - Hệ Thống Đấu Giá");
        this.stage.setScene(dashboardScene);
        this.stage.centerOnScreen();
    }
    public static void main(String[] args) {
        launch(args);
    }
}