package auction.exception;

import auction.dto.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Class dùng để xử lý lỗi toàn hệ thống
@RestControllerAdvice
public class GlobalExceptionHandler {

    // BẮT LỖI RIÊNG CỦA HỆ THỐNG
    @ExceptionHandler(AuctionException.class)
    public ApiResponse<Void> handleAuctionException(AuctionException ex) {

        // ex.getMessage() = message đã viết trong exception
        return new ApiResponse<>(
                "error",
                ex.getMessage(),
                null
        );
    }

    // BẮT LỖI CHUNG (TRÁNH CRASH SERVER)
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception ex) {

        return new ApiResponse<>(
                "error",
                "Internal server error",
                null
        );
    }
}