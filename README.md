# Hệ Thống Đấu Giá Trực Tuyến — Nhóm 12

## Mục lục
- [Giới thiệu dự án](#giới-thiệu-dự-án)
- [Thành viên nhóm](#thành-viên-nhóm)
- [Tính năng chính](#tính-năng-chính)
- [Cấu trúc mã nguồn (chi tiết)](#cấu-trúc-mã-nguồn-chi-tiết)
- [Nguyên lý OOP áp dụng](#nguyên-lý-oop-áp-dụng)
  - [SOLID (tiêu biểu)](#solid-tiêu-biểu)
  - [Áp dụng OOP chi tiết theo lớp](#áp-dụng-oop-chi-tiết-theo-lớp)
  - [Liên kết nguyên lý vào dòng chảy nghiệp vụ](#liên-kết-nguyên-lý-vào-dòng-chảy-nghiệp-vụ)
- [Tóm tắt API theo lớp chính](#tóm-tắt-api-theo-lớp-chính)
- [Hệ thống ngoại lệ (Exception Hierarchy)](#hệ-thống-ngoại-lệ-exception-hierarchy)
- [Hệ thống sự kiện (Event System)](#hệ-thống-sự-kiện-event-system)
- [Các nguyên tắc và thực hành OOP khác](#các-nguyên-tắc-và-thực-hành-oop-khác)
- [Thiết kế/Pattern và công nghệ sử dụng](#thiết-kếpattern-và-công-nghệ-sử-dụng)
- [Thuật toán nổi bật](#thuật-toán-nổi-bật)
- [Dữ liệu, lưu trữ và tài nguyên](#dữ-liệu-lưu-trữ-và-tài-nguyên)
- [Điều kiện hợp lệ khi đặt giá](#điều-kiện-hợp-lệ-khi-đặt-giá)
- [Luồng hoạt động (Auction Flow)](#luồng-hoạt-động-auction-flow)

---

## Giới thiệu dự án

Dự án xây dựng **Hệ thống Đấu giá Trực tuyến** cho phép nhiều người dùng đăng ký, đăng nhập, đăng sản phẩm và tham gia đấu giá theo thời gian thực. Hệ thống xử lý đồng thời nhiều lượt bid, kiểm tra tính hợp lệ nghiêm ngặt, phát sự kiện realtime tới UI, và công bố người thắng cuộc khi phiên đấu giá kết thúc.

Giao diện dựa trên **JavaFX**, dữ liệu lưu trữ và đồng bộ qua **Firebase Realtime Database / Firestore**, toàn bộ logic nghiệp vụ được tổ chức theo các lớp Controller, Service, Repository, DTO, Event và Exception rõ ràng.

---

## Thành viên Nhóm 12

|     Họ và tên         |   MSSV   |
|-----------------------|----------|
| Trịnh Thị Phương Linh | 25023489 |
| Nguyễn Thanh Thủy     | 25023535 |
| Nguyễn Trọng Huy      | 25023483 |
| Trần Thái Trung       | 25023541 |

---

## Tính năng chính

**Quản lý tài khoản:**
- Đăng ký, đăng nhập, đăng xuất người dùng (Buyer, Seller, Admin).
- Đặt lại mật khẩu qua xác thực thông tin cá nhân (CCCD).

**Sản phẩm và phòng đấu giá:**
- Đăng sản phẩm đấu giá với giá khởi điểm, thời gian bắt đầu/kết thúc.
- Xem danh sách sản phẩm đang/sắp/đã đấu giá (`ProductStatus`).
- Mỗi phòng đấu giá (`AuctionRoomItem`) gắn với người bán (`sellerName`).

**Đặt giá (Bidding):**
- Validate đầu vào: productId, bidderId, số tiền > 0.
- Kiểm tra trạng thái sản phẩm, ngăn tự đấu giá sản phẩm của mình.
- Xử lý xung đột đồng thời (Concurrent/Stale bid) an toàn.
- Trả về kết quả chi tiết: giá hiện tại, thời gian kết thúc, trạng thái thắng/thua.

**Realtime & Sự kiện:**
- Phát sự kiện bid mới và kết thúc đấu giá tới tất cả listener qua `AuctionEventPublisher`.
- Cập nhật UI ngay lập tức khi có bid mới hoặc có người thắng.

**Thông tin người thắng (`WinnerInfo`):**
- Công bố họ tên, ngày sinh, giá thắng cuộc khi phiên đấu giá kết thúc.

---

## Cấu trúc mã nguồn (chi tiết)

```
auction/
├── controller/
│   ├── AuctionController.java   # Điều phối đặt giá: validate → service → trả ApiResponse
│   └── UserController.java      # Điều phối tài khoản: login, logout, register, viewProduct, placeBid
│
├── dto/
│   ├── ApiResponse.java         # Chuẩn hóa phản hồi: status, message, data<T>
│   ├── AuctionRoomItem.java     # Gói thông tin phòng đấu giá: Product + tên người bán
│   ├── BidRequest.java          # Dữ liệu đầu vào từ UI: productId, bidderId, amount
│   ├── BidResult.java           # Kết quả đặt giá: success, currentPrice, message, endTime
│   └── WinnerInfo.java          # Thông tin người thắng: họ tên, ngày sinh, giá thắng
│
├── event/
│   ├── AuctionEventListener.java   # Interface lắng nghe: onNewBid, onAuctionFinished
│   ├── AuctionEventPublisher.java  # Quản lý & phát sự kiện tới tất cả listener
│   ├── BidEvent.java               # Dữ liệu sự kiện khi có bid mới: product, bidderId, amount
│   ├── AuctionResultEvent.java     # Dữ liệu sự kiện kết thúc: product, winnerId, finalPrice
│   ├── RealtimeListener.java       # Listener gửi update bid realtime lên UI
│   └── AuctionResultListener.java  # Listener gửi kết quả winner realtime lên UI
│
├── exception/
│   ├── AuctionException.java              # Lớp cơ sở cho mọi ngoại lệ nghiệp vụ
│   ├── ActiveProductNotFoundException.java
│   ├── BidTooLowException.java            # Kèm bidAmount và currentPrice
│   ├── ConcurrentBidException.java
│   ├── InvalidBidAmountException.java
│   ├── InvalidRequestException.java
│   ├── ProductAuctionClosedException.java
│   ├── ProductNotActiveException.java     # Kèm productId
│   ├── ProductNotFoundException.java
│   ├── SelfBiddingException.java
│   ├── StaleBidException.java             # Kèm bidAmount, expectedPrice, actualPrice
│   └── UserNotAuthorizedToBidException.java
│
├── mode/
│   └── ProductStatus.java       # Enum trạng thái sản phẩm (PENDING, ACTIVE, CLOSED, ...)
│
├── model/                       # (User, Buyer, Seller, Product, ...)
├── service/                     # (BidService, RealtimeService, ...)
├── repository/                  # (ProductRepository, UserRepository, ...)
└── view/
    └── AuctionApp.java          # JavaFX Application — điểm vào giao diện

Launcher.java                    # main() → AuctionApp.main(args)
```

---

## Nguyên lý OOP áp dụng

**Đóng gói (Encapsulation):**
Mọi thuộc tính trong DTO (`BidRequest`, `BidResult`, `WinnerInfo`, `ApiResponse`) đều private, chỉ truy cập qua getter/setter. `AuctionController` ẩn toàn bộ luồng validate và gọi service, UI chỉ nhận `ApiResponse<BidResult>` chuẩn hóa.

**Kế thừa (Inheritance):**
Toàn bộ ngoại lệ nghiệp vụ kế thừa từ `AuctionException` (là subclass của `RuntimeException`). Các lớp listener (`RealtimeListener`, `AuctionResultListener`) implements interface `AuctionEventListener`.

**Đa hình (Polymorphism):**
`AuctionEventPublisher` lưu danh sách `List<AuctionEventListener>` và gọi `onNewBid()` / `onAuctionFinished()` mà không cần biết đến lớp con cụ thể. Mỗi listener xử lý theo cách riêng (RealtimeListener phát bid update; AuctionResultListener phát kết quả winner).

**Trừu tượng (Abstraction):**
`AuctionController` che giấu chi tiết xử lý nghiệp vụ bên trong `BidService`; UI chỉ gọi `placeBid(BidRequest)` và nhận `ApiResponse`. Interface `AuctionEventListener` định nghĩa hành vi lắng nghe mà không ràng buộc cách hiện thực.

### SOLID (tiêu biểu)

**S — Single Responsibility:**
Mỗi lớp có một trách nhiệm duy nhất: `AuctionController` chỉ điều phối và validate đầu vào; `BidService` chỉ xử lý logic đặt giá; `AuctionEventPublisher` chỉ quản lý và phát sự kiện; từng lớp Exception chỉ đại diện cho một loại lỗi cụ thể.

**O — Open/Closed:**
Thêm loại sự kiện mới chỉ cần tạo lớp Event/Listener mới và đăng ký vào `AuctionEventPublisher`, không cần sửa code hiện tại. Thêm loại ngoại lệ nghiệp vụ mới chỉ cần kế thừa `AuctionException`.

**L — Liskov Substitution:**
Mọi nơi khai báo `AuctionEventListener` đều có thể thay bằng `RealtimeListener` hoặc `AuctionResultListener` mà không ảnh hưởng đến `AuctionEventPublisher`.

**I — Interface Segregation:**
`AuctionEventListener` tách biệt 2 hành vi (`onNewBid`, `onAuctionFinished`); listener nào không quan tâm tới một sự kiện thì để thân hàm rỗng (ví dụ `RealtimeListener.onAuctionFinished` không xử lý).

**D — Dependency Inversion:**
`AuctionController` phụ thuộc vào abstraction `BidService` và `ProductRepository` (inject qua constructor), không phụ thuộc trực tiếp vào hiện thực cụ thể; `AuctionEventPublisher` phụ thuộc vào interface `AuctionEventListener`.

### Áp dụng OOP chi tiết theo lớp

**AuctionController (SRP, Encapsulation, DI)**

Nhận `BidService` và `ProductRepository` qua constructor (Dependency Injection). Thực hiện 3 bước tuyến tính: (1) validate request, (2) tìm sản phẩm, (3) gọi service và đóng gói kết quả vào `ApiResponse`. Ném ngoại lệ cụ thể thay vì trả mã lỗi, giúp tầng trên xử lý rõ ràng.

**DTO Layer (Encapsulation, SRP)**

Mỗi DTO phục vụ một mục đích duy nhất: `BidRequest` nhận dữ liệu từ UI, `BidResult` trả kết quả đặt giá, `WinnerInfo` công bố người thắng, `ApiResponse<T>` chuẩn hóa mọi phản hồi. Thuộc tính đều private, truy cập qua getter/setter bắt buộc.

**Exception Hierarchy (Inheritance, SRP, OCP)**

`AuctionException` là gốc chung; mỗi subclass đại diện một tình huống lỗi cụ thể với thông điệp và dữ liệu đính kèm riêng (ví dụ `BidTooLowException` lưu `bidAmount` và `currentPrice`; `StaleBidException` lưu `bidAmount`, `expectedPrice`, `actualPrice`).

**Event System — Publisher/Listener (OCP, DIP, Polymorphism)**

`AuctionEventPublisher` quản lý `CopyOnWriteArrayList<AuctionEventListener>` (thread-safe), hỗ trợ `register/unregister` linh hoạt. Khi có sự kiện, duyệt toàn bộ listener và gọi method tương ứng — hoàn toàn không biết đến lớp cụ thể.

**UserController (SRP, Delegation)**

Ủy quyền hành vi cho đối tượng domain (`user.login()`, `user.logout()`, `buyer.placeBid(...)`) thay vì tự xử lý; logic đăng nhập/đăng ký thực đặt trong `AuctionApp` (tầng View) do gắn chặt với Firebase UI.

### Liên kết nguyên lý vào dòng chảy nghiệp vụ

**Đặt giá thành công:**
```
UI gửi BidRequest
  → AuctionController.placeBid() [Validate: SRP/Encapsulation]
  → ProductRepository.findById() [DIP]
  → BidService.placeBid() [SRP/Abstraction]
  → AuctionEventPublisher.publishBidEvent() [OCP/Polymorphism]
  → RealtimeListener.onNewBid() → RealtimeService.broadcastBidUpdate() [SRP]
  → ApiResponse<BidResult> trả về UI [Encapsulation]
```

**Kết thúc đấu giá:**
```
BidService phát hiện hết thời gian / điều kiện thắng
  → AuctionEventPublisher.publishAuctionResultEvent()
  → AuctionResultListener.onAuctionFinished()
  → RealtimeService.broadcastAuctionResult() → UI hiển thị WinnerInfo
```

**Lỗi nghiệp vụ:**
```
Bid thấp hơn giá hiện tại → BidTooLowException(bidAmount, currentPrice) [SRP/LSP]
Xung đột đồng thời       → ConcurrentBidException / StaleBidException
Tự bid sản phẩm mình     → SelfBiddingException
```

---

## Tóm tắt API theo lớp chính

**AuctionController**
- `placeBid(BidRequest request)` → `ApiResponse<BidResult>`

**UserController**
- `login(String input, String password)` → `boolean`
- `login(User user)`, `logout(User user)`
- `register(User newUser, String confirmPass)` → `String`
- `resetPassword(String cccd, String verifyInfo, String newPassword)` → `boolean`
- `viewProduct(Buyer buyer, Product product)`
- `placeBid(Buyer buyer, Product product, double price)`

**AuctionEventPublisher**
- `register(AuctionEventListener listener)`, `unregister(AuctionEventListener listener)`
- `publishBidEvent(BidEvent event)`
- `publishAuctionResultEvent(AuctionResultEvent event)`

**DTO**
- `BidRequest`: `getProductId()`, `getBidderId()`, `getAmount()` + setters
- `BidResult`: `isSuccess()`, `getCurrentPrice()`, `getMessage()`, `getEndTime()`
- `WinnerInfo`: `getWinnerFullName()`, `getWinnerDob()`, `getWinningAmount()`
- `ApiResponse<T>`: `getStatus()`, `getMessage()`, `getData()`
- `AuctionRoomItem`: `getProduct()`, `getSellerName()`

---

## Hệ thống ngoại lệ (Exception Hierarchy)

```
AuctionException (RuntimeException)
├── ActiveProductNotFoundException   — Không có sản phẩm đang đấu giá
├── BidTooLowException               — Giá bid thấp hơn giá hiện tại (kèm bidAmount, currentPrice)
├── ConcurrentBidException           — Xung đột khi nhiều người bid cùng lúc
├── InvalidBidAmountException        — Giá bid <= 0
├── InvalidRequestException          — Thiếu/sai productId hoặc bidderId
├── ProductAuctionClosedException    — Phiên đấu giá đã kết thúc
├── ProductNotActiveException        — Sản phẩm chưa đến lượt đấu giá (kèm productId)
├── ProductNotFoundException         — Không tìm thấy sản phẩm
├── SelfBiddingException             — Tự đặt giá sản phẩm của mình
├── StaleBidException                — Giá đã thay đổi trong lúc xử lý (kèm bidAmount, expectedPrice, actualPrice)
└── UserNotAuthorizedToBidException  — Người dùng không có quyền đặt giá
```

---

## Hệ thống sự kiện (Event System)

| Thành phần | Vai trò |
|---|---|
| `AuctionEventListener` | Interface định nghĩa `onNewBid()` và `onAuctionFinished()` |
| `AuctionEventPublisher` | Lưu danh sách listener (thread-safe), phát `BidEvent` / `AuctionResultEvent` |
| `BidEvent` | Dữ liệu khi có bid mới: `product`, `bidderId`, `amount` |
| `AuctionResultEvent` | Dữ liệu khi kết thúc đấu giá: `product`, `winnerId`, `finalPrice` |
| `RealtimeListener` | Xử lý `onNewBid` → gửi realtime update bid lên UI |
| `AuctionResultListener` | Xử lý `onAuctionFinished` → gửi kết quả winner lên UI |

---

## Các nguyên tắc và thực hành OOP khác

**Composition over Inheritance:** `AuctionEventPublisher` hợp thành danh sách listener thay vì kế thừa; `AuctionController` hợp thành `BidService` và `ProductRepository` thay vì tự xử lý.

**Open-Closed qua mở rộng sự kiện:** Thêm loại sự kiện/listener mới không cần sửa `AuctionEventPublisher` hay `AuctionController`.

**Thread Safety:** `AuctionEventPublisher` dùng `CopyOnWriteArrayList` để đảm bảo an toàn khi nhiều luồng đăng ký/hủy listener đồng thời.

**Fail-Fast Validation:** `AuctionController` ném ngoại lệ ngay khi phát hiện dữ liệu không hợp lệ, không để lỗi lan sâu vào tầng service.

**Law of Demeter:** UI chỉ tương tác qua `AuctionController` và không trực tiếp chạm vào `BidService`, `ProductRepository`, hay Firebase.

---

## Thiết kế/Pattern và công nghệ sử dụng

**Design Patterns:**
- Observer Pattern: `AuctionEventPublisher` + `AuctionEventListener` (publish-subscribe).
- DTO Pattern: Tách dữ liệu truyền tải (`BidRequest`, `BidResult`, `WinnerInfo`) khỏi model domain.
- Repository Pattern: `ProductRepository`, `UserRepository` trừu tượng hóa truy cập dữ liệu.
- Dependency Injection: Inject qua constructor trong `AuctionController`, `RealtimeListener`, `AuctionResultListener`.

**Công nghệ:**
- Java 17, JavaFX 17.0.6 (UI/FXML).
- Firebase Admin SDK 9.2.0 (Realtime Database / Firestore / Auth).
- Maven (quản lý build và dependency).
- JUnit 5 + Mockito 5 (unit test — mock Firebase, không cần kết nối thật).

---

## Thuật toán nổi bật

**Validate đặt giá (AuctionController.placeBid):**
Kiểm tra tuần tự: productId không rỗng → bidderId không rỗng → amount > 0 → sản phẩm tồn tại → gọi `BidService`. Ném ngoại lệ đặc thù ngay tại bước thất bại đầu tiên (Fail-Fast).

**Xử lý xung đột đồng thời (Concurrent/Stale Bid):**
Khi nhiều người dùng bid cùng lúc, `BidService` so sánh giá người dùng nhìn thấy (`expectedPrice`) với giá thực trong hệ thống (`actualPrice`). Nếu không khớp → ném `StaleBidException` kèm đủ thông tin để UI thông báo người dùng thử lại.

**Phát sự kiện realtime (Observer Pattern):**
Sau khi bid thành công, `AuctionEventPublisher.publishBidEvent()` duyệt `CopyOnWriteArrayList<AuctionEventListener>` và gọi `onNewBid()` trên mỗi listener — đảm bảo UI luôn nhận được giá mới nhất không cần polling.

**Kết thúc đấu giá và công bố người thắng:**
`AuctionResultListener.onAuctionFinished()` nhận `AuctionResultEvent` (product, winnerId, finalPrice) và gọi `RealtimeService.broadcastAuctionResult()` để UI render `WinnerInfo` cho tất cả người tham gia phòng.

---

## Dữ liệu, lưu trữ và tài nguyên

**Firebase Realtime Database / Firestore:**
- Người dùng (User, Buyer, Seller): xác thực và lưu profile.
- Sản phẩm (Product): trạng thái (`ProductStatus`), giá khởi điểm, thời gian đấu giá.
- Lịch sử bid: ghi nhận mỗi lượt đặt giá theo thời gian thực.
- Kết quả đấu giá: winner, giá thắng, thời điểm kết thúc.

**Cấu hình Firebase:** `firebase-key.json` (service account key, không đưa lên public repository).

**UML Diagram:** `SodoUML/SodoUML.png`.

---

## Điều kiện hợp lệ khi đặt giá

| Điều kiện | Ngoại lệ nếu vi phạm |
|---|---|
| `productId` không được rỗng | `InvalidRequestException` |
| `bidderId` không được rỗng | `InvalidRequestException` |
| `amount` > 0 | `InvalidBidAmountException` |
| Sản phẩm phải tồn tại | `ProductNotFoundException` |
| Sản phẩm phải đang trong trạng thái ACTIVE | `ProductNotActiveException` / `ProductAuctionClosedException` |
| Không được tự bid sản phẩm của mình | `SelfBiddingException` |
| Giá bid phải cao hơn giá hiện tại | `BidTooLowException` |
| Dữ liệu không bị thay đổi trong lúc xử lý | `StaleBidException` |
| Người dùng phải có quyền bid | `UserNotAuthorizedToBidException` |

---

## Luồng hoạt động (Auction Flow)

```
[Đăng nhập / Đăng ký]
        ↓
[Xem danh sách sản phẩm đấu giá]
        ↓
[Chọn phòng đấu giá → AuctionRoomItem]
        ↓
[Nhập giá → BidRequest (productId, bidderId, amount)]
        ↓
[AuctionController.placeBid()]
    ├─ Validate → nếu lỗi: ném AuctionException tương ứng → UI thông báo
    └─ Hợp lệ → BidService.placeBid()
                    ├─ Cập nhật giá mới trên Firebase
                    ├─ publishBidEvent() → RealtimeListener → UI cập nhật giá realtime
                    └─ Nếu kết thúc: publishAuctionResultEvent()
                                        → AuctionResultListener
                                        → UI hiển thị WinnerInfo
```

**Các trạng thái sản phẩm (ProductStatus):**

```
PENDING → ACTIVE → CLOSED
```

- `PENDING`: Chưa đến giờ đấu giá.
- `ACTIVE`: Đang trong phiên đấu giá, có thể đặt giá.
- `CLOSED`: Phiên kết thúc, công bố người thắng.
