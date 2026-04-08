import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Auction extends Application {

    private static final String DATA_FILE = "users.txt"; // Tên file lưu trữ dữ liệu
    private static List<User> userList = new ArrayList<>();
    private StackPane root = new StackPane();
    private VBox formContainer = new VBox();

    @Override
    public void start(Stage primaryStage) {
        // --- BƯỚC 1: ĐỌC DỮ LIỆU TỪ FILE KHI MỞ APP ---
        loadDataFromFile();

        // --- BACKGROUND ---
        try {
            Image bgImg = new Image(getClass().getResourceAsStream("/resources/dau-gia.jpg"));
            BackgroundImage bImg = new BackgroundImage(bgImg,
                    BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, false, true));
            root.setBackground(new Background(bImg));
        } catch (Exception e) {
            root.setStyle("-fx-background-color: #2c3e50;");
        }

        formContainer.setAlignment(Pos.CENTER);
        formContainer.setPadding(new Insets(30));
        formContainer.setSpacing(10);
        formContainer.setMaxSize(450, 680);
        formContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.96);" +
                "-fx-background-radius: 20;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 15, 0, 0, 0);");

        showLoginBranch();

        root.getChildren().add(formContainer);
        Scene scene = new Scene(root, 1000, 800);
        primaryStage.setTitle("Online Auction System - Persistence Version");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // // --- LOGIC LƯU FILE ---
    private void saveDataToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (User u : userList) {
                // Lưu theo định dạng: HọTên|TênĐN|CCCD|Pass|SĐT|Email
                writer.println(u.fullName + "|" + u.loginName + "|" + u.cccd + "|" +
                        u.password + "|" + u.phone + "|" + u.email);
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi lưu dữ liệu: " + e.getMessage());
        }
    }

    // // --- LOGIC ĐỌC FILE ---
    private void loadDataFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    userList.add(new User(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]));
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc dữ liệu: " + e.getMessage());
        }
    }

    // // --- NHÁNH 1: ĐĂNG NHẬP ---
    private void showLoginBranch() {
        formContainer.getChildren().clear();
        Label lblTitle = new Label("ĐĂNG NHẬP");
        lblTitle.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Tên đăng nhập hoặc số CCCD");
        txtUsername.setPrefHeight(40);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Mật khẩu");
        txtPassword.setPrefHeight(40);

        Button btnLogin = new Button("ĐĂNG NHẬP");
        btnLogin.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setPrefHeight(45);

        Hyperlink lnkRegister = new Hyperlink("Chưa có tài khoản? Đăng ký ngay");
        Hyperlink lnkForgot = new Hyperlink("Quên mật khẩu?");

        btnLogin.setOnAction(e -> {
            String input = txtUsername.getText().trim();
            String pass = txtPassword.getText().trim();

            boolean success = userList.stream().anyMatch(u ->
                    (u.loginName.equalsIgnoreCase(input) || u.cccd.equals(input)) && u.password.equals(pass)
            );

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đăng nhập thành công!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Thất bại", "Sai tài khoản hoặc mật khẩu!");
            }
        });

        lnkRegister.setOnAction(e -> showRegisterBranch());
        lnkForgot.setOnAction(e -> showForgotBranch());

        formContainer.getChildren().addAll(lblTitle, new Label("Tài khoản:"), txtUsername,
                new Label("Mật khẩu:"), txtPassword, btnLogin, lnkRegister, lnkForgot);
    }

    // // --- NHÁNH 2: ĐĂNG KÝ ---
    private void showRegisterBranch() {
        formContainer.getChildren().clear();
        Label lblTitle = new Label("TẠO TÀI KHOẢN MỚI");
        lblTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");

        TextField txtFullName = new TextField(); txtFullName.setPromptText("Họ và tên");
        TextField txtLoginName = new TextField(); txtLoginName.setPromptText("Tên đăng nhập");
        TextField txtCCCD = new TextField(); txtCCCD.setPromptText("Số CCCD");
        PasswordField txtPass = new PasswordField(); txtPass.setPromptText("Mật khẩu");
        TextField txtPhone = new TextField(); txtPhone.setPromptText("Số điện thoại");
        TextField txtEmail = new TextField(); txtEmail.setPromptText("Địa chỉ Email");

        Button btnSubmit = new Button("ĐĂNG KÝ & LƯU HỆ THỐNG");
        btnSubmit.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        btnSubmit.setPrefHeight(40);

        btnSubmit.setOnAction(e -> {
            if (txtFullName.getText().isEmpty() || txtLoginName.getText().isEmpty() || txtCCCD.getText().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng nhập đầy đủ thông tin bắt buộc!");
                return;
            }
            // Thêm vào List
            userList.add(new User(txtFullName.getText(), txtLoginName.getText(),
                    txtCCCD.getText(), txtPass.getText(),
                    txtPhone.getText(), txtEmail.getText()));
            
            // LƯU VÀO FILE NGAY LẬP TỨC
            saveDataToFile();
            
            showAlert(Alert.AlertType.INFORMATION, "Chúc mừng", "Tài khoản đã được tạo thành công!");
            showLoginBranch();
        });

        Button btnBack = new Button("Quay lại");
        btnBack.setOnAction(e -> showLoginBranch());

        formContainer.getChildren().addAll(lblTitle,
                new Label("Họ và tên:"), txtFullName,
                new Label("Tên đăng nhập:"), txtLoginName,
                new Label("Số CCCD:"), txtCCCD,
                new Label("Mật khẩu:"), txtPass,
                new Label("Số điện thoại:"), txtPhone,
                new Label("Email:"), txtEmail,
                btnSubmit, btnBack);
    }

    // // --- NHÁNH 3: QUÊN MẬT KHẨU ---
    private void showForgotBranch() {
        formContainer.getChildren().clear();
        Label lblTitle = new Label("KHÔI PHỤC MẬT KHẨU");
        lblTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");

        TextField txtCCCDCheck = new TextField(); txtCCCDCheck.setPromptText("Số CCCD");
        TextField txtPhoneCheck = new TextField(); txtPhoneCheck.setPromptText("Số điện thoại");
        TextField txtEmailCheck = new TextField(); txtEmailCheck.setPromptText("Email");

        PasswordField txtNewPass = new PasswordField();
        txtNewPass.setPromptText("Mật khẩu mới");
        txtNewPass.setVisible(false);
        txtNewPass.setManaged(false);

        Button btnAction = new Button("XÁC MINH");
        btnAction.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        btnAction.setMaxWidth(Double.MAX_VALUE);

        final User[] targetUser = {null};

        btnAction.setOnAction(e -> {
            if (targetUser[0] == null) {
                // Bước Xác Minh
                User found = userList.stream().filter(u ->
                        u.cccd.equals(txtCCCDCheck.getText().trim()) &&
                        u.phone.equals(txtPhoneCheck.getText().trim()) &&
                        u.email.equals(txtEmailCheck.getText().trim())
                ).findFirst().orElse(null);

                if (found != null) {
                    targetUser[0] = found;
                    txtCCCDCheck.setDisable(true);
                    txtPhoneCheck.setDisable(true);
                    txtEmailCheck.setDisable(true);

                    txtNewPass.setVisible(true);
                    txtNewPass.setManaged(true);

                    btnAction.setText("CẬP NHẬT & LƯU FILE");
                    btnAction.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Thông tin xác minh không chính xác!");
                }
            } else {
                // Bước Đổi Mật Khẩu & Lưu File
                targetUser[0].password = txtNewPass.getText(); // Gắn mật khẩu mới vào object trong RAM
                saveDataToFile(); // Ghi toàn bộ dữ liệu từ RAM xuống đè lên file
                
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Mật khẩu đã được đổi thành công!");
                showLoginBranch();
            }
        });

        Button btnBack = new Button("Hủy");
        btnBack.setOnAction(e -> showLoginBranch());

        formContainer.getChildren().addAll(lblTitle,
                new Label("CCCD:"), txtCCCDCheck,
                new Label("SĐT:"), txtPhoneCheck,
                new Label("Email:"), txtEmailCheck,
                txtNewPass, btnAction, btnBack);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    static class User {
        String fullName, loginName, cccd, password, phone, email;

        User(String fn, String ln, String c, String p, String ph, String e) {
            this.fullName = fn;
            this.loginName = ln;
            this.cccd = c;
            this.password = p;
            this.phone = ph;
            this.email = e;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}