package auction.dto;

// Class dùng để chuẩn hóa dữ liệu trả về cho client (UI)
public class ApiResponse<T> {

    private String status;   // success / error
    private String message;  // thông báo
    private T data;          // dữ liệu trả về (có thể null)

    // Constructor
    public ApiResponse(String status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    // Getter (Spring dùng để convert sang JSON)
    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}