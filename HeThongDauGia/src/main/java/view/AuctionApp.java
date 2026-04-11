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

public class AuctionApp extends Application {
    // Khai báo Controller để xử lý logic
    private UserController userController = new UserController();
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        showLogin();
    }

    // ================= 1. GIAO DIỆN ĐĂNG NHẬP =================
    public void showLogin() {
        VBox form = createFormLayout();
        Label lbTitle = new Label("ĐĂNG NHẬP");
        lbTitle.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 10 0;");

        TextField txtLoginInfo = new TextField();
        PasswordField txtPass = new PasswordField();
        Button btnLogin = new Button("Đăng nhập");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");

        Hyperlink hlForgot = new Hyperlink("Quên mật khẩu?");
        Hyperlink hlReg = new Hyperlink("Chưa có tài khoản? Đăng ký ngay");

        btnLogin.setOnAction(e -> {
            // Đẩy dữ liệu sang Controller xử lý
            boolean success = userController.login(txtLoginInfo.getText().trim(), txtPass.getText());
            if (success) {
                showAlert("Thông báo", "Đăng nhập thành công vào hệ thống đấu giá!");
            } else {
                showAlert("Lỗi", "Sai tên đăng nhập/CCCD hoặc mật khẩu!");
            }
        });

        hlReg.setOnAction(e -> showRegister());
        hlForgot.setOnAction(e -> showForgotPassword());

        form.getChildren().addAll(lbTitle, createInputGroup("Tên đăng nhập hoặc CCCD:", txtLoginInfo), createInputGroup("Mật khẩu:", txtPass), btnLogin, hlForgot, hlReg);

        StackPane root = createRoot();
        root.getChildren().add(form);
        stage.setScene(new Scene(root, 900, 700));
        stage.setTitle("Ứng dụng Đấu Giá");
        stage.show();
    }

    // ================= 2. GIAO DIỆN ĐĂNG KÝ =================
    public void showRegister() {
        VBox form = createFormLayout();
        Label title = new Label("ĐĂNG KÝ TÀI KHOẢN");
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 10 0;");

        TextField user = new TextField(); user.setPromptText("Viết liền không dấu");
        TextField name = new TextField();
        TextField dob = new TextField();
        TextField cccd = new TextField();
        TextField sdt = new TextField();
        TextField mail = new TextField();
        PasswordField pass = new PasswordField();
        PasswordField confirm = new PasswordField();

        Button btnReg = new Button("Hoàn tất Đăng ký");
        btnReg.setMaxWidth(Double.MAX_VALUE);
        btnReg.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");
        Button btnBack = new Button("Quay lại Đăng nhập");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;");

        btnReg.setOnAction(e -> {
            // Đóng gói dữ liệu thành Object User
            User newUser = new User(user.getText(), name.getText(), dob.getText(), cccd.getText(), sdt.getText(), mail.getText(), pass.getText());

            // Nhờ Controller xử lý logic đăng ký
            String result = userController.register(newUser, confirm.getText());
            if (result.equals("SUCCESS")) {
                showAlert("Thành công", "Đăng ký thành công!");
                showLogin();
            } else {
                showAlert("Lỗi", result);
            }
        });

        btnBack.setOnAction(e -> showLogin());

        form.getChildren().addAll(title, createInputGroup("Tên đăng nhập:", user), createInputGroup("Họ và tên:", name), createInputGroup("Ngày tháng năm sinh:", dob), createInputGroup("Số CCCD:", cccd), createInputGroup("Số điện thoại:", sdt), createInputGroup("Gmail:", mail), createInputGroup("Mật khẩu:", pass), createInputGroup("Xác thực mật khẩu:", confirm), btnReg, btnBack);

        StackPane centerWrapper = new StackPane(form);
        centerWrapper.setAlignment(Pos.CENTER);
        centerWrapper.setPadding(new Insets(30, 0, 30, 0));
        ScrollPane scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true); scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane root = createRoot();
        root.getChildren().add(scrollPane);
        stage.setScene(new Scene(root, 900, 700));
    }

    // ================= 3. GIAO DIỆN QUÊN MẬT KHẨU =================
    public void showForgotPassword() {
        VBox form = createFormLayout();
        Label title = new Label("QUÊN MẬT KHẨU");
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 10 0;");

        TextField txtCCCD = new TextField();
        TextField txtVerify = new TextField();
        Button btnCheck = new Button("Xác thực thông tin");
        btnCheck.setMaxWidth(Double.MAX_VALUE);
        btnCheck.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");

        VBox vbNewPass = new VBox(10);
        PasswordField newPass = new PasswordField();
        Button btnSave = new Button("Lưu mật khẩu mới");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");
        vbNewPass.getChildren().addAll(createInputGroup("Nhập mật khẩu mới:", newPass), btnSave);
        vbNewPass.setVisible(false);

        btnCheck.setOnAction(e -> {
            // View tự động mở khóa form nều thông tin trông hợp lệ (Logic check chi tiết ở Controller)
            vbNewPass.setVisible(true);
            btnCheck.setDisable(true);
        });

        btnSave.setOnAction(e -> {
            if(newPass.getText().isEmpty()) return;
            // Gọi Controller đổi mật khẩu
            boolean success = userController.resetPassword(txtCCCD.getText(), txtVerify.getText(), newPass.getText());
            if (success) {
                showAlert("Thành công", "Mật khẩu đã được cập nhật!");
                showLogin();
            } else {
                showAlert("Lỗi", "Thông tin CCCD hoặc SĐT/Gmail không chính xác!");
                vbNewPass.setVisible(false);
                btnCheck.setDisable(false);
            }
        });

        Button btnBack = new Button("Quay lại Đăng nhập");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;");
        btnBack.setOnAction(e -> showLogin());

        form.getChildren().addAll(title, createInputGroup("Nhập số CCCD:", txtCCCD), createInputGroup("SĐT hoặc Gmail:", txtVerify), btnCheck, vbNewPass, btnBack);
        StackPane root = createRoot(); root.getChildren().add(form);
        stage.setScene(new Scene(root, 900, 700));
    }

    // ================= CÁC HÀM HỖ TRỢ GIAO DIỆN (Giữ nguyên) =================
    private VBox createInputGroup(String labelText, Control inputControl) {
        VBox group = new VBox(5);
        Label label = new Label(labelText); label.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        inputControl.setMaxWidth(Double.MAX_VALUE); inputControl.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7;");
        group.getChildren().addAll(label, inputControl);
        return group;
    }

    private VBox createFormLayout() {
        VBox form = new VBox(15); form.setAlignment(Pos.CENTER); form.setPadding(new Insets(30)); form.setMaxWidth(400);
        form.setStyle("-fx-background-color: rgba(255,255,255,0.95); -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        return form;
    }

    private StackPane createRoot() {
        StackPane root = new StackPane();
        try {
            Image img = new Image(getClass().getResourceAsStream("/dau-gia.jpg"));
            root.setBackground(new Background(new BackgroundImage(img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, true, true))));
        } catch (Exception e) { root.setStyle("-fx-background-color: #34495e;"); }
        return root;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content); alert.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}