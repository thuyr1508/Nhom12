package auction.view;

import auction.controller.UserController;
import auction.model.User;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Parent;

import auction.repository.*;
import auction.service.*;
import auction.event.*;
import auction.controller.AuctionController;
import auction.model.Product;
import auction.mode.ProductStatus;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class AuctionApp extends Application {

    // =====================================================================
    // GLOBAL STATE - QUẢN LÝ TRẠNG THÁI TẬP TRUNG
    // =====================================================================

    public static final String SERVER_IP = "192.168.56.1"; //nếu là máy chủ để localhost
    public static final auction.network.NetworkClient networkClient = new auction.network.NetworkClient();

    public static User currentUser;

    public static final UserRepository userRepo = new UserRepository();
    public static final ProductRepository productRepo = new ProductRepository();
    public static final BidRepository bidRepo = new FileBidRepository();
    public static final NotificationRepository notificationRepo = new FileNotificationRepository();
    public static final NotificationService notificationService = new NotificationService(notificationRepo);

    public static final RealtimeService realtimeService = new RealtimeService();
    public static final AuctionEventPublisher eventPublisher = new AuctionEventPublisher();
    public static final ProductService productService = new ProductService();
    public static final BidService bidService = new BidService(bidRepo, realtimeService, eventPublisher,userRepo, notificationService);

    public static final WalletService walletService = new WalletService(userRepo);

    private UserController userController = new UserController();
    public static final AuctionController auctionController = new AuctionController(bidService, productRepo);

    // Chuông thông báo
    private static final java.util.List<String> globalNotifications = new java.util.ArrayList<>();
    private static MenuButton btnNotificationBell;

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // =====================================================================
        // TÍNH NĂNG MỚI 4: ĐỒNG BỘ TOÀN DIỆN (Quản lý User, Sản phẩm, Thanh toán)
        // =====================================================================
        networkClient.connect(SERVER_IP, 8888, message -> {
            Platform.runLater(() -> {
                try {
                    if (message.startsWith("BID|")) {
                        String[] parts = message.split("\\|");
                        String pId = parts[1];
                        double newPrice = Double.parseDouble(parts[2]);
                        String bidderId = parts[3];

                        java.util.List<Product> list = auction.repository.ProductRepository.readAllProducts();
                        for (Product p : list) {
                            if (p.getProId().equals(pId)) { p.setCurrentPrice(newPrice); break; }
                        }
                        auction.repository.ProductRepository.writeAllProducts(list);

                        Product updatedProduct = auction.repository.ProductRepository.findById(pId);
                        if (updatedProduct != null) {
                            eventPublisher.publishBidEvent(new auction.event.BidEvent(updatedProduct, bidderId, newPrice));
                        }

                        if (stage.getTitle() != null && stage.getTitle().contains("Sàn Giao Dịch")) {
                            showMainDashboard();
                        }
                    }
                    // Đồng bộ làm mới toàn hệ thống
                    else if (message.equals("SYSTEM_RELOAD")) {
                        userRepo.loadUsers();

                        // Kiểm tra xem User hiện tại có vừa bị Admin khóa không
                        if (currentUser != null) {
                            User checkUser = userRepo.findById(currentUser.getUserId());
                            if (checkUser == null || !checkUser.isActive()) {
                                currentUser = null;
                                showAlert("Hệ thống", "Tài khoản của bạn đã bị Quản trị viên thay đổi trạng thái hoặc khóa!");
                                showLogin();
                                return;
                            } else {
                                // Cập nhật số dư mới nhất nếu có ai đó chuyển tiền cho mình
                                currentUser.setBalance(checkUser.getBalance());
                            }
                        }

                        if (stage.getTitle() != null && stage.getTitle().contains("Sàn Giao Dịch")) {
                            showMainDashboard();
                        }
                    }
                    // TÍNH NĂNG MỚI 3: Chuông thông báo toàn mạng về người chiến thắng
                    else if (message.startsWith("NOTIF_WINNER|")) {
                        String[] parts = message.split("\\|");
                        if (parts.length > 1) {
                            globalNotifications.add(0, "📢 TỔNG ĐÀI: " + parts[1]);
                            updateNotificationBellItems();
                        }
                    }
                    // TÍNH NĂNG MỚI 3: Thông báo MẬT gửi riêng cho từng cá nhân (ID)
                    else if (message.startsWith("NOTIF_PRIV_")) {
                        if (currentUser != null && message.startsWith("NOTIF_PRIV_" + currentUser.getUserId() + "|")) {
                            String text = message.substring(message.indexOf("|") + 1);
                            globalNotifications.add(0, "🔒 CÁ NHÂN: " + text);
                            updateNotificationBellItems();
                            // Popup thông báo ngay lập tức nếu đang online
                            showAlert("Thông báo mới", text);
                        }
                    }
                } catch (Exception ex) {
                    System.out.println("Lỗi đồng bộ: " + ex.getMessage());
                }
            });
        });

        showLogin();
    }

    private void switchView(Parent newRoot) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(newRoot, 1150, 750);
            stage.setScene(scene);
            stage.setTitle("Ứng dụng Đấu Giá");
            stage.show();
        } else {
            stage.getScene().setRoot(newRoot);
        }
    }

    private static void updateNotificationBellItems() {
        if (btnNotificationBell == null) return;
        btnNotificationBell.getItems().clear();
        if (globalNotifications.isEmpty()) {
            MenuItem emptyItem = new MenuItem("Chưa có thông báo mới");
            emptyItem.setDisable(true);
            btnNotificationBell.getItems().add(emptyItem);
        } else {
            for (String notif : globalNotifications) {
                MenuItem item = new MenuItem(notif);
                btnNotificationBell.getItems().add(item);
            }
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

        btnLogin.setOnAction(e -> {
            String username = txtLoginInfo.getText().trim();
            String password = txtPass.getText();

            if ("admin".equals(username) && "123456".equals(password)) {
                currentUser = new auction.model.Admin("ADMIN-VIP", "admin", "Nguyễn Trọng Huy", "01/01/2007", "034207013525", "0915154306", "admin@vnu.edu.vn", "123456");
                showAlert("Thông báo", "Chào mừng Sếp (Admin) quay trở lại!");
                showMainDashboard();
                return;
            }

            boolean success = userController.login(username, password);
            if (success) {
                userRepo.loadUsers();
                currentUser = userRepo.findByUsername(username);

                if (currentUser != null && !currentUser.isActive()) {
                    showAlert("Tài khoản bị khóa", "Tài khoản của bạn đã bị Admin khóa do vi phạm chính sách!");
                    currentUser = null;
                    return;
                }
                showAlert("Thông báo", "Đăng nhập thành công!");
                showMainDashboard();
            } else {
                showAlert("Lỗi", "Sai tên đăng nhập/CCCD hoặc mật khẩu!");
            }
        });

        hlReg.setOnAction(e -> showRegister());
        hlForgot.setOnAction(e -> showForgotPassword());

        form.getChildren().addAll(lblTitle,
                createInputGroup("Tên đăng nhập hoặc CCCD:", txtLoginInfo),
                createInputGroup("Mật khẩu:", txtPass),
                btnLogin, hlForgot, hlReg);

        StackPane root = createRoot();
        root.getChildren().add(form);
        switchView(root);
    }

    // =====================================================================
    // GIAO DIỆN CHÍNH (DASHBOARD)
    // =====================================================================
    public void showMainDashboard() {
        BorderPane dashboardLayout = new BorderPane();
        dashboardLayout.setStyle("-fx-background-color: #f4f6f7;");

        VBox topContainer = new VBox(15);
        topContainer.setPadding(new Insets(15, 30, 20, 30));
        topContainer.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        topContainer.setAlignment(Pos.CENTER);

        HBox headerTop = new HBox(15);
        headerTop.setAlignment(Pos.CENTER);

        btnNotificationBell = new MenuButton("🔔 Cập nhật");
        btnNotificationBell.setStyle("-fx-background-color: #f1f2f6; -fx-border-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;");
        updateNotificationBellItems();

        Region spacerLeft = new Region(); HBox.setHgrow(spacerLeft, Priority.ALWAYS);

        Label lblWelcome = new Label("SÀN ĐẤU GIÁ TRỰC TUYẾN");
        lblWelcome.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        Region spacerRight = new Region(); HBox.setHgrow(spacerRight, Priority.ALWAYS);

        VBox clockBox = new VBox(2);
        clockBox.setAlignment(Pos.CENTER_RIGHT);
        Label lblTime = new Label();
        lblTime.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label lblDate = new Label();
        lblDate.setStyle("-fx-font-size: 11; -fx-text-fill: #7f8c8d;");
        clockBox.getChildren().addAll(lblTime, lblDate);

        javafx.animation.Timeline clock = new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.ZERO, e -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            lblTime.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
            lblDate.setText(now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new java.util.Locale("vi", "VN"))));
        }), new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1)));
        clock.setCycleCount(javafx.animation.Animation.INDEFINITE);
        clock.play();

        headerTop.getChildren().addAll(btnNotificationBell, spacerLeft, lblWelcome, spacerRight, clockBox);

        TextField txtSearch = new TextField();
        txtSearch.setPromptText("🔍 Nhập tên sản phẩm để tìm kiếm trực tuyến...");
        txtSearch.setStyle("-fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 10 20; -fx-font-size: 14; -fx-border-color: #bdc3c7;");
        txtSearch.setMaxWidth(600);

        topContainer.getChildren().addAll(headerTop, txtSearch);
        dashboardLayout.setTop(topContainer);

        // SIDEBAR BÊN TRÁI
        VBox leftSidebar = new VBox(15);
        leftSidebar.setPadding(new Insets(20));
        leftSidebar.setPrefWidth(220);
        leftSidebar.setStyle("-fx-background-color: white; -fx-border-color: #ecf0f1; -fx-border-width: 0 1 0 0;");

        Label lblFilterTitle = new Label("Trạng thái tài sản");
        lblFilterTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ToggleGroup filterGroup = new ToggleGroup();
        RadioButton rbAll = new RadioButton("Tất cả"); rbAll.setToggleGroup(filterGroup); rbAll.setSelected(true);
        RadioButton rbUpcoming = new RadioButton("Sắp/Đang chờ duyệt"); rbUpcoming.setToggleGroup(filterGroup);
        RadioButton rbOngoing = new RadioButton("Đang diễn ra"); rbOngoing.setToggleGroup(filterGroup);
        RadioButton rbClosed = new RadioButton("Đã kết thúc"); rbClosed.setToggleGroup(filterGroup);

        leftSidebar.getChildren().addAll(lblFilterTitle, new Separator(), rbAll, rbUpcoming, rbOngoing, rbClosed);
        dashboardLayout.setLeft(leftSidebar);

        // SIDEBAR BÊN PHẢI
        VBox rightSidebar = new VBox(12);
        rightSidebar.setPadding(new Insets(20, 15, 20, 15));
        rightSidebar.setPrefWidth(240);
        rightSidebar.setStyle("-fx-background-color: white; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 0 1;");

        VBox profileBox = new VBox(8);
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(0, 0, 15, 0));

        javafx.scene.shape.Circle avatarCircle = new javafx.scene.shape.Circle(40);
        avatarCircle.setStroke(javafx.scene.paint.Color.LIGHTGRAY);
        avatarCircle.setStrokeWidth(2);

        String avatarLocalPath = "database/avatars/" + (currentUser != null ? currentUser.getUsername() : "guest") + ".png";
        File fAvatar = new File(avatarLocalPath);
        if (fAvatar.exists()) {
            avatarCircle.setFill(new javafx.scene.paint.ImagePattern(new Image(fAvatar.toURI().toString())));
        } else {
            avatarCircle.setFill(new javafx.scene.paint.ImagePattern(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm())));
        }

        // TÍNH NĂNG MỚI 1: Menu xử lý Hồ Sơ & Avatar
        avatarCircle.setCursor(javafx.scene.Cursor.HAND);
        avatarCircle.setOnMouseClicked(e -> showProfileDialog(avatarLocalPath));

        Label lblUserFullName = new Label(currentUser != null ? currentUser.getFullName() : "Khách");
        lblUserFullName.setStyle("-fx-font-weight: bold; -fx-font-size: 15; -fx-text-fill: #2c3e50;");
        Label lblUserRole = new Label(currentUser instanceof auction.model.Admin ? "💎 Quản Trị Viên" : "👤 Thành Viên");
        lblUserRole.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
        Label lblAvatarHint = new Label("(Click vào ảnh để xem hồ sơ)");
        lblAvatarHint.setStyle("-fx-font-size: 10; -fx-text-fill: #bdc3c7; -fx-font-style: italic;");

        profileBox.getChildren().addAll(avatarCircle, lblUserFullName, lblUserRole, lblAvatarHint);

        Button btnNavMarket = new Button("🏛 Chợ Đấu Giá");
        btnNavMarket.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c3e50; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand; -fx-font-weight: bold;");

        Button btnNavPostProduct = new Button("➕ Đăng Sản Phẩm");
        btnNavPostProduct.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c3e50; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand;");
        btnNavPostProduct.setOnAction(e -> showAddProductDialog(null));

        Button btnNavHistory = new Button("📋 Lịch sử đã đăng");
        btnNavHistory.setStyle("-fx-background-color: transparent; -fx-text-fill: #2c3e50; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand;");

        Button btnNavWallet = new Button("💳 Ví Điện Tử");
        btnNavWallet.setStyle("-fx-background-color: transparent; -fx-text-fill: #27ae60; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand; -fx-font-weight: bold;");
        btnNavWallet.setOnAction(e -> showWallet());

        if (currentUser instanceof auction.model.Admin) {
            btnNavPostProduct.setVisible(false); btnNavPostProduct.setManaged(false);
            btnNavHistory.setVisible(false); btnNavHistory.setManaged(false);
            btnNavWallet.setVisible(false); btnNavWallet.setManaged(false);

            Button btnManageUsers = new Button("👥 Quản Lý Người Dùng");
            btnManageUsers.setStyle("-fx-background-color: transparent; -fx-text-fill: #8e44ad; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand; -fx-font-weight: bold;");
            btnManageUsers.setOnAction(e -> showUserManagement());
            rightSidebar.getChildren().addAll(profileBox, new Separator(), btnNavMarket, btnManageUsers);
        } else {
            rightSidebar.getChildren().addAll(profileBox, new Separator(), btnNavMarket, btnNavPostProduct, btnNavHistory, btnNavWallet);
        }

        Button btnNavLogout = new Button("🚪 Đăng Xuất");
        btnNavLogout.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-alignment: center-left; -fx-pref-width: 220; -fx-cursor: hand;");
        btnNavLogout.setOnAction(e -> { clock.stop(); currentUser = null; showLogin(); });
        rightSidebar.getChildren().addAll(new Separator(), btnNavLogout);

        dashboardLayout.setRight(rightSidebar);

        // KHU VỰC TRUNG TÂM
        VBox centerContentWrapper = new VBox(15);
        centerContentWrapper.setPadding(new Insets(15));

        Label lblCenterTitle = new Label("Danh sách sản phẩm");
        lblCenterTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #34495e;");

        FlowPane cardsLayout = new FlowPane();
        cardsLayout.setHgap(18); cardsLayout.setVgap(18);
        cardsLayout.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(cardsLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f4f6f7;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        centerContentWrapper.getChildren().addAll(lblCenterTitle, scrollPane);
        dashboardLayout.setCenter(centerContentWrapper);

        java.util.function.Consumer<String> loadCards = (mode) -> {
            cardsLayout.getChildren().clear();
            String keyword = txtSearch.getText().trim().toLowerCase();
            java.util.List<auction.model.Product> products = productService.searchProducts(keyword);

            for (auction.model.Product p : products) {
                p.updateStatus();
                String status = p.getStatus().name();
                boolean matchStatus = false;

                if (mode.equals("ALL")) matchStatus = true;
                else if (mode.equals("UPCOMING") && (status.equals("PENDING") || status.equals("APPROVED"))) matchStatus = true;
                else if (mode.equals("ONGOING") && status.equals("OPEN")) matchStatus = true;
                else if (mode.equals("CLOSED") && (status.equals("CLOSED") || status.equals("REJECTED"))) matchStatus = true;

                if (mode.equals("MY_HISTORY")) {
                    matchStatus = (p.getSellerId() != null && p.getSellerId().equals(currentUser.getUserId()));
                }

                if (matchStatus) cardsLayout.getChildren().add(createProductCard(p));
            }
        };

        filterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if(newVal != null) {
                RadioButton selected = (RadioButton) newVal;
                lblCenterTitle.setText("Danh sách sản phẩm - " + selected.getText());
                if (selected == rbAll) loadCards.accept("ALL");
                else if (selected == rbUpcoming) loadCards.accept("UPCOMING");
                else if (selected == rbOngoing) loadCards.accept("ONGOING");
                else if (selected == rbClosed) loadCards.accept("CLOSED");
            }
        });

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            if(!lblCenterTitle.getText().contains("Lịch sử")) {
                RadioButton selected = (RadioButton) filterGroup.getSelectedToggle();
                if (selected == rbAll) loadCards.accept("ALL");
                else if (selected == rbUpcoming) loadCards.accept("UPCOMING");
                else if (selected == rbOngoing) loadCards.accept("ONGOING");
                else if (selected == rbClosed) loadCards.accept("CLOSED");
            } else {
                loadCards.accept("MY_HISTORY");
            }
        });

        btnNavMarket.setOnAction(e -> {
            rbAll.setSelected(true);
            lblCenterTitle.setText("Danh sách sản phẩm - Tất cả");
            loadCards.accept("ALL");
        });

        btnNavHistory.setOnAction(e -> {
            filterGroup.selectToggle(null);
            lblCenterTitle.setText("Sản phẩm đã đăng của tôi");
            loadCards.accept("MY_HISTORY");
        });

        loadCards.accept("ALL");

        StackPane root = new StackPane(dashboardLayout);
        this.stage.setTitle("Sàn Giao Dịch - INNOVATION FIVE");
        switchView(root);
    }

    // =====================================================================
    // TÍNH NĂNG MỚI 1: DIALOG QUẢN LÝ HỒ SƠ & THAY AVATAR
    // =====================================================================
    private void showProfileDialog(String currentAvatarPath) {
        if (currentUser == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Hồ Sơ Người Dùng");
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialog.initOwner(this.stage);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: white;");

        // 1. Ảnh đại diện to
        javafx.scene.image.ImageView imgAvatar = new javafx.scene.image.ImageView();
        imgAvatar.setFitWidth(150); imgAvatar.setFitHeight(150); imgAvatar.setPreserveRatio(true);
        File f = new File(currentAvatarPath);
        if (f.exists()) imgAvatar.setImage(new Image(f.toURI().toString()));
        else imgAvatar.setImage(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));

        // Khung giữ File ảnh tạm trước khi lưu
        final File[] tempImageFile = {null};

        Button btnChangeImg = new Button("Chọn ảnh mới");
        btnChangeImg.setOnAction(e -> {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.getExtensionFilters().addAll(new javafx.stage.FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
            File sel = fc.showOpenDialog(dialog);
            if (sel != null) {
                tempImageFile[0] = sel;
                imgAvatar.setImage(new Image(sel.toURI().toString()));
            }
        });

        // 2. Thông tin người dùng
        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");
        infoBox.getChildren().addAll(
                new Label("👤 Họ tên: " + currentUser.getFullName()),
                new Label("🎂 Ngày sinh: " + currentUser.getDob()),
                new Label("📱 SĐT: " + currentUser.getPhone()),
                new Label("📧 Email: " + currentUser.getEmail()),
                new Label("🆔 CCCD: " + currentUser.getCccd())
        );

        // 3. Nút Lưu thay đổi
        Button btnSave = new Button("Lưu Thay Đổi");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            if (tempImageFile[0] != null) {
                try {
                    File dir = new File("database/avatars");
                    if (!dir.exists()) dir.mkdirs();
                    File dest = new File("database/avatars/" + currentUser.getUsername() + ".png");
                    Files.copy(tempImageFile[0].toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM"); // Ép tải lại UI cho Avatar ăn ngay
                } catch (Exception ex) { showAlert("Lỗi", "Không lưu được ảnh!"); }
            }
            dialog.close();
            showMainDashboard();
        });

        layout.getChildren().addAll(new Label("Ảnh Đại Diện"), imgAvatar, btnChangeImg, infoBox, btnSave);
        dialog.setScene(new Scene(layout, 350, 500));
        dialog.show();
    }

    // =====================================================================
    // HÀM VẼ THẺ CARD SẢN PHẨM
    // =====================================================================
    private VBox createProductCard(auction.model.Product product) {
        VBox card = new VBox(10);
        card.setPrefWidth(280);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #e0e0e0; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 0);");

        javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView();
        imageView.setFitWidth(278); imageView.setFitHeight(180);
        imageView.setPreserveRatio(false);

        try {
            String path = product.getImagePath();
            if (path != null && !path.isEmpty() && !path.equals("NONE") && new File(path).exists()) {
                imageView.setImage(new Image(new File(path).toURI().toString()));
            } else {
                imageView.setImage(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
            }
        } catch (Exception e) {}

        VBox content = new VBox(8);
        content.setPadding(new Insets(15));

        Label lblName = new Label(product.getProName());
        lblName.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-cursor: hand; -fx-underline: true;");
        lblName.setWrapText(true); lblName.setMaxHeight(45);
        lblName.setOnMouseClicked(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông tin chi tiết tài sản");
            alert.setHeaderText("Sản phẩm: " + product.getProName());
            TextArea area = new TextArea("Phân loại: " + product.getProType() + "\n\n" + product.getDescription());
            area.setWrapText(true); area.setEditable(false);
            alert.getDialogPane().setContent(area);
            alert.showAndWait();
        });

        Label lblStatus = new Label("Trạng thái: " + product.getStatus());
        if (product.getStatus() == auction.mode.ProductStatus.OPEN) lblStatus.setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
        else if (product.getStatus() == auction.mode.ProductStatus.CLOSED) lblStatus.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        else lblStatus.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Label lblTimeOpen = new Label("Thời gian mở: " + (product.getStartTime() != null ? product.getStartTime().format(formatter) : "N/A"));
        lblTimeOpen.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        Label lblTimeClose = new Label("Thời gian đóng: " + (product.getEndTime() != null ? product.getEndTime().format(formatter) : "N/A"));
        lblTimeClose.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        Label lblStartPrice = new Label("Khởi điểm: " + String.format("%,.0f VND", product.getStartPrice()));
        lblStartPrice.setStyle("-fx-font-size: 13; -fx-text-fill: #34495e;");

        Label lblCurrentPrice = new Label("Hiện tại: " + String.format("%,.0f VND", product.getCurrentPrice()));
        lblCurrentPrice.setStyle("-fx-font-size: 15; -fx-text-fill: #c0392b; -fx-font-weight: bold;");

        product.updateStatus();

        HBox actionBox = new HBox(8);
        actionBox.setAlignment(Pos.CENTER);
        VBox.setMargin(actionBox, new Insets(10, 0, 0, 0));

        Button btnDetail = new Button();
        btnDetail.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(btnDetail, Priority.ALWAYS);

        if (product.getStatus() == auction.mode.ProductStatus.PENDING) {
            btnDetail.setText("⏳ Chờ duyệt"); btnDetail.setDisable(true);
        } else if (product.getStatus() == auction.mode.ProductStatus.APPROVED) {
            btnDetail.setText("📅 Sắp diễn ra"); btnDetail.setDisable(true);
        } else if (product.getStatus() == auction.mode.ProductStatus.CLOSED || product.getStatus() == auction.mode.ProductStatus.REJECTED) {
            btnDetail.setText("Xem Chi Tiết / Đã Kết Thúc");
            btnDetail.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold;");
            btnDetail.setOnAction(e -> showAuctionRoom(product));
        } else {
            btnDetail.setText("🔥 Tham Gia Đấu Giá");
            btnDetail.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
            btnDetail.setOnAction(e -> showAuctionRoom(product));
        }
        actionBox.getChildren().add(btnDetail);

        // TÍNH NĂNG MỚI 2: Chỉ cho phép SỬA sản phẩm nếu chưa diễn ra đấu giá
        if (currentUser != null && product.getSellerId() != null && product.getSellerId().equals(currentUser.getUserId())) {
            if (product.getStatus() == ProductStatus.PENDING || product.getStatus() == ProductStatus.APPROVED) {
                Button btnEdit = new Button("✏️ Sửa");
                btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                btnEdit.setOnAction(e -> showAddProductDialog(product));
                actionBox.getChildren().add(0, btnEdit);
            }
        }

        if (currentUser instanceof auction.model.Admin) {
            auction.model.Admin admin = (auction.model.Admin) currentUser;
            actionBox.getChildren().clear();

            if (product.getStatus() == auction.mode.ProductStatus.PENDING) {
                Button btnApprove = new Button("✔ Duyệt"); btnApprove.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-cursor: hand;");
                Button btnReject = new Button("✖ Cấm"); btnReject.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                btnApprove.setOnAction(e -> { admin.approveProducts(product.getProId()); networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM"); showMainDashboard(); });
                btnReject.setOnAction(e -> { admin.rejectProduct(product.getProId()); networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM"); showMainDashboard(); });
                actionBox.getChildren().addAll(btnApprove, btnReject);
            } else {
                Button btnDelete = new Button("🗑 Xóa"); btnDelete.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-cursor: hand;");
                btnDelete.setOnAction(e -> { admin.deleteProduct(product.getProId()); networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM"); showMainDashboard(); });
                actionBox.getChildren().add(btnDelete);
            }
        }

        content.getChildren().addAll(lblName, lblStatus, lblTimeOpen, lblTimeClose, new Separator(), lblStartPrice, lblCurrentPrice, actionBox);
        card.getChildren().addAll(imageView, content);
        return card;
    }

    // =====================================================================
    // GIAO DIỆN PHÒNG ĐẤU GIÁ (AUCTION ROOM)
    // =====================================================================
    public void showAuctionRoom(Product product) {
        BorderPane roomLayout = new BorderPane();
        roomLayout.setPadding(new Insets(20, 30, 20, 30));
        roomLayout.setStyle("-fx-background-color: #f4f6f7;");

        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Button btnBack = new Button("< Quay lại Chợ");
        btnBack.setStyle("-fx-background-color: transparent; -fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-cursor: hand; -fx-text-fill: #2c3e50;");
        Label lblHeaderTitle = new Label("SÀN ĐẤU GIÁ CHI TIẾT");
        lblHeaderTitle.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        headerBox.getChildren().addAll(btnBack, lblHeaderTitle);
        roomLayout.setTop(headerBox);
        BorderPane.setMargin(headerBox, new Insets(0, 0, 20, 0));

        VBox leftPanel = new VBox(15);
        leftPanel.setPrefWidth(400);
        leftPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        leftPanel.setPadding(new Insets(20));
        leftPanel.setAlignment(Pos.TOP_CENTER);

        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView();
        imgView.setFitWidth(300);
        imgView.setFitHeight(250);
        imgView.setPreserveRatio(true);
        imgView.setSmooth(true);
        try {
            String path = product.getImagePath();
            if (path != null && !path.isEmpty() && !path.equals("NONE") && new java.io.File(path).exists()) {
                imgView.setImage(new javafx.scene.image.Image(new java.io.File(path).toURI().toString()));
            } else {
                imgView.setImage(new javafx.scene.image.Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
            }
        } catch (Exception e) {}

        VBox imgContainer = new VBox(imgView);
        imgContainer.setAlignment(Pos.CENTER);
        imgContainer.setPrefSize(320, 260);
        imgContainer.setMinSize(320, 260);
        imgContainer.setMaxSize(320, 260);
        imgContainer.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; -fx-padding: 10; -fx-border-color: #ecf0f1; -fx-border-radius: 8;");

        Label lblName = new Label(product.getProName());
        lblName.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        lblName.setWrapText(true);

        Label lblCurrentPrice = new Label("Giá hiện tại: " + String.format("%,.0f VNĐ", product.getCurrentPrice()));
        lblCurrentPrice.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        Label lblCountdown = new Label("⏱ Còn lại: Đang tính...");
        lblCountdown.setStyle("-fx-font-size: 16; -fx-text-fill: #e67e22; -fx-font-weight: bold;");

        VBox detailBox = new VBox(10);
        detailBox.setStyle("-fx-background-color: #fcfcfc; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15;");
        Label lblDetailTitle = new Label("Thông tin chi tiết");
        lblDetailTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");

        String sellerEmail = "Không xác định";
        if (product.getSellerId() != null) {
            User seller = userRepo.findById(product.getSellerId());
            if (seller != null) sellerEmail = seller.getEmail();
        }
        Label lblSeller = new Label("Người đăng: " + sellerEmail);
        lblSeller.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        Label lblDescTitle = new Label("Mô tả sản phẩm:");
        Label lblDesc = new Label(product.getDescription());
        lblDesc.setWrapText(true);
        lblDesc.setStyle("-fx-text-fill: #555555;");

        Button btnReadMore = new Button("Xem đầy đủ chi tiết");
        btnReadMore.setStyle("-fx-background-color: transparent; -fx-border-color: #bdc3c7; -fx-border-radius: 3; -fx-font-size: 12; -fx-cursor: hand;");

        btnReadMore.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông tin chi tiết sản phẩm");
            alert.setHeaderText(product.getProName());
            TextArea area = new TextArea(product.getDescription());
            area.setWrapText(true); area.setEditable(false); area.setPrefSize(400, 250);
            alert.getDialogPane().setContent(area);
            alert.showAndWait();
        });

        detailBox.getChildren().addAll(lblDetailTitle, lblSeller, lblDescTitle, lblDesc, btnReadMore);
        leftPanel.getChildren().addAll(imgContainer, lblName, lblCurrentPrice, lblCountdown, detailBox);


        VBox rightPanel = new VBox(15);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        rightPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        rightPanel.setPadding(new Insets(20));

        Label lblHistoryTitle = new Label("Lịch sử trả giá");
        lblHistoryTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ListView<String> listHistory = new ListView<>();
        VBox.setVgrow(listHistory, Priority.ALWAYS);
        listHistory.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14; -fx-background-insets: 0; -fx-padding: 5;");

        listHistory.getItems().add("Hệ thống: Bắt đầu phiên đấu giá!");
        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");
        java.util.List<auction.model.BidTransaction> existingBids = bidRepo.findByProductId(product.getProId());
        if (existingBids != null) {
            for (auction.model.BidTransaction b : existingBids) {
                User u = userRepo.findById(b.getBidderId());
                String uName = (u != null) ? u.getEmail() : b.getBidderId();
                listHistory.getItems().add(1, "[" + b.getTime().format(timeFormatter) + "] " + uName + " trả: " + String.format("%,.0f VNĐ", b.getAmount()));
            }
        }

        HBox bidInputBox = new HBox(10);
        bidInputBox.setAlignment(Pos.CENTER);

        TextField txtBidAmount = new TextField();
        HBox.setHgrow(txtBidAmount, Priority.ALWAYS);
        txtBidAmount.setPromptText("Nhập mức giá bạn muốn trả (VNĐ)...");
        txtBidAmount.setStyle("-fx-font-size: 16; -fx-padding: 10; -fx-background-color: #f1f2f6; -fx-border-color: #dcdde1; -fx-border-radius: 5; -fx-background-radius: 5;");

        Button btnBid = new Button("Gửi");
        btnBid.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 5;");

        txtBidAmount.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) return;
            String rawNumber = newVal.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtBidAmount.setText(""); return; }
            try {
                txtBidAmount.setText(String.format("%,d", Long.parseLong(rawNumber)));
            } catch (Exception ex) { txtBidAmount.setText(oldVal); }
        });

        Label lblMessage = new Label();
        lblMessage.setStyle("-fx-font-weight: bold;");
        lblMessage.setWrapText(true);

        Button btnPayNow = new Button("💳 THANH TOÁN ĐƠN HÀNG NGAY");
        btnPayNow.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-padding: 12; -fx-cursor: hand; -fx-background-radius: 5; -fx-pref-width: 400;");
        btnPayNow.setVisible(false); btnPayNow.setManaged(false);

        final Runnable[] refreshPaymentUI = {null};
        refreshPaymentUI[0] = () -> {
            product.updateStatus();
            if (product.getStatus() == auction.mode.ProductStatus.CLOSED) {
                bidInputBox.setVisible(false); bidInputBox.setManaged(false);
                btnBid.setDisable(true); txtBidAmount.setDisable(true);

                auction.model.BidTransaction highestBid = bidRepo.findLatestByProductId(product.getProId());
                if (highestBid != null) {
                    boolean isPaid = walletService.isProductPaid(product.getProId());
                    if (isPaid) {
                        btnPayNow.setVisible(false); btnPayNow.setManaged(false);
                        if (currentUser != null && currentUser.getUserId().equals(highestBid.getBidderId())) {
                            lblMessage.setText("🎉 Giao dịch thành công! Bạn đã hoàn tất thanh toán hóa đơn này.");
                            lblMessage.setStyle("-fx-text-fill: #27ae60;");
                        } else if (currentUser != null && currentUser.getUserId().equals(product.getSellerId())) {
                            lblMessage.setText("💰 Khách đã trả tiền! Tiền bán hàng đã được chuyển thẳng vào Ví của bạn.");
                            lblMessage.setStyle("-fx-text-fill: #27ae60;");
                        } else {
                            lblMessage.setText("🏁 Phiên đấu giá kết thúc thành công (Đã hoàn tất thanh toán).");
                            lblMessage.setStyle("-fx-text-fill: #7f8c8d;");
                        }
                    } else {
                        if (currentUser != null && currentUser.getUserId().equals(highestBid.getBidderId())) {
                            lblMessage.setText("⚠️ Bạn đã thắng cuộc! Nếu vừa nạp tiền vào Ví, hãy bấm nút dưới để chốt tiền thanh toán.");
                            lblMessage.setStyle("-fx-text-fill: #e67e22;");
                            btnPayNow.setVisible(true); btnPayNow.setManaged(true);
                        } else if (currentUser != null && currentUser.getUserId().equals(product.getSellerId())) {
                            lblMessage.setText("⏳ Đang chờ người mua nạp tiền để hoàn tất thủ tục thanh toán...");
                            lblMessage.setStyle("-fx-text-fill: #f39c12;");
                        } else {
                            lblMessage.setText("🏁 Phiên đã khép lại. Chờ người thắng thanh toán hóa đơn.");
                            lblMessage.setStyle("-fx-text-fill: #7f8c8d;");
                        }
                    }
                } else {
                    lblMessage.setText("🏁 Không có ai tham gia trả giá.");
                    lblMessage.setStyle("-fx-text-fill: #7f8c8d;");
                }
            }
        };

        btnPayNow.setOnAction(ev -> {
            auction.model.BidTransaction highestBid = bidRepo.findLatestByProductId(product.getProId());
            if (highestBid != null) {
                User winner = userRepo.findById(highestBid.getBidderId());
                User seller = userRepo.findById(product.getSellerId());
                if (winner != null && seller != null) {
                    userRepo.loadUsers();
                    winner = userRepo.findById(winner.getUserId());
                    seller = userRepo.findById(seller.getUserId());

                    boolean paidSuccess = walletService.processAuctionPayment(winner, seller, highestBid.getAmount(), product.getProId(), product.getProName());
                    if (paidSuccess) {
                        showAlert("Thành công", "Chuyển tiền thành công! Người bán đã nhận được số tiền: " + String.format("%,.0f", highestBid.getAmount()) + " VNĐ.");

                        // TÍNH NĂNG MỚI 3: Gửi tin nhắn cá nhân (NOTIF_PRIV) báo đã chuyển tiền thành công
                        String msgToSeller = "Khách hàng " + winner.getFullName() + " đã thanh toán đơn hàng. Tiền đã được cộng vào ví!";
                        String msgToBuyer = "Bạn đã thanh toán thành công cho sản phẩm " + product.getProName();
                        networkClient.sendBid("NOTIF_PRIV_" + seller.getUserId(), 0, msgToSeller);
                        networkClient.sendBid("NOTIF_PRIV_" + winner.getUserId(), 0, msgToBuyer);
                        networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM"); // Ép hệ thống nạp lại ví của mọi máy

                        currentUser = userRepo.findById(currentUser.getUserId());
                        refreshPaymentUI[0].run();
                    } else {
                        showAlert("Thất bại", "Ví của bạn chỉ còn: " + String.format("%,.0f", winner.getBalance()) + " VNĐ. Không đủ thanh toán! Hãy ra trang chủ -> Bấm 'Ví Điện Tử' để nạp thêm tiền.");
                    }
                }
            }
        });

        if (currentUser instanceof auction.model.Admin) {
            btnBid.setDisable(true); txtBidAmount.setDisable(true);
            lblMessage.setText("⚠️ Quản trị viên không được phép tham gia đấu giá!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c;");
        } else if (product.getSellerId() != null && product.getSellerId().equals(currentUser.getUserId())) {
            btnBid.setDisable(true); txtBidAmount.setDisable(true);
            lblMessage.setText("⚠️ Bạn không thể tự đấu giá sản phẩm của mình!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c;");
        }

        bidInputBox.getChildren().addAll(txtBidAmount, btnBid);
        rightPanel.getChildren().addAll(lblHistoryTitle, listHistory, bidInputBox, btnPayNow, lblMessage);

        HBox mainContent = new HBox(20);
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        roomLayout.setCenter(mainContent);

        refreshPaymentUI[0].run();

        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            private boolean isFinished = false;

            @Override
            public void handle(long now) {
                java.time.Duration duration = java.time.Duration.between(java.time.LocalDateTime.now(), product.getEndTime());

                if (duration.isNegative() || duration.isZero()) {
                    lblCountdown.setText("ĐÃ KẾT THÚC");
                    btnBid.setDisable(true); txtBidAmount.setDisable(true);
                    this.stop();

                    if (!isFinished) {
                        isFinished = true;
                        javafx.application.Platform.runLater(() -> {
                            product.updateStatus();
                            refreshPaymentUI[0].run();

                            auction.model.BidTransaction highestBid = bidRepo.findLatestByProductId(product.getProId());

                            if (highestBid != null) {
                                User winner = userRepo.findById(highestBid.getBidderId());
                                if (winner != null) {
                                    // TÍNH NĂNG MỚI 3: Gửi thông báo công khai cho toàn hệ thống
                                    String announ = "Thành viên " + winner.getFullName() + " đã thắng sản phẩm " + product.getProName();
                                    networkClient.sendBid("NOTIF_WINNER", 0, announ);

                                    // TÍNH NĂNG MỚI 3: Gửi tin nhắn chứa ĐẦY ĐỦ THÔNG TIN vào riêng chuông của người bán
                                    if (product.getSellerId() != null) {
                                        String privateSellerMsg = "THÔNG TIN KHÁCH HÀNG: " + winner.getFullName() + " | SĐT: " + winner.getPhone() + " | Email: " + winner.getEmail() + " | CCCD: " + winner.getCccd();
                                        networkClient.sendBid("NOTIF_PRIV_" + product.getSellerId(), 0, privateSellerMsg);
                                    }

                                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                                    alert.setTitle("Kết Quả Phiên Đấu Giá");
                                    alert.setHeaderText("🎉 SẢN PHẨM ĐÃ TÌM THẤY CHỦ NHÂN!");
                                    alert.setContentText("Họ và tên: " + winner.getFullName() + "\nNgày sinh: " + winner.getDob() + "\nMức giá chốt: " + String.format("%,.0f VNĐ", highestBid.getAmount()));
                                    alert.show();

                                    if (currentUser != null && currentUser.getUserId().equals(product.getSellerId())) {
                                        Alert sellerAlert = new Alert(Alert.AlertType.INFORMATION);
                                        sellerAlert.setTitle("Thông Tin Người Mua");
                                        sellerAlert.setHeaderText("📞 Thông tin liên lạc chi tiết của khách hàng");
                                        sellerAlert.setContentText("Tài khoản: " + winner.getUsername() + "\nHọ và tên: " + winner.getFullName() + "\nNgày sinh: " + winner.getDob() + "\nCCCD: " + winner.getCccd() + "\nSố điện thoại: " + winner.getPhone() + "\nEmail: " + winner.getEmail() + "\n\nVui lòng liên hệ với người mua để tiến hành giao dịch.");
                                        sellerAlert.show();
                                        AuctionApp.bidService.handleAuctionClose(product);
                                    }
                                }
                            } else {
                                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                                alert.setTitle("Kết Quả Phiên Đấu Giá");
                                alert.setHeaderText("Phiên đấu giá đã khép lại");
                                alert.setContentText("Rất tiếc, sản phẩm này không có ai tham gia trả giá.");
                                alert.show();
                            }
                        });
                    }
                } else {
                    lblCountdown.setText(String.format("⏱ Còn lại: %02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart()));
                }
            }
        };
        timer.start();

        auction.event.AuctionEventListener listener = new auction.event.AuctionEventListener() {
            @Override
            public void onNewBid(auction.event.BidEvent event) {
                if (event.getProduct().getProId().equals(product.getProId())) {
                    javafx.application.Platform.runLater(() -> {
                        product.setCurrentPrice(event.getAmount());
                        lblCurrentPrice.setText("Giá hiện tại: " + String.format("%,.0f VNĐ", event.getAmount()));

                        String timeNow = java.time.LocalDateTime.now().format(timeFormatter);
                        User u = userRepo.findById(event.getBidderId());
                        String uName = (u != null) ? u.getEmail() : event.getBidderId();
                        listHistory.getItems().add(1, "[" + timeNow + "] " + uName + " trả: " + String.format("%,.0f VNĐ", event.getAmount()));

                        if (currentUser != null && !event.getBidderId().equals(currentUser.getUserId())) {
                            lblMessage.setText("⚠️ Có người vừa đẩy giá lên cao hơn!");
                            lblMessage.setStyle("-fx-text-fill: #e67e22;");
                        }
                    });
                }
            }
            @Override
            public void onAuctionFinished(auction.event.AuctionResultEvent event) {}
        };
        AuctionApp.eventPublisher.register(listener);

        btnBid.setOnAction(e -> {
            lblMessage.setText("");
            try {
                if (currentUser == null) { lblMessage.setText("❌ Phiên đăng nhập đã hết!"); lblMessage.setStyle("-fx-text-fill: #c0392b;"); return; }
                if (txtBidAmount.getText().isEmpty()) { lblMessage.setText("❌ Vui lòng nhập số tiền!"); lblMessage.setStyle("-fx-text-fill: #c0392b;"); return; }

                double amount = Double.parseDouble(txtBidAmount.getText().replaceAll(",", "").trim());
                auction.dto.BidRequest request = new auction.dto.BidRequest();
                request.setProductId(product.getProId()); request.setBidderId(currentUser.getUserId()); request.setAmount(amount);

                auction.dto.ApiResponse<auction.dto.BidResult> response = AuctionApp.auctionController.placeBid(request);

                if ("success".equals(response.getStatus())) {
                    lblMessage.setText("🎉 Đặt giá thành công!");
                    lblMessage.setStyle("-fx-text-fill: #27ae60;");
                    txtBidAmount.clear();

                    networkClient.sendBid(product.getProId(), amount, currentUser.getUserId());

                    product.setCurrentPrice(amount);
                    try {
                        java.util.List<auction.model.Product> list = auction.repository.ProductRepository.readAllProducts();
                        for (auction.model.Product p : list) {
                            if (p.getProId().equals(product.getProId())) { p.setCurrentPrice(amount); break; }
                        }
                        auction.repository.ProductRepository.writeAllProducts(list);
                    } catch (Exception ex) {}
                }
            } catch (NumberFormatException ex) { lblMessage.setText("❌ Giá không hợp lệ!"); lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.BidTooLowException ex) { lblMessage.setText("❌ Phải cao hơn " + String.format("%,.0f", ex.getCurrentPrice())); lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.StaleBidException ex) { lblMessage.setText("⚠️ Giá hiện tại đã lên " + String.format("%,.0f", ex.getActualPrice())); lblMessage.setStyle("-fx-text-fill: #e67e22;");
            } catch (Exception ex) { lblMessage.setText("❌ " + ex.getMessage()); lblMessage.setStyle("-fx-text-fill: #c0392b;"); }
        });

        btnBack.setOnAction(e -> {
            timer.stop();
            AuctionApp.eventPublisher.unregister(listener);
            showMainDashboard();
        });

        StackPane root = createRoot();
        root.getChildren().add(roomLayout);
        this.stage.setTitle("Phòng Đấu Giá - " + product.getProName());
        switchView(root);
    }

    // =====================================================================
    // GIAO DIỆN VÍ ĐIỆN TỬ
    // =====================================================================
    public void showWallet() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f4f6f7;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Button btnBack = new Button("← Quay lại");
        btnBack.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-cursor: hand;");
        btnBack.setOnAction(e -> showMainDashboard());
        Label lblTitle = new Label("VÍ ĐIỆN TỬ HỆ THỐNG");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        header.getChildren().addAll(btnBack, lblTitle);
        layout.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 20, 0));

        VBox center = new VBox(20);
        center.setAlignment(Pos.TOP_CENTER);

        VBox balanceCard = new VBox(10);
        balanceCard.setAlignment(Pos.CENTER);
        balanceCard.setStyle("-fx-background-color: #2980b9; -fx-background-radius: 10; -fx-padding: 25;");
        Label lblBalTitle = new Label("SỐ DƯ TÀI KHOẢN HIỆN TẠI");
        lblBalTitle.setStyle("-fx-text-fill: white; -fx-font-size: 14;");

        userRepo.loadUsers();
        currentUser = userRepo.findById(currentUser.getUserId());

        Label lblBalance = new Label(String.format("%,.0f VNĐ", currentUser.getBalance()));
        lblBalance.setStyle("-fx-text-fill: white; -fx-font-size: 38; -fx-font-weight: bold;");
        balanceCard.getChildren().addAll(lblBalTitle, lblBalance);

        HBox actionBox = new HBox(15);
        actionBox.setAlignment(Pos.CENTER);
        TextField txtAmount = new TextField();
        txtAmount.setPromptText("Nhập số tiền giao dịch...");
        txtAmount.setStyle("-fx-font-size: 16; -fx-padding: 10; -fx-background-radius: 5;");

        txtAmount.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) return;
            String rawNumber = newVal.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtAmount.setText(""); return; }
            try { txtAmount.setText(String.format("%,d", Long.parseLong(rawNumber))); } catch (Exception ex) { txtAmount.setText(oldVal); }
        });

        Button btnDeposit = new Button("⬇ Nạp Tiền");
        btnDeposit.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15; -fx-padding: 10 20; -fx-cursor: hand;");
        Button btnWithdraw = new Button("⬆ Rút Tiền");
        btnWithdraw.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15; -fx-padding: 10 20; -fx-cursor: hand;");
        actionBox.getChildren().addAll(txtAmount, btnDeposit, btnWithdraw);

        Label lblHistTitle = new Label("Sổ nhật ký giao dịch tài chính (Nạp/Rút/Thanh toán)");
        lblHistTitle.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #34495e;");
        ListView<String> lvHistory = new ListView<>();
        VBox.setVgrow(lvHistory, Priority.ALWAYS);
        lvHistory.setStyle("-fx-font-size: 14; -fx-font-family: 'Consolas';");

        Runnable updateHistory = () -> {
            lvHistory.getItems().clear();
            for(auction.model.Transaction t : walletService.getHistory(currentUser.getUserId())) {
                String symbol = (t.getType().equals("NẠP TIỀN") || t.getType().equals("NHẬN TIỀN")) ? "+" : "-";
                lvHistory.getItems().add(String.format("[%s] %s: %s%,.0f VNĐ -> %s",
                        t.getTime().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                        t.getType(), symbol, Math.abs(t.getAmount()), t.getNote()));
            }
        };
        updateHistory.run();

        btnDeposit.setOnAction(e -> {
            try {
                double amt = Double.parseDouble(txtAmount.getText().replaceAll(",", ""));
                if (walletService.deposit(currentUser, amt)) {
                    lblBalance.setText(String.format("%,.0f VNĐ", currentUser.getBalance()));
                    updateHistory.run(); txtAmount.clear(); showAlert("Thành công", "Đã nạp tiền vào ví điện tử thành công!");
                }
            } catch (Exception ex) { showAlert("Lỗi", "Mức nhập không hợp lệ!"); }
        });

        btnWithdraw.setOnAction(e -> {
            try {
                double amt = Double.parseDouble(txtAmount.getText().replaceAll(",", ""));
                if (walletService.withdraw(currentUser, amt)) {
                    lblBalance.setText(String.format("%,.0f VNĐ", currentUser.getBalance()));
                    updateHistory.run(); txtAmount.clear(); showAlert("Thành công", "Đã lập lệnh rút tiền thành công!");
                } else { showAlert("Thất bại", "Số dư tài khoản không đủ để thực hiện giao dịch rút tiền!"); }
            } catch (Exception ex) { showAlert("Lỗi", "Mức nhập không hợp lệ!"); }
        });

        center.getChildren().addAll(balanceCard, actionBox, lblHistTitle, lvHistory);
        layout.setCenter(center);
        switchView(new StackPane(layout));
    }

    // =====================================================================
    // GIAO DIỆN ĐĂNG KÝ VÀ QUÊN MẬT KHẨU
    // =====================================================================
    public void showRegister() {
        VBox form = createFormLayout();
        Label lblTitle = new Label("ĐĂNG KÝ TÀI KHOẢN");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 15 0;");

        TextField txtUser = new TextField(); TextField txtName = new TextField(); TextField txtDob = new TextField();
        TextField txtCccd = new TextField(); TextField txtSdt = new TextField(); TextField txtMail = new TextField();
        PasswordField txtPass = new PasswordField(); PasswordField txtConfirm = new PasswordField();

        Button btnReg = new Button("Hoàn tất Đăng ký");
        btnReg.setMaxWidth(Double.MAX_VALUE); btnReg.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        Button btnBack = new Button("Quay lại Đăng nhập");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;");
        btnBack.setOnAction(e -> showLogin());

        btnReg.setOnAction(e -> {
            User newUser = new User(txtUser.getText(), txtName.getText(), txtDob.getText(), txtCccd.getText(), txtSdt.getText(), txtMail.getText(), txtPass.getText());
            String result = userController.register(newUser, txtConfirm.getText());
            if (result.equals("SUCCESS")) { showAlert("Thành công", "Đăng ký thành công!"); showLogin(); }
            else { showAlert("Lỗi", result); }
        });

        form.getChildren().addAll(lblTitle, createInputGroup("Tên đăng nhập:", txtUser), createInputGroup("Họ và tên:", txtName), createInputGroup("Ngày tháng năm sinh:", txtDob), createInputGroup("Số CCCD:", txtCccd), createInputGroup("Số điện thoại:", txtSdt), createInputGroup("Email:", txtMail), createInputGroup("Mật khẩu:", txtPass), createInputGroup("Xác nhận mật khẩu:", txtConfirm), btnReg, btnBack);
        StackPane centerWrapper = new StackPane(form); centerWrapper.setPadding(new Insets(30, 0, 30, 0));
        ScrollPane scrollPane = new ScrollPane(centerWrapper); scrollPane.setFitToWidth(true); scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        StackPane root = createRoot(); root.getChildren().add(scrollPane); switchView(root);
    }

    public void showForgotPassword() {
        VBox form = createFormLayout(); Label lblTitle = new Label("QUÊN MẬT KHẨU"); lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 15 0;");
        TextField txtCccd = new TextField(); TextField txtVerify = new TextField();
        Button btnCheck = new Button("Xác thực thông tin"); btnCheck.setMaxWidth(Double.MAX_VALUE); btnCheck.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        VBox vbNewPass = new VBox(10); PasswordField newPass = new PasswordField();
        Button btnSave = new Button("Lưu mật khẩu mới"); btnSave.setMaxWidth(Double.MAX_VALUE); btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        vbNewPass.getChildren().addAll(createInputGroup("Nhập mật khẩu mới:", newPass), btnSave); vbNewPass.setVisible(false);
        Button btnBack = new Button("Quay lại Đăng nhập"); btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-underline: true;"); btnBack.setOnAction(e -> showLogin());

        btnCheck.setOnAction(e -> { vbNewPass.setVisible(true); btnCheck.setDisable(true); });
        btnSave.setOnAction(e -> {
            if (newPass.getText().isEmpty()) return;
            boolean success = userController.resetPassword(txtCccd.getText(), txtVerify.getText(), newPass.getText());
            if (success) { showAlert("Thành công", "Mật khẩu đã được cập nhật!"); showLogin(); }
            else { showAlert("Lỗi", "Thông tin CCCD hoặc SĐT/Email không chính xác!"); vbNewPass.setVisible(false); btnCheck.setDisable(false); }
        });

        form.getChildren().addAll(lblTitle, createInputGroup("Nhập số CCCD:", txtCccd), createInputGroup("Nhập Email/SĐT để xác thực:", txtVerify), btnCheck, vbNewPass, btnBack);
        StackPane root = createRoot(); root.getChildren().add(form); switchView(root);
    }

    // =====================================================================
    // GIAO DIỆN THÊM SẢN PHẨM MỚI
    // =====================================================================
    private void showAddProductDialog(Product targetProduct) {
        boolean isEditMode = (targetProduct != null);

        Stage dialogStage = new Stage();
        dialogStage.setTitle(isEditMode ? "Cập Nhật Sản Phẩm" : "Đăng Sản Phẩm Mới");
        dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialogStage.initOwner(this.stage);

        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: white;");

        Label lblTitle = new Label(isEditMode ? "SỬA ĐỔI THÔNG TIN SẢN PHẨM" : "NHẬP THÔNG TIN SẢN PHẨM");
        lblTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField txtName = new TextField(isEditMode ? targetProduct.getProName() : "");
        TextField txtType = new TextField(isEditMode ? targetProduct.getProType() : "");

        TextArea txtDesc = new TextArea(isEditMode ? targetProduct.getDescription() : "");
        txtDesc.setPrefRowCount(3);

        TextField txtStartPrice = new TextField(isEditMode ? String.format("%,.0f", targetProduct.getStartPrice()) : "");
        txtStartPrice.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) return;
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtStartPrice.setText(""); return; }
            try { txtStartPrice.setText(String.format("%,d", Long.parseLong(rawNumber))); } catch (Exception ex) { txtStartPrice.setText(oldValue); }
        });

        Label lblStartInfo = new Label("Thời điểm bắt đầu đấu giá:");
        lblStartInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        DatePicker datePicker = new DatePicker(java.time.LocalDate.now());
        datePicker.setPrefWidth(130);

        ComboBox<Integer> cbHour = new ComboBox<>();
        for(int i = 0; i < 24; i++) cbHour.getItems().add(i);
        cbHour.setValue(java.time.LocalTime.now().getHour());

        ComboBox<Integer> cbMinute = new ComboBox<>();
        for(int i = 0; i < 60; i += 5) cbMinute.getItems().add(i);
        cbMinute.setValue(0);

        HBox startDateTimeBox = new HBox(10, datePicker, new Label("Giờ:"), cbHour, new Label("Phút:"), cbMinute);
        startDateTimeBox.setAlignment(Pos.CENTER_LEFT);

        TextField txtDurationMinutes = new TextField();
        txtDurationMinutes.setPromptText("Ví dụ: 60");
        if (isEditMode && targetProduct.getStartTime() != null && targetProduct.getEndTime() != null) {
            long duration = java.time.Duration.between(targetProduct.getStartTime(), targetProduct.getEndTime()).toMinutes();
            txtDurationMinutes.setText(String.valueOf(duration));
        }

        Label lblImage = new Label("Ảnh minh họa sản phẩm:");
        lblImage.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        javafx.scene.image.ImageView imgPreview = new javafx.scene.image.ImageView();
        imgPreview.setFitWidth(150); imgPreview.setFitHeight(150); imgPreview.setPreserveRatio(true);

        Button btnChooseImage = new Button("📁 Chọn ảnh từ máy tính");
        btnChooseImage.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-cursor: hand;");
        final String[] selectedImagePath = {""};

        btnChooseImage.setOnAction(e -> {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            java.io.File selectedFile = fileChooser.showOpenDialog(dialogStage);
            if (selectedFile != null) {
                selectedImagePath[0] = selectedFile.getAbsolutePath();
                imgPreview.setImage(new Image(selectedFile.toURI().toString()));
            }
        });

        VBox imageBox = new VBox(10, lblImage, btnChooseImage, imgPreview);

        Label lblPriceError = new Label(); lblPriceError.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        Label lblDurationError = new Label(); lblDurationError.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        Button btnSave = new Button(isEditMode ? "Lưu Chỉnh Sửa" : "Đăng Sản Phẩm");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSave.setMaxWidth(Double.MAX_VALUE);

        btnSave.setOnAction(e -> {
            lblPriceError.setText(""); lblDurationError.setText("");
            boolean hasError = false;
            double price = 0; int minutes = 0;

            try {
                price = Double.parseDouble(txtStartPrice.getText().replaceAll(",", "").trim());
            } catch (Exception ex) {
                lblPriceError.setText("❌ Giá khởi điểm không được bỏ trống và phải là số!");
                hasError = true;
            }

            try {
                minutes = Integer.parseInt(txtDurationMinutes.getText().trim());
                if (minutes <= 0) throw new Exception();
            } catch (Exception ex) {
                lblDurationError.setText("❌ Thời lượng đấu giá (Phút) phải là số nguyên dương!");
                hasError = true;
            }

            if (hasError) return;

            try {
                java.time.LocalDateTime start = java.time.LocalDateTime.of(datePicker.getValue(), java.time.LocalTime.of(cbHour.getValue(), cbMinute.getValue()));
                if (start.isBefore(java.time.LocalDateTime.now().minusMinutes(2))) {
                    lblDurationError.setText("❌ Thời gian bắt đầu không được ở trong quá khứ!");
                    return;
                }

                java.time.LocalDateTime end = start.plusMinutes(minutes);
                File imageFile = null;
                if (!selectedImagePath[0].isEmpty()) imageFile = new File(selectedImagePath[0]);

                if (isEditMode) {
                    targetProduct.setProName(txtName.getText().trim());
                    targetProduct.setProType(txtType.getText().trim());
                    targetProduct.setDescription(txtDesc.getText().trim());
                    targetProduct.setStartPrice(price);
                    targetProduct.setCurrentPrice(price);
                    targetProduct.setStartTime(start);
                    targetProduct.setEndTime(end);

                    java.util.List<Product> list = ProductRepository.readAllProducts();
                    for(int i=0; i<list.size(); i++) {
                        if (list.get(i).getProId().equals(targetProduct.getProId())) { list.set(i, targetProduct); break; }
                    }
                    ProductRepository.writeAllProducts(list);
                    showAlert("Thành công", "Đã cập nhật chỉnh sửa sản phẩm!");
                } else {
                    productService.createProduct(txtName.getText().trim(), txtType.getText().trim(), txtDesc.getText().trim(), price, start, end, imageFile, currentUser.getUserId());
                    showAlert("Thành công", "Đăng sản phẩm thành công!");
                }

                networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM");

                dialogStage.close();
                showMainDashboard();
            } catch (Exception ex) { lblPriceError.setText("Lỗi: " + ex.getMessage()); }
        });

        vbox.getChildren().addAll(lblTitle,
                createInputGroup("Tên sản phẩm:", txtName), createInputGroup("Loại sản phẩm:", txtType),
                createInputGroup("Mô tả:", txtDesc),
                createInputGroup("Giá khởi điểm (VND):", txtStartPrice), lblPriceError,
                lblStartInfo, startDateTimeBox,
                createInputGroup("Thời lượng đấu giá (Phút):", txtDurationMinutes), lblDurationError,
                imageBox, btnSave);

        ScrollPane scrollPane = new ScrollPane(vbox); scrollPane.setFitToWidth(true); scrollPane.setStyle("-fx-background: white;");
        Scene scene = new Scene(scrollPane, 500, 650);
        dialogStage.setScene(scene); dialogStage.show();
    }

    public void showUserManagement() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(20)); layout.setStyle("-fx-background-color: #f4f6f7;");
        HBox header = new HBox(20); header.setAlignment(Pos.CENTER_LEFT); Button btnBack = new Button("← Quay lại"); btnBack.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-cursor: hand;"); btnBack.setOnAction(e -> showMainDashboard()); Label lblTitle = new Label("QUẢN LÝ TÀI KHOẢN NGƯỜI DÙNG"); lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2c3e50;"); header.getChildren().addAll(btnBack, lblTitle); layout.setTop(header); BorderPane.setMargin(header, new Insets(0, 0, 20, 0));
        VBox listUsers = new VBox(10); java.util.List<User> allUsers = userRepo.getAllUsers();
        for (User u : allUsers) {
            if (u.getUsername().equals(currentUser.getUsername())) continue;
            HBox row = new HBox(15); row.setPadding(new Insets(15)); row.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);"); row.setAlignment(Pos.CENTER_LEFT);
            VBox info = new VBox(5); Label lblName = new Label(u.getFullName() + " (@" + u.getUsername() + ")"); lblName.setStyle("-fx-font-weight: bold; -fx-font-size: 16;"); Label lblContact = new Label("Email: " + u.getEmail() + " | SĐT: " + u.getPhone() + " | Role: " + (u instanceof auction.model.Admin ? "ADMIN" : "USER")); lblContact.setStyle("-fx-text-fill: #7f8c8d;"); info.getChildren().addAll(lblName, lblContact);
            Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
            Label lblStatus = new Label(u.isActive() ? "Đang hoạt động" : "Đã bị khóa"); lblStatus.setStyle(u.isActive() ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            Button btnAction = new Button(u.isActive() ? "🔒 Khóa tài khoản" : "🔓 Mở khóa"); btnAction.setStyle(u.isActive() ? "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;" : "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
            btnAction.setOnAction(e -> {
                u.setActive(!u.isActive());
                userRepo.saveUsers(allUsers);
                // Đồng bộ ép máy khách văng ra ngay
                networkClient.sendBid("SYSTEM_RELOAD", 0, "SYSTEM");
                showUserManagement();
            });
            row.getChildren().addAll(info, spacer, lblStatus, btnAction); listUsers.getChildren().add(row);
        }
        ScrollPane scrollPane = new ScrollPane(listUsers); scrollPane.setFitToWidth(true); scrollPane.setStyle("-fx-background-color: transparent;"); layout.setCenter(scrollPane);
        StackPane root = new StackPane(layout); this.stage.setTitle("Quản Lý Người Dùng"); switchView(root);
    }

    private VBox createFormLayout() { VBox form = new VBox(15); form.setAlignment(Pos.CENTER); form.setPadding(new Insets(40)); form.setMaxWidth(400); form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);"); return form; }
    private VBox createInputGroup(String labelText, Control inputControl) { VBox group = new VBox(5); Label label = new Label(labelText); label.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;"); inputControl.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;"); group.getChildren().addAll(label, inputControl); return group; }
    private StackPane createRoot() { StackPane root = new StackPane(); try { Image img = new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()); root.setBackground(new Background(new BackgroundImage(img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, false, true)))); } catch (Exception e) { root.setStyle("-fx-background-color: #34495e;"); } return root; }
    private void showAlert(String title, String content) { Alert alert = new Alert(Alert.AlertType.INFORMATION); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content); alert.showAndWait(); }
    public static void main(String[] args) { launch(args); }
}