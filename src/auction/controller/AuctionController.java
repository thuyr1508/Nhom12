package auction.controller;

import auction.dto.*;
import auction.exception.InvalidBidAmountException;
import auction.exception.InvalidRequestException;
import auction.exception.ProductNotFoundException;
import auction.model.Product;
import auction.service.BidService;
import auction.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bid")
public class AuctionController {

    private final BidService bidService; // xử lý logic đặt giá
    private final ProductRepository productRepository; // lấy sản phẩm từ DB

    public AuctionController(BidService bidService,
                             ProductRepository productRepository) {
        this.bidService = bidService;
        this.productRepository = productRepository;
    }

    // BID 1 SẢN PHẨM
    @PostMapping
    public ApiResponse<BidResult> placeBid(@RequestBody BidRequest request) {
        // VALIDATE REQUEST
        // kiểm tra productId có tồn tại không
        if (request.getProductId() == null || request.getProductId().isEmpty()) {
            throw new InvalidRequestException("ProductId is required!");
        }

        // kiểm tra bidderId có tồn tại không
        if (request.getBidderId() == null || request.getBidderId().isEmpty()) {
            throw new InvalidRequestException("BidderId is required!");
        }

        // kiểm tra số tiền hợp lệ (> 0)
        if (request.getAmount() <= 0) {
            throw new InvalidBidAmountException();
        }

        // tìm sản phẩm theo ID
        Product product = productRepository.findById(request.getProductId());
        if (product == null) {
            throw new ProductNotFoundException();
        }

        // gọi service để xử lý logic đấu giá
        BidResult result = bidService.placeBid(
                product,
                request.getBidderId(),
                request.getAmount()
        );

        // trả về kết quả cho client
        return new ApiResponse<>("success", "Bid placed successfully", result);
    }
}