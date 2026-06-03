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
import java.util.ArrayList;
import java.util.List;

public class AuctionApp extends Application {

    // =====================================================================
    // GLOBAL STATE - QUẢN LÝ TRẠNG THÁI TẬP TRUNG (FIREBASE)
    // =====================================================================

    public static User currentUser;

    public static final UserRepository userRepo = new UserRepository();
    public static final ProductRepository productRepo = new ProductRepository();

    // Sử dụng Firebase cho toàn bộ hệ thống
    public static final auction.repository.FirebaseBidRepository bidRepo = new auction.repository.FirebaseBidRepository();
    public static final auction.repository.FirebaseNotificationRepository notificationRepo = new auction.repository.FirebaseNotificationRepository();

    // FIX LỖI DÒNG 41: Bỏ tham số notificationRepo đi vì Service mới không cần nữa
    public static final NotificationService notificationService = new NotificationService();

    public static final RealtimeService realtimeService = new RealtimeService();
    public static final AuctionEventPublisher eventPublisher = new AuctionEventPublisher();
    public static final ProductService productService = new ProductService();
    public static final BidService bidService = new BidService(bidRepo, realtimeService, eventPublisher, userRepo, notificationService);

    public static final WalletService walletService = new WalletService(userRepo);

    private UserController userController = new UserController();
    public static final AuctionController auctionController = new AuctionController(bidService, productRepo);
    // 👉 BƯỚC 1: ÔNG DÁN 3 DÒNG MỚI NÀY VÀO NGAY ĐÂY NHÉ:
    private static com.google.firebase.database.ValueEventListener activeProductListener;
    private static com.google.firebase.database.ValueEventListener activeBidsListener;
    private static String activeProductId;
    // tránh văng phòng
    public static boolean isInsideRoom = false; // Biến cờ khóa văng phòng
    // Chuông thông báo (CODE CŨ CỦA BẠN - Giữ nguyên không xóa)
    private static MenuButton btnNotificationBell;

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // KÍCH HOẠT FIREBASE
        FirebaseConfig.initFirebase();
        // Bật lưới nghe sản phẩm: Cứ có máy khác đăng, xóa hoặc duyệt là tự refresh
        auction.repository.ProductRepository.setOnDataChanged(() -> {
            // Chỉ tự vẽ lại Dashboard nếu người dùng ĐÃ ĐĂNG NHẬP VÀ ĐANG Ở NGOÀI SẢNH (không ở trong phòng đấu giá)
            if (stage.getScene() != null && currentUser != null && !isInsideRoom) {
                javafx.application.Platform.runLater(() -> {
                    showMainDashboard();
                });
            }
        });
        ProductRepository.startRealtimeProductSync();
        showLogin();


        // === TÍNH NĂNG CŨ: LẮNG NGHE CHUÔNG THÔNG BÁO REALTIME ===
        notificationRepo.setOnNewNotification(() -> {
            // updateNotificationBellItems();
            auction.model.Notification notif = notificationRepo.getLatestNotif();
            if (notif != null && currentUser != null) {
                // FIX LỖI DÒNG 110: Đổi getReceiverId thành getTargetUserId
                /* if (notif.getTargetUserId() != null && notif.getTargetUserId().equals(currentUser.getUserId())) {
                    showAlert("Thông báo mới từ Hệ thống", notif.getMessage());
                } */
            }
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

    // === TÍNH NĂNG CŨ: PHÂN LUỒNG THÔNG BÁO (GLOBAL / PRIVATE) (Giữ nguyên) ===
    private static void updateNotificationBellItems() {
        if (btnNotificationBell == null) return;
        btnNotificationBell.getItems().clear();

        java.util.List<auction.model.Notification> allNotifs = notificationRepo.findAll();
        java.util.List<String> displayNotifs = new java.util.ArrayList<>();

        // FIX LỖI DÒNG 112: Đổi getReceiverId thành getTargetUserId
        for (auction.model.Notification n : allNotifs) {
            if ("GLOBAL".equals(n.getTargetUserId())) {
                displayNotifs.add("📢 TỔNG ĐÀI: " + n.getMessage());
            } else if (currentUser != null && n.getTargetUserId() != null && n.getTargetUserId().equals(currentUser.getUserId())) {
                displayNotifs.add("🔒 CÁ NHÂN: " + n.getMessage());
            }
        }

        // Đảo ngược để tin mới nhất nổi lên trên cùng
        java.util.Collections.reverse(displayNotifs);

        if (displayNotifs.isEmpty()) {
            MenuItem emptyItem = new MenuItem("Chưa có thông báo mới");
            emptyItem.setDisable(true);
            btnNotificationBell.getItems().add(emptyItem);
        } else {
            for (String msg : displayNotifs) {
                btnNotificationBell.getItems().add(new MenuItem(msg));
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
                currentUser = new auction.model.Admin("ADMIN-VIP", "admin", "Quản lí hệ thống", "01/04/2026", "034207202529", "0399364089", "admin@vnu.edu.vn", "123456");
                auction.utils.Toast.show("👨‍💼 Chào mừng Sếp Admin quay trở lại!", stage);
                showMainDashboard();
                return;
            }

            boolean success = false;
            for (User u : userRepo.getAllUsers()) {
                if ((u.getUsername().equals(username) || u.getCccd().equals(username)) && u.getPassword().equals(password)) {
                    currentUser = u;
                    success = true;
                    break;
                }
            }

            if (success) {
                if (currentUser != null && !currentUser.isActive()) {
                    showAlert("Tài khoản bị khóa", "Tài khoản của bạn đã bị Admin khóa do vi phạm chính sách!");
                    currentUser = null;
                    return;
                }
                auction.utils.Toast.show("✅ Đăng nhập thành công!", stage);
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

        // === THÊM MỚI: CHUÔNG THÔNG BÁO THÔNG MINH ===
        Button btnBell = new Button("🔔");
        btnBell.setStyle("-fx-background-color: transparent; -fx-font-size: 18px; -fx-cursor: hand; -fx-padding: 5px; -fx-background-radius: 50%;");
        btnBell.setOnMouseEntered(e -> btnBell.setStyle("-fx-background-color: #f1f2f6; -fx-font-size: 18px; -fx-cursor: hand; -fx-padding: 5px; -fx-background-radius: 50%;"));
        btnBell.setOnMouseExited(e -> btnBell.setStyle("-fx-background-color: transparent; -fx-font-size: 18px; -fx-cursor: hand; -fx-padding: 5px; -fx-background-radius: 50%;"));
        btnBell.setOnAction(e -> showNotificationPopup(currentUser != null ? currentUser.getUserId() : ""));

        // Lắng nghe xem có thông báo chưa đọc không để hiện chấm đỏ
        if (currentUser != null) {
            auction.repository.FirebaseConfig.getRef().child("notifications").orderByChild("targetUserId").equalTo(currentUser.getUserId())
                    .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                        @Override
                        public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                            boolean hasUnread = false;
                            for (com.google.firebase.database.DataSnapshot data : snapshot.getChildren()) {
                                Boolean isRead = data.child("isRead").getValue(Boolean.class);
                                if (isRead != null && !isRead) { hasUnread = true; break; }
                            }
                            final boolean finalHasUnread = hasUnread;
                            Platform.runLater(() -> btnBell.setText(finalHasUnread ? "🔔🔴" : "🔔"));
                        }
                        @Override
                        public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                    });
        }

        Button btnRefresh = new Button("🔄 Làm mới");
        btnRefresh.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-border-radius: 5;");
        btnRefresh.setOnAction(e -> showMainDashboard());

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

        headerTop.getChildren().addAll(btnBell, btnRefresh, spacerLeft, lblWelcome, spacerRight, clockBox);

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

        Label lblFilterTitle = new Label("Trạng thái");
        lblFilterTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ToggleGroup filterGroup = new ToggleGroup();
        RadioButton rbAll = new RadioButton("Tất cả"); rbAll.setToggleGroup(filterGroup); rbAll.setSelected(true);
        RadioButton rbUpcoming = new RadioButton("Sắp/Đang chờ duyệt"); rbUpcoming.setToggleGroup(filterGroup);
        RadioButton rbOngoing = new RadioButton("Đang diễn ra"); rbOngoing.setToggleGroup(filterGroup);
        RadioButton rbClosed = new RadioButton("Đã kết thúc"); rbClosed.setToggleGroup(filterGroup);

        // --- THÊM MỚI: KHỐI THÔNG TIN CÔNG TY (FOOTER TRÁI) ---

        // 1. Tạo một khoảng trống tàng hình để đẩy khối thông tin xuống tít dưới đáy
        Region spacerLeftSidebar = new Region();
        VBox.setVgrow(spacerLeftSidebar, Priority.ALWAYS);

        // 2. Tạo khối chứa thông tin liên hệ
        VBox companyInfoBox = new VBox(5);
        companyInfoBox.setStyle("-fx-padding: 15 0 0 0; -fx-border-color: #bdc3c7; -fx-border-width: 1 0 0 0;"); // Có đường kẻ xám mỏng ở trên

        Label lblCompanyName = new Label("CÔNG TY ĐẤU GIÁ\nN12-UET-VNU");
        lblCompanyName.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");

        Label lblContactIntro = new Label("Mọi thắc mắc của quý khách hàng xin liên hệ tới:");
        lblContactIntro.setStyle("-fx-font-size: 11; -fx-text-fill: #7f8c8d;");
        lblContactIntro.setWrapText(true);

        Label lblPhone = new Label("📞 SĐT: 0399364089");
        lblPhone.setStyle("-fx-font-size: 12; -fx-text-fill: #34495e; -fx-font-weight: bold;");

        Label lblEmail = new Label("📧 Email: admin@vnu.edu.vn");
        lblEmail.setStyle("-fx-font-size: 12; -fx-text-fill: #34495e; -fx-font-weight: bold;");
        lblEmail.setWrapText(true);

        Label lblThanks = new Label("Xin chân thành cảm ơn quý khách!");
        lblThanks.setStyle("-fx-font-size: 11; -fx-text-fill: #27ae60; -fx-font-style: italic; -fx-padding: 5 0 0 0;");
        lblThanks.setWrapText(true);

        companyInfoBox.getChildren().addAll(lblCompanyName, lblContactIntro, lblPhone, lblEmail, lblThanks);

        // 3. Add toàn bộ các nút radio, khoảng trống và khối thông tin vào thanh bên trái
        leftSidebar.getChildren().addAll(lblFilterTitle, new Separator(), rbAll, rbUpcoming, rbOngoing, rbClosed, spacerLeftSidebar, companyInfoBox);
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

        if (currentUser != null) {
            FirebaseConfig.getRef().child("avatars").child(currentUser.getUsername()).addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                @Override
                public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String base64 = snapshot.getValue(String.class);
                        byte[] imgBytes = java.util.Base64.getDecoder().decode(base64);
                        Platform.runLater(() -> avatarCircle.setFill(new javafx.scene.paint.ImagePattern(new Image(new java.io.ByteArrayInputStream(imgBytes)))));
                    } else {
                        Platform.runLater(() -> avatarCircle.setFill(new javafx.scene.paint.ImagePattern(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()))));
                    }
                }
                @Override
                public void onCancelled(com.google.firebase.database.DatabaseError error) {}
            });
        }

        avatarCircle.setCursor(javafx.scene.Cursor.HAND);
        avatarCircle.setOnMouseClicked(e -> showProfileDialog());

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
                else if (mode.equals("CLOSED") && (status.equals("CLOSED") || status.equals("REJECTED") || status.equals("PAID") || status.equals("CANCELED"))) matchStatus = true;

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
        this.stage.setTitle("Sàn Giao Dịch");
        switchView(root);
    }

    // =====================================================================
    // DIALOG QUẢN LÝ HỒ SƠ & THAY AVATAR FIREBASE
    // =====================================================================
    private void showProfileDialog() {
        if (currentUser == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Hồ Sơ Người Dùng");
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialog.initOwner(this.stage);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: white;");

        javafx.scene.image.ImageView imgAvatar = new javafx.scene.image.ImageView();
        imgAvatar.setFitWidth(150); imgAvatar.setFitHeight(150); imgAvatar.setPreserveRatio(true);

        FirebaseConfig.getRef().child("avatars").child(currentUser.getUsername()).addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String base64 = snapshot.getValue(String.class);
                    byte[] imgBytes = java.util.Base64.getDecoder().decode(base64);
                    Platform.runLater(() -> imgAvatar.setImage(new Image(new java.io.ByteArrayInputStream(imgBytes))));
                } else {
                    Platform.runLater(() -> imgAvatar.setImage(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm())));
                }
            }
            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {}
        });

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

        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");
        infoBox.getChildren().addAll(
                new Label("👤 Họ tên: " + currentUser.getFullName()),
                new Label("🎂 Ngày sinh: " + currentUser.getDob()),
                new Label("📱 SĐT: " + currentUser.getPhone()),
                new Label("📧 Email: " + currentUser.getEmail()),
                new Label("🆔 CCCD: " + currentUser.getCccd())
        );

        Button btnSave = new Button("Lưu Thay Đổi");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> {
            if (tempImageFile[0] != null) {
                try {
                    String base64 = auction.utils.ImageUtils.saveImage(tempImageFile[0]);
                    FirebaseConfig.getRef().child("avatars").child(currentUser.getUsername()).setValueAsync(base64);
                    auction.utils.Toast.show("📸 Cập nhật ảnh đại diện thành công!", stage);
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
            String imgData = product.getImagePath();
            if (imgData != null && !imgData.isEmpty() && !imgData.equals("NONE")) {
                byte[] imgBytes = java.util.Base64.getDecoder().decode(imgData);
                imageView.setImage(new Image(new java.io.ByteArrayInputStream(imgBytes)));
            } else {
                imageView.setImage(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
            }
        } catch (Exception e) {
            imageView.setImage(new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
        }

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

        // === CẬP NHẬT TRẠNG THÁI HIỂN THỊ TRÊN THẺ ===
        Label lblStatus = new Label("Trạng thái: " + product.getStatus().getVietnamese());
        if (product.getStatus() == auction.mode.ProductStatus.OPEN) lblStatus.setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
        else if (product.getStatus() == auction.mode.ProductStatus.PAID) lblStatus.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        else if (product.getStatus() == auction.mode.ProductStatus.CANCELED) lblStatus.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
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
        } else if (product.getStatus() == auction.mode.ProductStatus.OPEN) {
            btnDetail.setText("🔥 Tham Gia Đấu Giá");
            btnDetail.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
            btnDetail.setOnAction(e -> showAuctionRoom(product));
        } else {
            btnDetail.setText("Xem Chi Tiết / Kết Thúc");
            btnDetail.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold;");
            btnDetail.setOnAction(e -> showAuctionRoom(product));
        }
        actionBox.getChildren().add(btnDetail);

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

                btnApprove.setOnAction(e -> {
                    admin.approveProducts(product.getProId());
                    auction.utils.Toast.show("✅ Đã duyệt sản phẩm lên sàn!", stage);
                    showMainDashboard();
                });

                btnReject.setOnAction(e -> {
                    admin.rejectProduct(product.getProId());
                    auction.utils.Toast.show("❌ Đã cấm sản phẩm này!", stage);
                    showMainDashboard();
                });

                actionBox.getChildren().addAll(btnApprove, btnReject);
            } else {
                Button btnDelete = new Button("🗑 Xóa"); btnDelete.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-cursor: hand;");
                btnDelete.setOnAction(e -> {
                    admin.deleteProduct(product.getProId());
                    auction.utils.Toast.show("🗑️ Đã xóa sản phẩm thành công!", stage);
                    showMainDashboard();
                });
                actionBox.getChildren().add(btnDelete);
            }
        }

        content.getChildren().addAll(lblName, lblStatus, lblTimeOpen, lblTimeClose, new Separator(), lblStartPrice, lblCurrentPrice, actionBox);
        card.getChildren().addAll(imageView, content);
        return card;
    }

    // =====================================================================
    // GIAO DIỆN PHÒNG ĐẤU GIÁ (AUCTION ROOM) - NÂNG CẤP ĐỒNG BỘ GIỜ VÀ CHỐT ĐƠN
    // =====================================================================
    public void showAuctionRoom(Product product) {
        isInsideRoom = true; // Khóa! Không cho Firebase tự đá văng ra ngoài

        // DỌN SẠCH LUỒNG LẮNG NGHE CŨ NẾU CÓ (Trị dứt điểm bệnh Auto-Bid lặp do Zombie)
        if (activeProductId != null && activeProductListener != null && activeBidsListener != null) {
            auction.repository.FirebaseConfig.getRef().child("products").child(activeProductId).removeEventListener(activeProductListener);
            auction.repository.FirebaseConfig.getRef().child("bids").removeEventListener(activeBidsListener);
        }
        activeProductId = product.getProId();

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

        // LEFT PANEL (Thông tin sản phẩm)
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
            String imgData = product.getImagePath();
            if (imgData != null && !imgData.isEmpty() && !imgData.equals("NONE")) {
                byte[] imgBytes = java.util.Base64.getDecoder().decode(imgData);
                imgView.setImage(new javafx.scene.image.Image(new java.io.ByteArrayInputStream(imgBytes)));
            } else {
                imgView.setImage(new javafx.scene.image.Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
            }
        } catch (Exception e) {
            imgView.setImage(new javafx.scene.image.Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
        }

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


        // RIGHT PANEL (Tương tác Đấu giá & Lịch sử & Biểu đồ)
        VBox rightPanel = new VBox(15);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        rightPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        rightPanel.setPadding(new Insets(20));

        Label lblHistoryTitle = new Label("Lịch sử trả giá & Xu hướng");
        lblHistoryTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        javafx.scene.chart.CategoryAxis xAxis = new javafx.scene.chart.CategoryAxis();
        javafx.scene.chart.NumberAxis yAxis = new javafx.scene.chart.NumberAxis();

        javafx.scene.chart.LineChart<String, Number> priceChart = new javafx.scene.chart.LineChart<>(xAxis, yAxis);
        priceChart.setPrefHeight(200);
        priceChart.setLegendVisible(false);

        javafx.scene.chart.XYChart.Series<String, Number> priceSeries = new javafx.scene.chart.XYChart.Series<>();
        priceChart.getData().add(priceSeries);

        ListView<String> listHistory = new ListView<>();
        VBox.setVgrow(listHistory, Priority.ALWAYS);
        listHistory.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14; -fx-background-insets: 0; -fx-padding: 5;");

        listHistory.getItems().add("Hệ thống: Bắt đầu phiên đấu giá!");
        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");
        java.time.format.DateTimeFormatter chartTimeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");

        java.util.List<auction.model.BidTransaction> existingBids = bidRepo.findByProductId(product.getProId());
        if (existingBids != null) {
            for (auction.model.BidTransaction b : existingBids) {
                User u = userRepo.findById(b.getBidderId());
                String uName = (u != null) ? u.getEmail() : b.getBidderId();
                listHistory.getItems().add(1, "[" + b.getTime().format(timeFormatter) + "] " + uName + " trả: " + String.format("%,.0f VNĐ", b.getAmount()));
                priceSeries.getData().add(new javafx.scene.chart.XYChart.Data<>(b.getTime().format(chartTimeFormatter), b.getAmount()));
            }
        }

        // Nhập giá thủ công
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
            try { txtBidAmount.setText(String.format("%,d", Long.parseLong(rawNumber))); } catch (Exception ex) { txtBidAmount.setText(oldVal); }
        });

        // ĐẤU GIÁ TỰ ĐỘNG CÓ BƯỚC NHẢY
        VBox autoBidBox = new VBox(5);
        autoBidBox.setPadding(new Insets(10, 0, 10, 0));
        CheckBox chkAutoBid = new CheckBox("🤖 Bật tính năng Đấu giá tự động (Ủy thác)");
        chkAutoBid.setStyle("-fx-font-weight: bold; -fx-text-fill: #8e44ad;");

        HBox autoInputsBox = new HBox(10);
        TextField txtMaxAutoBid = new TextField();
        txtMaxAutoBid.setPromptText("Nhập giá TỐI ĐA chấp nhận trả...");
        txtMaxAutoBid.setStyle("-fx-font-size: 14; -fx-background-color: #f8f9fa;");
        txtMaxAutoBid.setDisable(true);
        HBox.setHgrow(txtMaxAutoBid, Priority.ALWAYS);

        TextField txtAutoBidStep = new TextField();
        txtAutoBidStep.setPromptText("Bước nhảy (VNĐ)");
        txtAutoBidStep.setStyle("-fx-font-size: 14; -fx-background-color: #f8f9fa; -fx-pref-width: 150;");
        txtAutoBidStep.setDisable(true);

        autoInputsBox.getChildren().addAll(txtMaxAutoBid, txtAutoBidStep);

        Label lblMessage = new Label();
        lblMessage.setStyle("-fx-font-weight: bold;");
        lblMessage.setWrapText(true);

        chkAutoBid.setOnAction(e -> {
            boolean disableInputs = !chkAutoBid.isSelected();
            txtMaxAutoBid.setDisable(disableInputs);
            txtAutoBidStep.setDisable(disableInputs);
            if (chkAutoBid.isSelected()) {
                lblMessage.setText("🤖 Đã bật ủy thác. Hệ thống sẽ tự trả giá thay bạn!");
            } else {
                lblMessage.setText("Đã tắt Đấu giá tự động.");
            }
        });

        txtMaxAutoBid.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) return;
            String rawNumber = newVal.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtMaxAutoBid.setText(""); return; }
            try { txtMaxAutoBid.setText(String.format("%,d", Long.parseLong(rawNumber))); } catch (Exception ex) { txtMaxAutoBid.setText(oldVal); }
        });
        txtAutoBidStep.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) return;
            String rawNumber = newVal.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) { txtAutoBidStep.setText(""); return; }
            try { txtAutoBidStep.setText(String.format("%,d", Long.parseLong(rawNumber))); } catch (Exception ex) { txtAutoBidStep.setText(oldVal); }
        });

        autoBidBox.getChildren().addAll(chkAutoBid, autoInputsBox);

        Button btnPayNow = new Button("💳 THANH TOÁN ĐƠN HÀNG NGAY");
        btnPayNow.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-padding: 12; -fx-cursor: hand; -fx-background-radius: 5; -fx-pref-width: 400;");
        btnPayNow.setVisible(false); btnPayNow.setManaged(false);

        final Runnable[] refreshPaymentUI = {null};
        refreshPaymentUI[0] = () -> {
            product.updateStatus();

            if (product.getStatus() == auction.mode.ProductStatus.CANCELED) {
                bidInputBox.setVisible(false); bidInputBox.setManaged(false);
                autoBidBox.setVisible(false); autoBidBox.setManaged(false);
                btnBid.setDisable(true); txtBidAmount.setDisable(true);
                btnPayNow.setVisible(false); btnPayNow.setManaged(false);
                lblMessage.setText("❌ Phiên đấu giá đã BỊ HỦY do người thắng không thanh toán trong thời hạn 1 tiếng!");
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
                return;
            }

            if (product.getStatus() == auction.mode.ProductStatus.PAID) {
                bidInputBox.setVisible(false); bidInputBox.setManaged(false);
                autoBidBox.setVisible(false); autoBidBox.setManaged(false);
                btnBid.setDisable(true); txtBidAmount.setDisable(true);
                btnPayNow.setVisible(false); btnPayNow.setManaged(false);
                lblMessage.setText("✅ Giao dịch hoàn tất! Tài sản đã được thanh toán đầy đủ.");
                lblMessage.setStyle("-fx-text-fill: #27ae60;");
                return;
            }

            if (product.getStatus() == auction.mode.ProductStatus.CLOSED) {
                bidInputBox.setVisible(false); bidInputBox.setManaged(false);
                autoBidBox.setVisible(false); autoBidBox.setManaged(false);
                btnBid.setDisable(true); txtBidAmount.setDisable(true);

                auction.model.BidTransaction highestBid = bidRepo.findLatestByProductId(product.getProId());
                if (highestBid != null) {
                    if (currentUser != null && currentUser.getUserId().equals(highestBid.getBidderId())) {
                        lblMessage.setText("⚠️ Bạn đã thắng cuộc! Bạn có đúng 1 TIẾNG để thanh toán, nếu không kết quả sẽ bị hủy.");
                        lblMessage.setStyle("-fx-text-fill: #e67e22;");
                        btnPayNow.setVisible(true); btnPayNow.setManaged(true);
                    } else if (currentUser != null && currentUser.getUserId().equals(product.getSellerId())) {
                        lblMessage.setText("⏳ Đang chờ người mua nạp tiền thanh toán (Hạn chót: 1 tiếng).");
                        lblMessage.setStyle("-fx-text-fill: #f39c12;");
                    } else {
                        lblMessage.setText("🏁 Phiên đã khép lại. Chờ người thắng thanh toán.");
                        lblMessage.setStyle("-fx-text-fill: #7f8c8d;");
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
                        product.setStatus(auction.mode.ProductStatus.PAID);
                        auction.repository.ProductRepository.saveProduct(product);

                        auction.utils.Toast.show("💳 Thanh toán đơn hàng thành công!", stage);

                        String msgToSeller = "TIỀN VỀ VÍ: Khách hàng " + winner.getFullName() + " đã thanh toán đơn hàng " + product.getProName() + ". Số tiền đã được cộng vào ví của bạn!";
                        String msgToBuyer = "HÓA ĐƠN: Bạn đã thanh toán thành công cho sản phẩm " + product.getProName() + ". Cảm ơn bạn!";

                        auction.service.NotificationService.sendNotification(new auction.model.Notification(seller.getUserId(), product.getProId(), "SELLER_ACTION", msgToSeller));
                        auction.service.NotificationService.sendNotification(new auction.model.Notification(winner.getUserId(), product.getProId(), "BUYER_ACTION", msgToBuyer));

                        currentUser = userRepo.findById(currentUser.getUserId());
                        refreshPaymentUI[0].run();
                    } else {
                        showAlert("Thất bại", "Ví của bạn chỉ còn: " + String.format("%,.0f", winner.getBalance()) + " VNĐ. Không đủ thanh toán! Hãy ra trang chủ -> Bấm 'Ví Điện Tử' để nạp thêm tiền.");
                    }
                }
            }
        });

        // KHÓA NGƯỜI BÁN KHÔNG CHO ĐẤU GIÁ VÀ AUTO-BID
        if (currentUser instanceof auction.model.Admin) {
            btnBid.setDisable(true); txtBidAmount.setDisable(true);
            chkAutoBid.setDisable(true); txtMaxAutoBid.setDisable(true); txtAutoBidStep.setDisable(true);
            lblMessage.setText("⚠️ Quản trị viên không được phép tham gia đấu giá!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c;");
        } else if (product.getSellerId() != null && product.getSellerId().equals(currentUser.getUserId())) {
            btnBid.setDisable(true); txtBidAmount.setDisable(true);
            chkAutoBid.setDisable(true); txtMaxAutoBid.setDisable(true); txtAutoBidStep.setDisable(true);
            lblMessage.setText("⚠️ Bạn không thể tự đấu giá sản phẩm của chính mình!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c;");
        }

        bidInputBox.getChildren().addAll(txtBidAmount, btnBid);
        rightPanel.getChildren().addAll(lblHistoryTitle, priceChart, listHistory, bidInputBox, autoBidBox, btnPayNow, lblMessage);

        HBox mainContent = new HBox(20);
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        roomLayout.setCenter(mainContent);

        refreshPaymentUI[0].run();

        // -------------------------------------------------------------
        // LOGIC TIMER ĐỒNG HỒ & ANTI-SNIPING (ĐỢI 2.5 GIÂY ĐỂ ĐỒNG BỘ)
        // -------------------------------------------------------------
        final boolean[] isFinished = {false};
        final boolean[] isChecking = {false}; // Biến cờ kiểm tra Firebase

        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                java.time.Duration duration = java.time.Duration.between(java.time.LocalDateTime.now(), product.getEndTime());

                if (duration.isNegative() || duration.isZero()) {

                    if (isChecking[0]) return; // Đang chờ mạng Firebase đồng bộ, không xử lý gì thêm
                    isChecking[0] = true;

                    lblCountdown.setText("⏳ Đang đồng bộ kết quả...");
                    btnBid.setDisable(true); txtBidAmount.setDisable(true);

                    // CHỜ 2.5 GIÂY ĐỂ NHẬN GIỜ GIA HẠN CỦA NGƯỜI MUA PHÚT CHÓT TỪ FIREBASE
                    javafx.animation.PauseTransition waitSync = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2.5));
                    waitSync.setOnFinished(e -> {
                        // Nếu sau 2.5s mà Firebase đẩy giờ mới về -> Hồi sinh đấu tiếp!
                        if (java.time.LocalDateTime.now().isBefore(product.getEndTime())) {
                            isChecking[0] = false;
                            if (!(currentUser instanceof auction.model.Admin) && (product.getSellerId() == null || !product.getSellerId().equals(currentUser.getUserId()))) {
                                btnBid.setDisable(false); txtBidAmount.setDisable(false);
                            }
                            return;
                        }

                        // Nếu thật sự cạn giờ -> CHỐT ĐƠN 1 LẦN DUY NHẤT
                        this.stop();
                        lblCountdown.setText("ĐÃ KẾT THÚC");
                        if (!isFinished[0] && product.getStatus() == auction.mode.ProductStatus.OPEN) {
                            isFinished[0] = true;

                            // Dùng SingleValueEvent bắt Firebase khóa trạng thái. Máy nào chạy đến đây thì Firebase chốt cho máy đó.
                            auction.repository.FirebaseConfig.getRef().child("products").child(product.getProId()).child("status")
                                    .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                        @Override
                                        public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                                            if ("OPEN".equals(snapshot.getValue(String.class))) {
                                                // 1. Chốt trạng thái trên Firebase ngay lập tức
                                                auction.repository.FirebaseConfig.getRef().child("products").child(product.getProId()).child("status").setValueAsync("CLOSED");

                                                // 2. Quét giá trực tiếp từ mây, tuyên bố người thắng minh bạch
                                                auction.repository.FirebaseConfig.getRef().child("bids").orderByChild("productId").equalTo(product.getProId())
                                                        .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                                                            @Override
                                                            public void onDataChange(com.google.firebase.database.DataSnapshot bidSnapshot) {
                                                                auction.model.BidTransaction highestBid = null;
                                                                java.util.Set<String> participantIds = new java.util.HashSet<>();

                                                                for (com.google.firebase.database.DataSnapshot snap : bidSnapshot.getChildren()) {
                                                                    String bId = snap.child("bidderId").getValue(String.class);
                                                                    Double amt = snap.child("amount").getValue(Double.class);
                                                                    String tStr = snap.child("time").getValue(String.class);

                                                                    if (bId != null && amt != null) {
                                                                        participantIds.add(bId); // Ghi danh tất cả người đã đặt giá
                                                                        if (highestBid == null || amt > highestBid.getAmount()) {
                                                                            java.time.LocalDateTime bidTime = (tStr != null) ? java.time.LocalDateTime.parse(tStr) : java.time.LocalDateTime.now();
                                                                            highestBid = new auction.model.BidTransaction(product.getProId(), bId, amt, bidTime);
                                                                        }
                                                                    }
                                                                }

                                                                if (highestBid != null) {
                                                                    final auction.model.BidTransaction finalWinner = highestBid;
                                                                    User u = userRepo.findById(finalWinner.getBidderId());
                                                                    String winnerName = (u != null) ? u.getEmail() : finalWinner.getBidderId();

                                                                    // 1. BẮN VÀO CHUÔNG CHO NGƯỜI MUA (Tab Giao dịch)
                                                                    com.google.firebase.database.DatabaseReference refBuyer = auction.repository.FirebaseConfig.getRef().child("notifications").push();
                                                                    auction.model.Notification notiBuyer = new auction.model.Notification(finalWinner.getBidderId(), product.getProId(), "BUYER_ACTION", "🎉 CHÚC MỪNG: Bạn đã thắng đấu giá [" + product.getProName() + "] với giá " + String.format("%,.0f VNĐ", finalWinner.getAmount()) + ". Vui lòng thanh toán ngay!");
                                                                    notiBuyer.setNotificationId(refBuyer.getKey());
                                                                    notiBuyer.setTimestamp(System.currentTimeMillis());
                                                                    notiBuyer.setRead(false);
                                                                    refBuyer.setValueAsync(notiBuyer);

                                                                    // 2. BẮN VÀO CHUÔNG CHO NGƯỜI BÁN (Tab Giao dịch)
                                                                    com.google.firebase.database.DatabaseReference refSeller = auction.repository.FirebaseConfig.getRef().child("notifications").push();
                                                                    auction.model.Notification notiSeller = new auction.model.Notification(product.getSellerId(), product.getProId(), "SELLER_ACTION", "🛎️ BÁN THÀNH CÔNG: [" + product.getProName() + "]. Khách " + winnerName + " (ID: " + finalWinner.getBidderId() + ") đã chốt với giá " + String.format("%,.0f VNĐ", finalWinner.getAmount()) + ". Chờ khách thanh toán.");
                                                                    notiSeller.setNotificationId(refSeller.getKey());
                                                                    notiSeller.setTimestamp(System.currentTimeMillis());
                                                                    notiSeller.setRead(false);
                                                                    refSeller.setValueAsync(notiSeller);

                                                                    // 3. BẮN VÀO CHUÔNG HỆ THỐNG (Tab Hoạt động)
                                                                    for (String pId : participantIds) {
                                                                        com.google.firebase.database.DatabaseReference refGroup = auction.repository.FirebaseConfig.getRef().child("notifications").push();
                                                                        auction.model.Notification notiGroup = new auction.model.Notification(pId, product.getProId(), "GROUP_UPDATE", "📢 KẾT QUẢ ĐẤU GIÁ: [" + product.getProName() + "] đã thuộc về " + winnerName + " với mức giá chốt: " + String.format("%,.0f VNĐ", finalWinner.getAmount()));
                                                                        notiGroup.setNotificationId(refGroup.getKey());
                                                                        notiGroup.setTimestamp(System.currentTimeMillis());
                                                                        notiGroup.setRead(false);
                                                                        refGroup.setValueAsync(notiGroup);
                                                                    }
                                                                } else {
                                                                    // Báo lỗi cho người bán nếu bị ế
                                                                    com.google.firebase.database.DatabaseReference refFail = auction.repository.FirebaseConfig.getRef().child("notifications").push();
                                                                    auction.model.Notification notiFail = new auction.model.Notification(product.getSellerId(), product.getProId(), "SELLER_ACTION", "❌ Giao dịch thất bại: Không có ai trả giá cho [" + product.getProName() + "]");
                                                                    notiFail.setNotificationId(refFail.getKey());
                                                                    notiFail.setTimestamp(System.currentTimeMillis());
                                                                    notiFail.setRead(false);
                                                                    refFail.setValueAsync(notiFail);
                                                                }

                                                                // Cập nhật lại giao diện
                                                                javafx.application.Platform.runLater(() -> {
                                                                    if (refreshPaymentUI[0] != null) refreshPaymentUI[0].run();
                                                                });
                                                            }

                                                            @Override
                                                            public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                                                        }); // Đóng lệnh addListener quét giá
                                            } // Đóng lệnh if ("OPEN")
                                        } // Đóng hàm onDataChange của status

                                        @Override
                                        public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                                    }); // Đóng lệnh addListener quét status
                        } // Đóng lambda event -> {
                    }); // Đóng lệnh waitSync.setOnFinished
                    waitSync.play();
                } else {
                    lblCountdown.setText(String.format("⏱ Còn lại: %02d:%02d:%02d", duration.toHours(), duration.toMinutesPart(), duration.toSecondsPart()));
                }
            }
        };
        timer.start();

        // =====================================================================
        // TRUYỀN TIN ĐA MÁY TÍNH (REALTIME) & CHỐNG SPAM AUTO-BID
        // =====================================================================

        activeProductListener = new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                try {
                    String endTimeStr = snapshot.child("endTime").getValue(String.class);
                    String statusStr = snapshot.child("status").getValue(String.class);

                    if (endTimeStr != null && statusStr != null) {
                        Platform.runLater(() -> {
                            java.time.LocalDateTime newEndTime = java.time.LocalDateTime.parse(endTimeStr);
                            product.setEndTime(newEndTime);
                            product.setStatus(auction.mode.ProductStatus.valueOf(statusStr));

                            if (product.getStatus() == auction.mode.ProductStatus.CLOSED) {
                                timer.stop();
                                lblCountdown.setText("ĐÃ KẾT THÚC");
                                btnBid.setDisable(true); txtBidAmount.setDisable(true);
                            }

                            // HỒI SINH ĐỒNG HỒ NẾU ĐƯỢC CỘNG GIỜ
                            if (java.time.LocalDateTime.now().isBefore(newEndTime)) {
                                isFinished[0] = false;

                                if (!(currentUser instanceof auction.model.Admin) && (product.getSellerId() == null || !product.getSellerId().equals(currentUser.getUserId()))) {
                                    btnBid.setDisable(false);
                                    txtBidAmount.setDisable(false);
                                }
                                timer.start();
                            }

                            refreshPaymentUI[0].run();
                        });
                    }
                } catch (Exception ex) {
                    System.out.println("Lỗi Parse thời gian: " + ex.getMessage());
                }
            }
            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {}
        };
        FirebaseConfig.getRef().child("products").child(product.getProId()).addValueEventListener(activeProductListener);


        // BỘ NHỚ LƯU GIÁ ĐỂ CHECK CHỐNG SPAM (Khắc phục lỗi Auto-bid nhảy loạn xạ)
        final Double[] lastProcessedBidAmount = {-1.0};
        final javafx.animation.PauseTransition autoBidDelay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2.0));

        activeBidsListener = new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot dataSnapshot) {
                java.util.List<auction.model.BidTransaction> productBids = new java.util.ArrayList<>();
                for (com.google.firebase.database.DataSnapshot snap : dataSnapshot.getChildren()) {
                    try {
                        String pId = snap.child("productId").getValue(String.class);
                        if (product.getProId().equals(pId)) {
                            String bId = snap.child("bidderId").getValue(String.class);
                            Double amt = snap.child("amount").getValue(Double.class);
                            String tStr = snap.child("time").getValue(String.class);
                            productBids.add(new auction.model.BidTransaction(pId, bId, amt, java.time.LocalDateTime.parse(tStr)));
                        }
                    } catch (Exception ex) {}
                }

                if (productBids.isEmpty()) return;

                // 1. Sắp xếp theo THỜI GIAN để vẽ biểu đồ và hiển thị lịch sử từ mới đến cũ
                productBids.sort(java.util.Comparator.comparing(auction.model.BidTransaction::getTime));

                // 2. [FIX LỖI CHÍ MẠNG]: TÌM MỨC GIÁ CAO NHẤT THỰC SỰ CHỨ KHÔNG LẤY THỜI GIAN
                // [ĐOẠN CODE MỚI CẦN DÁN VÀO]
                auction.model.BidTransaction tempHighestBid = productBids.get(0);
                for (auction.model.BidTransaction b : productBids) {
                    if (b.getAmount() > tempHighestBid.getAmount()) {
                        tempHighestBid = b;
                    }
                }

                // Chốt hạ biến final ở đây để không bị lỗi đỏ trong Platform.runLater
                final auction.model.BidTransaction highestBid = tempHighestBid;

                Platform.runLater(() -> {
                    // CHỐT CHẶN: Chỉ cập nhật UI và Auto-Bid nếu MỨC GIÁ CAO NHẤT lớn hơn giá cũ đã lưu
                    if (highestBid.getAmount() > lastProcessedBidAmount[0]) {
                        lastProcessedBidAmount[0] = highestBid.getAmount(); // Lưu lại giá đỉnh mới

                        // Cập nhật giá lên nhãn
                        product.setCurrentPrice(highestBid.getAmount());
                        lblCurrentPrice.setText("Giá hiện tại: " + String.format("%,.0f VNĐ", highestBid.getAmount()));

                        // Vẽ lại lịch sử và biểu đồ
                        listHistory.getItems().clear();
                        listHistory.getItems().add("Hệ thống: Bắt đầu phiên đấu giá!");
                        priceSeries.getData().clear();

                        for (auction.model.BidTransaction b : productBids) {
                            User u = userRepo.findById(b.getBidderId());
                            String uName = (u != null) ? u.getEmail() : b.getBidderId();
                            listHistory.getItems().add(1, "[" + b.getTime().format(timeFormatter) + "] " + uName + " trả: " + String.format("%,.0f VNĐ", b.getAmount()));
                            priceSeries.getData().add(new javafx.scene.chart.XYChart.Data<>(b.getTime().format(chartTimeFormatter), b.getAmount()));
                        }

                        // XỬ LÝ NÃO BỘ AUTO-BID DỰA TRÊN GIÁ ĐỈNH (highestBid)
                        if (product.getStatus() == auction.mode.ProductStatus.OPEN) {
                            if (currentUser != null && !highestBid.getBidderId().equals(currentUser.getUserId())) {
                                lblMessage.setText("⚠️ Có người vừa đẩy giá lên cao hơn!");
                                lblMessage.setStyle("-fx-text-fill: #e67e22;");

                                if (chkAutoBid.isSelected()) {
                                    autoBidDelay.setOnFinished(event -> {
                                        double maxBid = 0; double step = 50000;
                                        try { maxBid = Double.parseDouble(txtMaxAutoBid.getText().replaceAll(",", "").trim()); } catch (Exception ignore) {}
                                        try { step = Double.parseDouble(txtAutoBidStep.getText().replaceAll(",", "").trim()); } catch (Exception ignore) {}

                                        // Auto-bid bây giờ sẽ lấy chuẩn giá đỉnh để cộng dồn
                                        double currentPrice = highestBid.getAmount();
                                        double nextBid = currentPrice + step;

                                        if (nextBid <= maxBid) {
                                            txtBidAmount.setText(String.format("%,.0f", nextBid));
                                            btnBid.fire();
                                        } else {
                                            chkAutoBid.setSelected(false);
                                            txtMaxAutoBid.setDisable(true);
                                            txtAutoBidStep.setDisable(true);
                                            lblMessage.setText("❌ Bạn đã mất TOP! Đấu giá tự động dừng do vượt ngân sách tối đa.");
                                            lblMessage.setStyle("-fx-text-fill: #c0392b;");
                                        }
                                    });
                                    autoBidDelay.playFromStart(); // Reset lại bộ đếm 2s
                                }
                            } else if (currentUser != null && highestBid.getBidderId().equals(currentUser.getUserId())) {
                                lblMessage.setText("✅ Bạn đang giữ mức giá cao nhất!");
                                lblMessage.setStyle("-fx-text-fill: #27ae60;");
                            }
                        } else {
                            lblMessage.setText(""); // Xóa sạch dòng cảnh báo rác khi phòng đã kết thúc
                        }
                    } // Đóng lệnh kiểm tra giá lớn hơn
                }); // Đóng Platform.runLater
            } // Đóng hàm onDataChange

            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError databaseError) {}
        };
        FirebaseConfig.getRef().child("bids").addValueEventListener(activeBidsListener);

        btnBack.setOnAction(e -> {
            isInsideRoom = false; // Mở khóa cờ khi người dùng tự muốn thoát ra
            timer.stop();
            // CHÍNH THỨC NGẮT KẾT NỐI ZOMBIE LISTENER KHI THOÁT KHỎI PHÒNG
            if (activeProductId != null) {
                FirebaseConfig.getRef().child("products").child(activeProductId).removeEventListener(activeProductListener);
                FirebaseConfig.getRef().child("bids").removeEventListener(activeBidsListener);
                activeProductId = null;
            }
            showMainDashboard();
        });

        btnBid.setOnAction(e -> {
            lblMessage.setText("");
            try {
                if (currentUser == null) { lblMessage.setText("❌ Phiên đăng nhập đã hết!"); lblMessage.setStyle("-fx-text-fill: #c0392b;"); return; }
                if (txtBidAmount.getText().isEmpty()) { lblMessage.setText("❌ Vui lòng nhập số tiền!"); lblMessage.setStyle("-fx-text-fill: #c0392b;"); return; }

                double amount = Double.parseDouble(txtBidAmount.getText().replaceAll(",", "").trim());

                // THUẬT TOÁN KỊCH TÍNH (ANTI-SNIPING): NẾU ĐẤU GIÁ DƯỚI 60 GIÂY CUỐI -> CỘNG THÊM 1 PHÚT
                java.time.LocalDateTime now = java.time.LocalDateTime.now();
                long secondsLeft = java.time.Duration.between(now, product.getEndTime()).getSeconds();
                if (secondsLeft >= 0 && secondsLeft <= 60) {
                    product.setEndTime(now.plusSeconds(60));
                    auction.utils.Toast.show("🔥 Kịch tính! Thời gian được gia hạn thêm 1 phút!", stage);

                    // Cập nhật giờ mới lên thẳng Firebase để các máy khác bắt được ngay lập tức
                    auction.repository.FirebaseConfig.getRef().child("products").child(product.getProId()).child("endTime").setValueAsync(product.getEndTime().toString());
                }

                auction.dto.BidRequest request = new auction.dto.BidRequest();
                request.setProductId(product.getProId()); request.setBidderId(currentUser.getUserId()); request.setAmount(amount);

                auction.dto.ApiResponse<auction.dto.BidResult> response = AuctionApp.auctionController.placeBid(request);

                if ("success".equals(response.getStatus())) {
                    lblMessage.setText("🎉 Đặt giá thành công!");
                    lblMessage.setStyle("-fx-text-fill: #27ae60;");
                    txtBidAmount.clear();
                    auction.utils.Toast.show("💸 Đặt giá thành công!", stage);

                    product.setCurrentPrice(amount);
                    try {
                        java.util.List<auction.model.Product> list = auction.repository.ProductRepository.readAllProducts();
                        for (auction.model.Product p : list) {
                            if (p.getProId().equals(product.getProId())) {
                                p.setCurrentPrice(amount);
                                p.setEndTime(product.getEndTime());
                                break;
                            }
                        }
                        auction.repository.ProductRepository.writeAllProducts(list);
                    } catch (Exception ex) {}
                }
            } catch (NumberFormatException ex) { lblMessage.setText("❌ Giá không hợp lệ!"); lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.BidTooLowException ex) { lblMessage.setText("❌ Phải cao hơn " + String.format("%,.0f", ex.getCurrentPrice())); lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.StaleBidException ex) { lblMessage.setText("⚠️ Giá hiện tại đã lên " + String.format("%,.0f", ex.getActualPrice())); lblMessage.setStyle("-fx-text-fill: #e67e22;");
            } catch (Exception ex) { lblMessage.setText("❌ " + ex.getMessage()); lblMessage.setStyle("-fx-text-fill: #c0392b;"); }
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

        // Mở khóa cờ khi thoát khỏi ví (nếu ông có dùng cờ isInsideRoom ở Dashboard)
        btnBack.setOnAction(e -> {
            // Nếu ông có biến isInsideRoom thì để, không thì bỏ dòng dưới cũng được
            // isInsideRoom = false;
            showMainDashboard();
        });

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

        com.google.firebase.database.ValueEventListener walletSyncListener = new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                // ĐỌC THẲNG SỐ TIỀN TRÊN MÂY, KHÔNG ĐỌC FILE CỤ CỤC BỘ BỊ CHẬM NỮA!
                Double firebaseBalance = snapshot.child("balance").getValue(Double.class);

                Platform.runLater(() -> {
                    if (firebaseBalance != null && currentUser != null) {
                        // Cập nhật số dư chuẩn vào RAM hiện tại
                        currentUser.setBalance(firebaseBalance);
                        lblBalance.setText(String.format("%,.0f VNĐ", currentUser.getBalance()));

                        // Vẽ lại nhật ký giao dịch mới nhất
                        lvHistory.getItems().clear();
                        for(auction.model.Transaction t : walletService.getHistory(currentUser.getUserId())) {
                            String symbol = (t.getType().equals("NẠP TIỀN") || t.getType().equals("NHẬN TIỀN")) ? "+" : "-";
                            lvHistory.getItems().add(String.format("[%s] %s: %s%,.0f VNĐ -> %s",
                                    t.getTime().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                                    t.getType(), symbol, Math.abs(t.getAmount()), t.getNote()));
                        }
                    }
                });
            }
            @Override
            public void onCancelled(com.google.firebase.database.DatabaseError error) {}
        };
        FirebaseConfig.getRef().child("users").child(currentUser.getUserId()).addValueEventListener(walletSyncListener);

        btnBack.setOnAction(e -> {
            FirebaseConfig.getRef().child("users").child(currentUser.getUserId()).removeEventListener(walletSyncListener);
            showMainDashboard();
        });

        // ============================================================
        // FIX LỖI CHỖ NÀY: NÚT NẠP TIỀN
        // ============================================================
        btnDeposit.setOnAction(e -> {
            try {
                double amt = Double.parseDouble(txtAmount.getText().replaceAll(",", ""));
                if (walletService.deposit(currentUser, amt)) {

                    // [ĐOẠN CODE CHÈN THÊM] - ÉP FIREBASE LƯU SỐ DƯ MỚI NGAY LẬP TỨC!
                    auction.repository.FirebaseConfig.getRef().child("users")
                            .child(currentUser.getUserId())
                            .child("balance")
                            .setValueAsync(currentUser.getBalance());
                    userRepo.loadUsers(); // Load lại RAM cho chắc cốp

                    lblBalance.setText(String.format("%,.0f VNĐ", currentUser.getBalance()));
                    updateHistory.run(); txtAmount.clear();
                    auction.utils.Toast.show("💵 Đã nạp " + String.format("%,.0f", amt) + " VNĐ vào ví!", stage);
                }
            } catch (Exception ex) { showAlert("Lỗi", "Mức nhập không hợp lệ!"); }
        });

        // ============================================================
        // FIX LỖI CHỖ NÀY: NÚT RÚT TIỀN
        // ============================================================
        btnWithdraw.setOnAction(e -> {
            try {
                double amt = Double.parseDouble(txtAmount.getText().replaceAll(",", ""));
                if (walletService.withdraw(currentUser, amt)) {

                    // [ĐOẠN CODE CHÈN THÊM] - ÉP FIREBASE LƯU SỐ DƯ MỚI NGAY LẬP TỨC!
                    auction.repository.FirebaseConfig.getRef().child("users")
                            .child(currentUser.getUserId())
                            .child("balance")
                            .setValueAsync(currentUser.getBalance());
                    userRepo.loadUsers(); // Load lại RAM

                    lblBalance.setText(String.format("%,.0f VNĐ", currentUser.getBalance()));
                    updateHistory.run(); txtAmount.clear();
                    auction.utils.Toast.show("💸 Đã lập lệnh rút " + String.format("%,.0f", amt) + " VNĐ thành công!", stage);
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
            if (txtUser.getText().isEmpty() || txtPass.getText().isEmpty()) {
                showAlert("Lỗi", "Vui lòng điền đầy đủ thông tin!");
                return;
            }
            if (!txtPass.getText().equals(txtConfirm.getText())) {
                showAlert("Lỗi", "Mật khẩu xác thực không khớp!");
                return;
            }
            boolean exists = userRepo.getAllUsers().stream().anyMatch(u ->
                    u.getUsername().equals(txtUser.getText()) || u.getCccd().equals(txtCccd.getText())
            );
            if (exists) {
                showAlert("Lỗi", "Tên đăng nhập hoặc CCCD đã tồn tại!");
                return;
            }

            User newUser = new User(txtUser.getText(), txtName.getText(), txtDob.getText(), txtCccd.getText(), txtSdt.getText(), txtMail.getText(), txtPass.getText());
            userRepo.addUser(newUser);

            auction.utils.Toast.show("🎉 Đăng ký thành công! Mời đăng nhập.", stage);
            showLogin();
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
            boolean success = false;
            for (User u : userRepo.getAllUsers()) {
                if (u.getCccd().equals(txtCccd.getText()) && (u.getPhone().equals(txtVerify.getText()) || u.getEmail().equals(txtVerify.getText()))) {
                    u.setPassword(newPass.getText());
                    userRepo.addUser(u);
                    success = true;
                    break;
                }
            }
            if (success) {
                auction.utils.Toast.show("🔓 Lấy lại mật khẩu thành công!", stage);
                showLogin();
            } else {
                showAlert("Lỗi", "Thông tin CCCD hoặc SĐT/Email không chính xác!");
                vbNewPass.setVisible(false); btnCheck.setDisable(false);
            }
        });

        form.getChildren().addAll(lblTitle, createInputGroup("Nhập số CCCD:", txtCccd), createInputGroup("Nhập Email/SĐT để xác thực:", txtVerify), btnCheck, vbNewPass, btnBack);
        StackPane root = createRoot(); root.getChildren().add(form); switchView(root);
    }
    // =====================================================================
    // DIALOG THÊM / SỬA SẢN PHẨM MỚI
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

        final File[] selectedImage = {null};

        btnChooseImage.setOnAction(e -> {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            java.io.File selectedFile = fileChooser.showOpenDialog(dialogStage);
            if (selectedFile != null) {
                selectedImage[0] = selectedFile;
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

                if (isEditMode) {
                    targetProduct.setProName(txtName.getText().trim());
                    targetProduct.setProType(txtType.getText().trim());
                    targetProduct.setDescription(txtDesc.getText().trim());
                    targetProduct.setStartPrice(price);
                    targetProduct.setCurrentPrice(price);
                    targetProduct.setStartTime(start);
                    targetProduct.setEndTime(end);

                    if (selectedImage[0] != null) {
                        String imgBase64 = auction.utils.ImageUtils.saveImage(selectedImage[0]);
                        targetProduct.setImagePath(imgBase64);
                    }

                    auction.repository.ProductRepository.saveProduct(targetProduct);
                    auction.utils.Toast.show("📝 Đã cập nhật sản phẩm thành công lên hệ thống!", stage);
                } else {
                    productService.createProduct(txtName.getText().trim(), txtType.getText().trim(), txtDesc.getText().trim(), price, start, end, selectedImage[0], currentUser.getUserId());
                    auction.utils.Toast.show("🎉 Đăng sản phẩm thành công! Chờ Admin duyệt.", stage);
                }

                dialogStage.close();
                showMainDashboard();
            } catch (Exception ex) { lblPriceError.setText("Lỗi: " + ex.getMessage()); }
        });

        vbox.getChildren().addAll(lblTitle, createInputGroup("Tên sản phẩm:", txtName), createInputGroup("Loại sản phẩm:", txtType), createInputGroup("Mô tả:", txtDesc), createInputGroup("Giá khởi điểm (VND):", txtStartPrice), lblPriceError, lblStartInfo, startDateTimeBox, createInputGroup("Thời lượng đấu giá (Phút):", txtDurationMinutes), lblDurationError, imageBox, btnSave);

        ScrollPane scrollPane = new ScrollPane(vbox); scrollPane.setFitToWidth(true); scrollPane.setStyle("-fx-background: white;");
        Scene scene = new Scene(scrollPane, 500, 650);
        dialogStage.setScene(scene); dialogStage.show();
    }



    // =====================================================================
    // HÀM TẠO POPUP CHUÔNG THÔNG BÁO THEO TAB
    // =====================================================================
    private void showNotificationPopup(String currentUserId) {
        if (currentUserId == null || currentUserId.isEmpty()) return;


        javafx.scene.control.ListView<auction.model.Notification> listGiaoDich = new javafx.scene.control.ListView<>();
        javafx.scene.control.ListView<auction.model.Notification> listHoatDong = new javafx.scene.control.ListView<>();


        // [FIX]: Tăng kích thước font chữ cho dễ nhìn khi bảng phóng to
        listGiaoDich.setStyle("-fx-font-size: 15px;");
        listHoatDong.setStyle("-fx-font-size: 15px;");


        javafx.util.Callback<javafx.scene.control.ListView<auction.model.Notification>, javafx.scene.control.ListCell<auction.model.Notification>> cellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(auction.model.Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    // Hiển thị chi tiết Ngày/Tháng/Năm và Giờ
                    String timeStr = "";
                    if (item.getTimestamp() > 0) {
                        java.time.LocalDateTime time = java.time.Instant.ofEpochMilli(item.getTimestamp())
                                .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
                        timeStr = "[" + time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")) + "] ";
                    }


                    // TÍNH NĂNG TỐI GIẢN: Chưa đọc thì có 🔴, đọc rồi thì chuỗi rỗng (mất chấm)
                    String prefix = item.isRead() ? "" : "🔴 ";
                    setText(prefix + timeStr + item.getMessage());


                    // Xóa bỏ đoạn in đậm và nền xám. Giữ 1 kiểu giao diện sạch sẽ cho tất cả!
                    setStyle("-fx-padding: 12px; -fx-background-color: transparent;");
                }
            }
        };
        listGiaoDich.setCellFactory(cellFactory);
        listHoatDong.setCellFactory(cellFactory);


// =================================================================================
        // 1. CHẶN BẮT CLICK CHUỘT: BẮN LỆNH CẬP NHẬT TRỰC TIẾP LÊN FIREBASE CHO CHẮC CỐP
        // =================================================================================
        listGiaoDich.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isRead() && newVal.getNotificationId() != null) {
                // Thay vì gọi Service cũ, ta ép Firebase đổi trạng thái isRead thành true luôn
                auction.repository.FirebaseConfig.getRef().child("notifications")
                        .child(newVal.getNotificationId())
                        .child("isRead").setValueAsync(true);
            }
        });


        listHoatDong.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isRead() && newVal.getNotificationId() != null) {
                auction.repository.FirebaseConfig.getRef().child("notifications")
                        .child(newVal.getNotificationId())
                        .child("isRead").setValueAsync(true);
            }
        });


        // =================================================================================
        // 2. LOAD THÔNG BÁO TỪ FIREBASE VÀ FIX LỖI "MẤT TRÍ NHỚ" ID
        // =================================================================================
        auction.repository.FirebaseConfig.getRef().child("notifications")
                .orderByChild("targetUserId").equalTo(currentUserId)
                .addValueEventListener(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                        java.util.List<auction.model.Notification> allNotis = new java.util.ArrayList<>();
                        for (com.google.firebase.database.DataSnapshot data : snapshot.getChildren()) {
                            auction.model.Notification n = data.getValue(auction.model.Notification.class);
                            if (n != null) {
                                // [TỬ HUYỆT Ở ĐÂY]: Phải ép nó lấy cái Key của Firebase lưu làm ID!
                                // Có dòng này thì lúc click chuột ở trên nó mới biết là đang bấm vào tin nhắn nào.
                                n.setNotificationId(data.getKey());
                                allNotis.add(n);
                            }
                        }


                        allNotis.sort((n1, n2) -> Long.compare(n2.getTimestamp(), n1.getTimestamp()));


                        Platform.runLater(() -> {
                            listGiaoDich.getItems().clear();
                            listHoatDong.getItems().clear();
                            for (auction.model.Notification n : allNotis) {
                                if ("BUYER_ACTION".equals(n.getType()) || "SELLER_ACTION".equals(n.getType())) {
                                    listGiaoDich.getItems().add(n);
                                } else {
                                    listHoatDong.getItems().add(n);
                                }
                            }
                        });
                    }
                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {}
                });


        javafx.scene.control.Tab tab1 = new javafx.scene.control.Tab("Giao dịch", listGiaoDich);
        javafx.scene.control.Tab tab2 = new javafx.scene.control.Tab("Hoạt động", listHoatDong);
        tab1.setClosable(false); tab2.setClosable(false);


        javafx.scene.control.TabPane tabPane = new javafx.scene.control.TabPane(tab1, tab2);


        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Trung tâm thông báo");
        alert.setHeaderText(null);
        alert.getDialogPane().setContent(tabPane);


        // [FIX]: Đo kích thước màn hình máy tính và ép bảng to bằng 70%
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double targetWidth = screenBounds.getWidth() * 0.7;
        double targetHeight = screenBounds.getHeight() * 0.7;
        alert.getDialogPane().setPrefSize(targetWidth, targetHeight);


        alert.showAndWait();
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
                auction.utils.Toast.show(u.isActive() ? "🔓 Mở khóa thành công!" : "🔒 Khóa thành công!", stage);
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