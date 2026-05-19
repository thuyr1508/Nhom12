package auction.view;

import auction.controller.UserController;
import auction.model.User;
import javafx.application.Application;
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

public class AuctionApp extends Application {

    // =====================================================================
    // GLOBAL STATE - QUẢN LÝ TRẠNG THÁI TẬP TRUNG
    // =====================================================================

    //  Quản lý phiên đăng nhập
    public static User currentUser;

    // Khởi tạo Repository (Tầng lưu trữ) - Chỉ khởi tạo 1 lần
    public static final UserRepository userRepo = new UserRepository();
    public static final ProductRepository productRepo = new ProductRepository();
    public static final BidRepository bidRepo = new InMemoryBidRepository();
    public static final NotificationRepository notificationRepo = new InMemoryNotificationRepository();
    public static final NotificationService notificationService = new NotificationService(notificationRepo);

    // Khởi tạo Service (Tầng nghiệp vụ) - Chỉ khởi tạo 1 lần
    public static final RealtimeService realtimeService = new RealtimeService();
    public static final AuctionEventPublisher eventPublisher = new AuctionEventPublisher();
    public static final ProductService productService = new ProductService();
    public static final BidService bidService = new BidService(bidRepo, realtimeService, eventPublisher,userRepo, notificationService);

    // Khởi tạo Controller (Tầng điều khiển) - Chỉ khởi tạo 1 lần
    private UserController userController = new UserController();
    public static final AuctionController auctionController = new AuctionController(bidService, productRepo);

    // =====================================================================

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        showLogin();
    }

    private void switchView(Parent newRoot) {
        if (stage.getScene() == null) {
            Scene scene = new Scene(newRoot, 900, 700);
            stage.setScene(scene);
            stage.setTitle("Ứng dụng Đấu Giá");
            stage.show();
        } else {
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

        btnLogin.setOnAction(e -> {
            String username = txtLoginInfo.getText().trim();
            String password = txtPass.getText();

            // =======================================================
            // HACK: TẠO "CỬA HẬU" CHO ADMIN BỎ QUA LỖI FILE DATABASE
            // =======================================================
            if ("admin".equals(username) && "123456".equals(password)) {
                // Ép cứng tạo luôn 1 đối tượng Admin
                currentUser = new auction.model.Admin("ADMIN-VIP", "admin", "Nguyễn Trọng Huy", "10/10/2005", "001205123456", "0987654321", "admin@vnu.edu.vn", "123456");
                showAlert("Thông báo", "Chào mừng Sếp (Admin) quay trở lại!");
                showMainDashboard();
                return; // Kết thúc luôn, không cần check file nữa
            }
            // =======================================================

            // 1. Gọi xuống controller để kiểm tra đăng nhập (Cho user thường)
            boolean success = userController.login(username, password);

            if (success) {
                // ========================================================
                // FIX LỖI: ÉP HỆ THỐNG ĐỌC LẠI FILE ĐỂ CẬP NHẬT NICK MỚI TỪ Ổ CỨNG VÀO RAM
                // ========================================================
                userRepo.loadUsers();

                // Lấy User từ DB lên
                currentUser = userRepo.findByUsername(username);

                // KIỂM TRA: NẾU TÀI KHOẢN BỊ KHÓA THÌ ĐUỔI RA NGOÀI
                if (currentUser != null && !currentUser.isActive()) {
                    showAlert("Tài khoản bị khóa", "Tài khoản của bạn đã bị Admin khóa do vi phạm chính sách!");
                    currentUser = null; // Hủy phiên đăng nhập
                    return; // Dừng luôn, không cho vào Dashboard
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
    // GIAO DIỆN CHÍNH (DASHBOARD) - DẠNG CARD LAYOUT
    // =====================================================================
    public void showMainDashboard() {
        BorderPane dashboardLayout = new BorderPane();
        dashboardLayout.setStyle("-fx-background-color: #f4f6f7;");

        // --- HEADER ---
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");

        Label lblWelcome = new Label("SÀN ĐẤU GIÁ TRỰC TUYẾN");
        lblWelcome.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ĐỒNG HỒ THỜI GIAN THỰC
        VBox clockBox = new VBox(2);
        clockBox.setAlignment(Pos.CENTER_RIGHT);
        clockBox.setPadding(new Insets(0, 20, 0, 0));

        Label lblTime = new Label();
        lblTime.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label lblDate = new Label();
        lblDate.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        clockBox.getChildren().addAll(lblTime, lblDate);

        javafx.animation.Timeline clock = new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.ZERO, e -> {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");
            java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new java.util.Locale("vi", "VN"));
            lblTime.setText(now.format(timeFormatter));
            String dateText = now.format(dateFormatter);
            lblDate.setText(dateText.substring(0, 1).toUpperCase() + dateText.substring(1));
        }), new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1)));

        clock.setCycleCount(javafx.animation.Animation.INDEFINITE);
        clock.play();

        Button btnAddProduct = new Button("+ Đăng Sản Phẩm");
        btnAddProduct.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
        btnAddProduct.setOnAction(e -> showAddProductDialog());

        Button btnLogout = new Button("Đăng xuất");
        btnLogout.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
        btnLogout.setOnAction(e -> {
            currentUser = null;
            clock.stop(); // Dừng đồng hồ khi đăng xuất
            showLogin();
        });

        // ==========================================
        // PHÂN QUYỀN: ẨN NÚT NẾU LÀ ADMIN, HIỆN NÚT QUẢN LÝ TÀI KHOẢN
        // ==========================================
        if (currentUser instanceof auction.model.Admin) {
            btnAddProduct.setVisible(false);
            btnAddProduct.setManaged(false); // Không chiếm diện tích trên Header

            Button btnManageUsers = new Button("👥 Quản lý Tài Khoản");
            btnManageUsers.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
            btnManageUsers.setOnAction(e -> showUserManagement());

            header.getChildren().addAll(lblWelcome, spacer, clockBox, btnManageUsers, btnLogout);
        } else {
            header.getChildren().addAll(lblWelcome, spacer, clockBox, btnAddProduct, btnLogout);
        }

        dashboardLayout.setTop(header);

        // --- SIDEBAR BÊN TRÁI (BỘ LỌC TRẠNG THÁI) ---
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #ecf0f1; -fx-border-width: 0 1 0 0;");

        Label lblFilterTitle = new Label("Trạng thái tài sản");
        lblFilterTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        ToggleGroup filterGroup = new ToggleGroup();
        RadioButton rbAll = new RadioButton("Tất cả");
        rbAll.setToggleGroup(filterGroup);
        rbAll.setSelected(true);

        RadioButton rbUpcoming = new RadioButton("Sắp/Đang chờ duyệt");
        rbUpcoming.setToggleGroup(filterGroup);

        RadioButton rbOngoing = new RadioButton("Đang diễn ra");
        rbOngoing.setToggleGroup(filterGroup);

        RadioButton rbClosed = new RadioButton("Đã kết thúc");
        rbClosed.setToggleGroup(filterGroup);

        sidebar.getChildren().addAll(lblFilterTitle, new Separator(), rbAll, rbUpcoming, rbOngoing, rbClosed);
        dashboardLayout.setLeft(sidebar);

        // --- KHU VỰC TRUNG TÂM (HIỂN THỊ CÁC THẺ SẢN PHẨM) ---
        FlowPane cardsLayout = new FlowPane();
        cardsLayout.setPadding(new Insets(20));
        cardsLayout.setHgap(20);
        cardsLayout.setVgap(20);
        cardsLayout.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(cardsLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #f4f6f7;");
        dashboardLayout.setCenter(scrollPane);

        // --- ĐỔ DỮ LIỆU VÀO GIAO DIỆN ---
        java.util.List<auction.model.Product> products = productService.getAllProducts();

        java.util.function.Consumer<String> loadCards = (filter) -> {
            cardsLayout.getChildren().clear();
            for (auction.model.Product p : products) {
                p.updateStatus();
                String status = p.getStatus().name();
                boolean match = false;

                if (filter.equals("ALL")) match = true;
                else if (filter.equals("UPCOMING") && (status.equals("PENDING") || status.equals("APPROVED"))) match = true;
                else if (filter.equals("ONGOING") && status.equals("OPEN")) match = true;
                else if (filter.equals("CLOSED") && (status.equals("CLOSED") || status.equals("REJECTED"))) match = true;

                if (match) {
                    cardsLayout.getChildren().add(createProductCard(p));
                }
            }
        };

        filterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == rbAll) loadCards.accept("ALL");
            else if (newVal == rbUpcoming) loadCards.accept("UPCOMING");
            else if (newVal == rbOngoing) loadCards.accept("ONGOING");
            else if (newVal == rbClosed) loadCards.accept("CLOSED");
        });

        loadCards.accept("ALL");

        StackPane root = new StackPane(dashboardLayout);
        this.stage.setTitle("Sàn Giao Dịch - INNOVATION FIVE");
        switchView(root);
    }

    // =====================================================================
    // HÀM HỖ TRỢ VẼ THẺ SẢN PHẨM (CARD) CHO DASHBOARD
    // =====================================================================
    private VBox createProductCard(auction.model.Product product) {
        VBox card = new VBox(10);
        card.setPrefWidth(280);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #e0e0e0; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 0);");

        // 1. Ảnh sản phẩm (Đọc từ Database)
        javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView();
        imageView.setFitWidth(278);
        imageView.setFitHeight(180);

        try {
            // TODO: KHI NÀO BACKEND LÀM XONG, HÃY MỞ COMMENT DÒNG DƯỚI VÀ XÓA DÒNG String path = null; ĐI
            // String path = product.getImagePath();

            String path = null; // Tạm thời ép bằng null để luôn load ảnh mặc định

            if (path != null && !path.isEmpty()) {
                java.io.File file = new java.io.File(path);
                if (file.exists()) {
                    imageView.setImage(new javafx.scene.image.Image(file.toURI().toString()));
                } else {
                    imageView.setImage(new javafx.scene.image.Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
                }
            } else {
                imageView.setImage(new javafx.scene.image.Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm()));
            }
        } catch (Exception e) {
            System.out.println("Lỗi load ảnh: " + e.getMessage());
        }

        // 2. Nội dung bên trong thẻ
        VBox content = new VBox(8);
        content.setPadding(new Insets(15));

        Label lblName = new Label(product.getProName());
        lblName.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        lblName.setWrapText(true);
        lblName.setMaxHeight(40);

        // Do bạn dùng class enum của nhóm, ta sẽ in trực tiếp tên Enum ra nếu nhóm chưa có hàm getVietnamese()
        Label lblStatus = new Label("Trạng thái: " + product.getStatus());
        if (product.getStatus() == auction.mode.ProductStatus.OPEN) {
            lblStatus.setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
        } else if (product.getStatus() == auction.mode.ProductStatus.CLOSED) {
            lblStatus.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold;");
        } else {
            lblStatus.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
        }

        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Label lblTimeOpen = new Label("Thời gian mở: " + (product.getStartTime() != null ? product.getStartTime().format(formatter) : "N/A"));
        lblTimeOpen.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        Label lblTimeClose = new Label("Thời gian đóng: " + (product.getEndTime() != null ? product.getEndTime().format(formatter) : "N/A"));
        lblTimeClose.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        Label lblStartPrice = new Label("Khởi điểm: " + String.format("%,.0f VND", product.getStartPrice()));
        lblStartPrice.setStyle("-fx-font-size: 13; -fx-text-fill: #34495e;");

        Label lblCurrentPrice = new Label("Hiện tại: " + String.format("%,.0f VND", product.getCurrentPrice()));
        lblCurrentPrice.setStyle("-fx-font-size: 14; -fx-text-fill: #c0392b; -fx-font-weight: bold;");

        // ========================================================
        // PHÂN QUYỀN UI & CẬP NHẬT TRẠNG THÁI THỜI GIAN THỰC
        // ========================================================

        // Ép sản phẩm tự check lại thời gian hiện tại so với startTime/endTime
        product.updateStatus();

        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER);
        VBox.setMargin(actionBox, new Insets(10, 0, 0, 0));

        // 1. THIẾT KẾ NÚT CHO NGƯỜI DÙNG BÌNH THƯỜNG
        Button btnDetail = new Button();
        btnDetail.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnDetail, Priority.ALWAYS);

        if (product.getStatus() == auction.mode.ProductStatus.PENDING) {
            btnDetail.setText("⏳ Đang chờ duyệt");
            btnDetail.setStyle("-fx-background-color: #f3c57b; -fx-text-fill: #b36b00; -fx-font-weight: bold; -fx-padding: 8;");
            btnDetail.setDisable(true); // Khóa nút

        } else if (product.getStatus() == auction.mode.ProductStatus.APPROVED) {
            btnDetail.setText("📅 Sắp diễn ra");
            btnDetail.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
            btnDetail.setDisable(true); // Đã duyệt nhưng chưa tới giờ -> Khóa nút chờ đợi

        } else if (product.getStatus() == auction.mode.ProductStatus.CLOSED || product.getStatus() == auction.mode.ProductStatus.REJECTED) {
            btnDetail.setText("Xem Chi Tiết / Đã Kết Thúc");
            btnDetail.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
            btnDetail.setOnAction(e -> showAuctionRoom(product)); // Cho vào xem kết quả

        } else {
            // Trạng thái OPEN
            btnDetail.setText("🔥 Tham Gia Đấu Giá");
            btnDetail.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
            btnDetail.setOnAction(e -> showAuctionRoom(product));
        }

// 2. KIỂM TRA QUYỀN ADMIN
        if (currentUser instanceof auction.model.Admin) {
            auction.model.Admin admin = (auction.model.Admin) currentUser;

            if (product.getStatus() == auction.mode.ProductStatus.PENDING) {
                // Thẻ đang chờ duyệt -> Admin thấy [Duyệt] và [Từ chối]
                Button btnApprove = new Button("✔ Duyệt");
                btnApprove.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                HBox.setHgrow(btnApprove, Priority.ALWAYS);

                Button btnReject = new Button("✖ Từ chối");
                btnReject.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                HBox.setHgrow(btnReject, Priority.ALWAYS);

                btnApprove.setOnAction(e -> {
                    admin.approveProducts(product.getProId());
                    showMainDashboard();
                });

                btnReject.setOnAction(e -> {
                    admin.rejectProduct(product.getProId()); // Từ chối
                    showMainDashboard();
                });

                actionBox.getChildren().addAll(btnApprove, btnReject);

            } else if (product.getStatus() == auction.mode.ProductStatus.CLOSED || product.getStatus() == auction.mode.ProductStatus.REJECTED) {
                // KHÔI PHỤC QUYỀN XÓA: Thẻ đã kết thúc hoặc bị từ chối -> Admin thấy nút [Xóa phiên]
                Button btnDelete = new Button("🗑 Xóa phiên");
                btnDelete.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
                btnDelete.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(btnDelete, Priority.ALWAYS);

                btnDelete.setOnAction(e -> {
                    admin.deleteProduct(product.getProId()); // Xóa vĩnh viễn khỏi file txt
                    showMainDashboard(); // Refresh lại trang
                });

                actionBox.getChildren().add(btnDelete);

            } else {
                // Thẻ đang Sắp diễn ra hoặc Đang diễn ra -> Admin thấy giống người thường
                actionBox.getChildren().add(btnDetail);
            }
        } else {
            // Không phải Admin -> Thấy nút bình thường
            actionBox.getChildren().add(btnDetail);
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
        roomLayout.setPadding(new Insets(20));
        roomLayout.setStyle("-fx-background-color: #f8f9fa;");

        Label lblTitle = new Label("PHÒNG ĐẤU GIÁ: " + product.getProName().toUpperCase());
        lblTitle.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-padding: 0 0 20 0;");
        BorderPane.setAlignment(lblTitle, Pos.CENTER);
        roomLayout.setTop(lblTitle);

        VBox leftPanel = new VBox(15);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        leftPanel.setPrefWidth(400);

        Label lblDescTitle = new Label("Mô tả sản phẩm:");
        lblDescTitle.setStyle("-fx-font-weight: bold;");
        Label lblDesc = new Label(product.getDescription());
        lblDesc.setWrapText(true);

        Label lblStartPrice = new Label("Giá khởi điểm: " + String.format("%,.0f VND", product.getStartPrice()));
        lblStartPrice.setStyle("-fx-font-style: italic; -fx-text-fill: #7f8c8d;");

        VBox timeBox = new VBox(5);
        timeBox.setAlignment(Pos.CENTER);
        timeBox.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2; -fx-border-radius: 5; -fx-padding: 15; -fx-background-color: #fadbd8;");
        Label lblTimeTitle = new Label("Thời gian còn lại:");
        lblTimeTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #c0392b; -fx-font-size: 14;");
        Label lblCountdown = new Label("Đang tính toán...");
        lblCountdown.setStyle("-fx-font-size: 32; -fx-text-fill: #c0392b; -fx-font-weight: bold;");
        timeBox.getChildren().addAll(lblTimeTitle, lblCountdown);

        leftPanel.getChildren().addAll(lblDescTitle, lblDesc, lblStartPrice, new Separator(), timeBox);

        VBox rightPanel = new VBox(20);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(30));
        rightPanel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        rightPanel.setPrefWidth(400);

        Label lblCurrentPriceTitle = new Label("GIÁ CAO NHẤT HIỆN TẠI");
        lblCurrentPriceTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        Label lblCurrentPrice = new Label(String.format("%,.0f VND", product.getCurrentPrice()));
        lblCurrentPrice.setStyle("-fx-font-size: 40; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        TextField txtBidAmount = new TextField();
        txtBidAmount.setPromptText("Nhập số tiền bạn muốn đặt...");
        txtBidAmount.setStyle("-fx-font-size: 16; -fx-padding: 10;");

        txtBidAmount.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) return;
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) {
                txtBidAmount.setText("");
                return;
            }
            try {
                long amount = Long.parseLong(rawNumber);
                String formatted = String.format("%,d", amount);
                if (!newValue.equals(formatted)) {
                    txtBidAmount.setText(formatted);
                }
            } catch (NumberFormatException ex) {
                txtBidAmount.setText(oldValue);
            }
        });

        Button btnBid = new Button("ĐẶT GIÁ NGAY");
        btnBid.setPrefWidth(Double.MAX_VALUE);
        btnBid.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 18; -fx-padding: 10; -fx-cursor: hand;");

        Label lblMessage = new Label();
        lblMessage.setWrapText(true);
        lblMessage.setAlignment(Pos.CENTER);
        lblMessage.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        // ========================================================
        // CHỐNG "NGÁO GIÁ": KHÓA QUYỀN ADMIN VÀ CHỦ SẢN PHẨM
        // ========================================================
        if (currentUser instanceof auction.model.Admin) {
            btnBid.setDisable(true);
            txtBidAmount.setDisable(true);
            lblMessage.setText("⚠️ Quản trị viên (Admin) không được phép tham gia đấu giá!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        } else if (product.getSellerId() != null && product.getSellerId().equals(currentUser.getUserId())) {
            btnBid.setDisable(true);
            txtBidAmount.setDisable(true);
            lblMessage.setText("⚠️ Bạn không thể tự đẩy giá cho sản phẩm do chính mình đăng!");
            lblMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
        // ========================================================

        rightPanel.getChildren().addAll(lblCurrentPriceTitle, lblCurrentPrice, txtBidAmount, btnBid, lblMessage);

        Button btnBack = new Button("← Quay lại Sàn Đấu Giá");
        btnBack.setStyle("-fx-background-color: transparent; -fx-text-fill: #34495e; -fx-cursor: hand; -fx-font-size: 14; -fx-underline: true;");

        HBox mainContent = new HBox(30);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.getChildren().addAll(leftPanel, rightPanel);
        roomLayout.setCenter(mainContent);

        VBox bottomBox = new VBox(btnBack);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(20, 0, 0, 0));
        roomLayout.setBottom(bottomBox);

        javafx.animation.AnimationTimer timer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                java.time.Duration duration = java.time.Duration.between(java.time.LocalDateTime.now(), product.getEndTime());
                if (duration.isNegative() || duration.isZero()) {
                    lblCountdown.setText("ĐÃ KẾT THÚC");
                    btnBid.setDisable(true);
                    txtBidAmount.setDisable(true);
                    this.stop();
                } else {
                    long hours = duration.toHours();
                    long minutes = duration.toMinutesPart();
                    long seconds = duration.toSecondsPart();
                    lblCountdown.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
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
                        lblCurrentPrice.setText(String.format("%,.0f VND", event.getAmount()));
                        if (currentUser != null && !event.getBidderId().equals(currentUser.getUserId())) {
                            lblMessage.setText("⚠️ Có người vừa đẩy giá lên cao hơn!");
                            lblMessage.setStyle("-fx-text-fill: #e67e22;");
                        }
                    });
                }
            }
        };
        AuctionApp.eventPublisher.register(listener);

        btnBid.setOnAction(e -> {
            lblMessage.setText("");
            try {
                if (currentUser == null) {
                    lblMessage.setText("❌ Phiên đăng nhập đã hết hạn!");
                    lblMessage.setStyle("-fx-text-fill: #c0392b;");
                    return;
                }
                if (txtBidAmount.getText().trim().isEmpty()) {
                    lblMessage.setText("❌ Vui lòng nhập số tiền!");
                    lblMessage.setStyle("-fx-text-fill: #c0392b;");
                    return;
                }

                String rawInput = txtBidAmount.getText().replaceAll(",", "").trim();
                double amount = Double.parseDouble(rawInput);

                auction.dto.BidRequest request = new auction.dto.BidRequest();
                request.setProductId(product.getProId());
                request.setBidderId(currentUser.getUserId());
                request.setAmount(amount);

                auction.dto.ApiResponse<auction.dto.BidResult> response = AuctionApp.auctionController.placeBid(request);

                if ("success".equals(response.getStatus())) {
                    lblMessage.setText("🎉 Đặt giá thành công!");
                    lblMessage.setStyle("-fx-text-fill: #27ae60;");
                    txtBidAmount.clear();

                    // =========================================================
                    // ÉP LƯU GIÁ MỚI XUỐNG FILE NGAY LẬP TỨC
                    // =========================================================
                    product.setCurrentPrice(amount); // 1. Cập nhật trên RAM thẻ hiện tại

                    try {
                        // 2. Đọc toàn bộ file lên
                        java.util.List<auction.model.Product> list = auction.repository.ProductRepository.readAllProducts();

                        // 3. Tìm đúng sản phẩm đang đấu giá và sửa giá
                        for (auction.model.Product p : list) {
                            if (p.getProId().equals(product.getProId())) {
                                p.setCurrentPrice(amount);
                                break;
                            }
                        }

                        // 4. Ghi đè file mới (Lúc này file đã có giá mới)
                        auction.repository.ProductRepository.writeAllProducts(list);
                    } catch (Exception ex) {
                        System.out.println("Lỗi đồng bộ file: " + ex.getMessage());
                    }
                    // =========================================================
                }
            } catch (NumberFormatException ex) {
                lblMessage.setText("❌ Số tiền nhập vào không hợp lệ!");
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.BidTooLowException ex) {
                lblMessage.setText("❌ Giá đặt phải cao hơn " + String.format("%,.0f", ex.getCurrentPrice()));
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (auction.exception.StaleBidException ex) {
                lblMessage.setText("⚠️ Giá hệ thống vừa lên tới " + String.format("%,.0f", ex.getActualPrice()));
                lblMessage.setStyle("-fx-text-fill: #e67e22;");
                lblCurrentPrice.setText(String.format("%,.0f VND", ex.getActualPrice()));
            } catch (auction.exception.ProductAuctionClosedException ex) {
                lblMessage.setText("⏳ Phiên đấu giá này đã kết thúc!");
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
                btnBid.setDisable(true);
            } catch (auction.exception.AuctionException ex) {
                lblMessage.setText("❌ " + ex.getMessage());
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
            } catch (Exception ex) {
                lblMessage.setText("❌ Có lỗi hệ thống xảy ra!");
                lblMessage.setStyle("-fx-text-fill: #c0392b;");
            }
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
    // GIAO DIỆN ĐĂNG KÝ
    // =====================================================================
    public void showRegister() {
        VBox form = createFormLayout();
        Label lblTitle = new Label("ĐĂNG KÝ TÀI KHOẢN");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-padding: 0 0 15 0;");

        TextField txtUser = new TextField();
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
        btnBack.setOnAction(e -> showLogin());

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
        centerWrapper.setPadding(new Insets(30, 0, 30, 0));
        ScrollPane scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane root = createRoot();
        root.getChildren().add(scrollPane);
        switchView(root);
    }

    // =====================================================================
    // GIAO DIỆN QUÊN MẬT KHẨU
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

        btnCheck.setOnAction(e -> {
            vbNewPass.setVisible(true);
            btnCheck.setDisable(true);
        });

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
        switchView(root);
    }

    // =====================================================================
    // GIAO DIỆN THÊM SẢN PHẨM MỚI (NÂNG CẤP CHỌN GIỜ BẮT ĐẦU VÀ THỜI LƯỢNG)
    // =====================================================================
    private void showAddProductDialog() {
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Đăng Sản Phẩm Mới");
        dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialogStage.initOwner(this.stage);

        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: white;");

        Label lblTitle = new Label("NHẬP THÔNG TIN SẢN PHẨM");
        lblTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TextField txtName = new TextField();
        txtName.setPromptText("Ví dụ: iPhone 15 Pro Max");

        TextField txtType = new TextField();
        txtType.setPromptText("Ví dụ: Điện thoại");

        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Mô tả chi tiết tình trạng sản phẩm...");
        txtDesc.setPrefRowCount(3);

        TextField txtStartPrice = new TextField();
        txtStartPrice.setPromptText("Ví dụ: 20,000,000"); // Gợi ý nhập có dấu phẩy

        // ========================================================
        // TỰ ĐỘNG THÊM DẤU PHẨY CHO Ô NHẬP GIÁ KHỞI ĐIỂM
        // ========================================================
        txtStartPrice.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) return;
            String rawNumber = newValue.replaceAll("[^\\d]", "");
            if (rawNumber.isEmpty()) {
                txtStartPrice.setText("");
                return;
            }
            try {
                long amount = Long.parseLong(rawNumber);
                String formatted = String.format("%,d", amount);
                if (!newValue.equals(formatted)) {
                    txtStartPrice.setText(formatted);
                }
            } catch (NumberFormatException ex) {
                txtStartPrice.setText(oldValue);
            }
        });
        // ========================================================

        // ========================================================
        // KHU VỰC CHỌN THỜI GIAN BẮT ĐẦU VÀ THỜI LƯỢNG (NÂNG CẤP)
        // ========================================================
        Label lblStartInfo = new Label("Thời điểm bắt đầu đấu giá:");
        lblStartInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        // 1. Chọn ngày
        DatePicker datePicker = new DatePicker(java.time.LocalDate.now()); // Mặc định là hôm nay
        datePicker.setPrefWidth(130);

        // 2. Chọn giờ (0-23)
        ComboBox<Integer> cbHour = new ComboBox<>();
        for(int i = 0; i < 24; i++) cbHour.getItems().add(i);
        cbHour.setValue(java.time.LocalTime.now().getHour()); // Mặc định là giờ hiện tại

        // 3. Chọn phút (0, 5, 10... 55)
        ComboBox<Integer> cbMinute = new ComboBox<>();
        for(int i = 0; i < 60; i += 5) cbMinute.getItems().add(i); // Bước nhảy 5 phút cho gọn
        cbMinute.setValue(0); // Mặc định phút là 0

        HBox startDateTimeBox = new HBox(10, datePicker, new Label("Giờ:"), cbHour, new Label("Phút:"), cbMinute);
        startDateTimeBox.setAlignment(Pos.CENTER_LEFT);

        // 4. Nhập thời lượng
        TextField txtDurationMinutes = new TextField();
        txtDurationMinutes.setPromptText("Ví dụ: 60 (tương đương 1 tiếng)");
        // ========================================================

        Label lblImage = new Label("Ảnh minh họa sản phẩm:");
        lblImage.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        javafx.scene.image.ImageView imgPreview = new javafx.scene.image.ImageView();
        imgPreview.setFitWidth(150);
        imgPreview.setFitHeight(150);
        imgPreview.setPreserveRatio(true);

        Button btnChooseImage = new Button("📁 Chọn ảnh từ máy tính");
        btnChooseImage.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-cursor: hand;");

        final String[] selectedImagePath = {""};

        btnChooseImage.setOnAction(e -> {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Chọn ảnh sản phẩm");
            fileChooser.getExtensionFilters().addAll(
                    new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );

            java.io.File selectedFile = fileChooser.showOpenDialog(dialogStage);

            if (selectedFile != null) {
                selectedImagePath[0] = selectedFile.getAbsolutePath();
                javafx.scene.image.Image image = new javafx.scene.image.Image(selectedFile.toURI().toString());
                imgPreview.setImage(image);
            }
        });

        VBox imageBox = new VBox(10, lblImage, btnChooseImage, imgPreview);
        imageBox.setAlignment(Pos.CENTER_LEFT);

        Label lblError = new Label();
        lblError.setWrapText(true);
        lblError.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        Button btnSave = new Button("Đăng Sản Phẩm");
        btnSave.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnSave.setMaxWidth(Double.MAX_VALUE);

        btnSave.setOnAction(e -> {
            lblError.setText("");
            try {
                String name = txtName.getText();
                String type = txtType.getText();
                String desc = txtDesc.getText();

                // Lọc bỏ dấu phẩy trước khi ép kiểu sang Double cho Giá Khởi Điểm
                String rawPriceInput = txtStartPrice.getText().replaceAll(",", "").trim();
                double price = Double.parseDouble(rawPriceInput);

                // ========================================================
                // TỰ ĐỘNG TÍNH TOÁN THỜI GIAN
                // ========================================================
                java.time.LocalDate date = datePicker.getValue();
                java.time.LocalTime time = java.time.LocalTime.of(cbHour.getValue(), cbMinute.getValue());

                // Ghép Ngày và Giờ lại thành startTime
                java.time.LocalDateTime startTime = java.time.LocalDateTime.of(date, time);

                // Kiểm tra: Không được chọn giờ bắt đầu ở quá khứ (cho phép sai số 2 phút do thao tác chậm)
                if (startTime.isBefore(java.time.LocalDateTime.now().minusMinutes(2))) {
                    lblError.setText("Lỗi: Thời gian bắt đầu đấu giá không được ở quá khứ!");
                    return;
                }

                // Cộng số phút thời lượng để ra endTime
                int minutes = Integer.parseInt(txtDurationMinutes.getText());
                java.time.LocalDateTime endTime = startTime.plusMinutes(minutes);
                // ========================================================

                File imageFile = null;
                if (!selectedImagePath[0].isEmpty()) {
                    imageFile = new File(selectedImagePath[0]); // Vẫn bắt đường dẫn ảnh trên UI
                }
                String sellerId = currentUser.getUserId(); // Lấy ID chủ sở hữu sản phẩm

                // Đã cập nhật xong Backend, gọi thẳng hàm full 8 tham số!
                AuctionApp.productService.createProduct(name, type, desc, price, startTime, endTime, imageFile, sellerId);
                java.time.format.DateTimeFormatter formatTime = java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");
                showAlert("Thành công", "Đã thêm sản phẩm thành công!\nPhiên đấu giá sẽ mở lúc: " + startTime.format(formatTime));
                dialogStage.close();
                showMainDashboard();

            } catch (NumberFormatException ex) {
                lblError.setText("Lỗi: Giá tiền và Thời lượng phải là số hợp lệ!");
            } catch (IllegalArgumentException ex) {
                lblError.setText("Lỗi từ hệ thống: " + ex.getMessage());
            } catch (Exception ex) {
                lblError.setText("Lỗi hệ thống: " + ex.getMessage());
            }
        });

        // Chèn thêm Label chọn ngày giờ vào bố cục hiển thị
        vbox.getChildren().addAll(
                lblTitle,
                createInputGroup("Tên sản phẩm:", txtName),
                createInputGroup("Loại sản phẩm:", txtType),
                createInputGroup("Mô tả:", txtDesc),
                createInputGroup("Giá khởi điểm (VND):", txtStartPrice),
                lblStartInfo, startDateTimeBox, // Dòng chọn ngày và giờ
                createInputGroup("Thời lượng đấu giá (Phút):", txtDurationMinutes), // Dòng nhập số phút
                imageBox,
                btnSave,
                lblError
        );

        // Kéo dài Scene ra một chút vì chúng ta vừa thêm hàng mới
        Scene scene = new Scene(vbox, 480, 780);
        dialogStage.setScene(scene);
        dialogStage.show();
    }

    // =====================================================================
    // GIAO DIỆN QUẢN LÝ TÀI KHOẢN (DÀNH RIÊNG CHO ADMIN)
    // =====================================================================
    public void showUserManagement() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f4f6f7;");

        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        Button btnBack = new Button("← Quay lại");
        btnBack.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-cursor: hand;");
        btnBack.setOnAction(e -> showMainDashboard());

        Label lblTitle = new Label("QUẢN LÝ TÀI KHOẢN NGƯỜI DÙNG");
        lblTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        header.getChildren().addAll(btnBack, lblTitle);
        layout.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 20, 0));

        VBox listUsers = new VBox(10);
        java.util.List<User> allUsers = userRepo.getAllUsers();

        for (User u : allUsers) {
            // Không tự hiển thị bản thân (Admin) để tránh tự tay khóa nhầm nick của mình
            if (u.getUsername().equals(currentUser.getUsername())) continue;

            HBox row = new HBox(15);
            row.setPadding(new Insets(15));
            row.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
            row.setAlignment(Pos.CENTER_LEFT);

            VBox info = new VBox(5);
            Label lblName = new Label(u.getFullName() + " (@" + u.getUsername() + ")");
            lblName.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");
            Label lblContact = new Label("Email: " + u.getEmail() + " | SĐT: " + u.getPhone() + " | Role: " + (u instanceof auction.model.Admin ? "ADMIN" : "USER"));
            lblContact.setStyle("-fx-text-fill: #7f8c8d;");
            info.getChildren().addAll(lblName, lblContact);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label lblStatus = new Label(u.isActive() ? "Đang hoạt động" : "Đã bị khóa");
            lblStatus.setStyle(u.isActive() ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

            Button btnAction = new Button(u.isActive() ? "🔒 Khóa tài khoản" : "🔓 Mở khóa");
            btnAction.setStyle(u.isActive() ? "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;" : "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");

            // Xử lý sự kiện Khóa/Mở khóa và lưu đè xuống file users.txt
            btnAction.setOnAction(e -> {
                u.setActive(!u.isActive());
                userRepo.saveUsers(allUsers);
                showUserManagement(); // Cập nhật lại UI sau khi bấm
            });

            row.getChildren().addAll(info, spacer, lblStatus, btnAction);
            listUsers.getChildren().add(row);
        }

        ScrollPane scrollPane = new ScrollPane(listUsers);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        layout.setCenter(scrollPane);

        StackPane root = new StackPane(layout);
        this.stage.setTitle("Quản Lý Người Dùng - INNOVATION FIVE");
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
            Image img = new Image(getClass().getResource("/images/dau-gia.jpg").toExternalForm());
            root.setBackground(new Background(new BackgroundImage(
                    img,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, false, true)
            )));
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

    public static void main(String[] args) {
        launch(args);
    }
}