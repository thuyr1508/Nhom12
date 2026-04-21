package auction.controller;

import auction.dto.*;
import auction.model.Product;
import auction.service.AuctionService;
import auction.service.BidService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auction")

public class AuctionController {

    // service xử lý logic phiên đấu
    private final AuctionService auctionService;

    // service xử lý bid
    private final BidService bidService;

    public AuctionController(AuctionService auctionService, BidService bidService) {
        this.auctionService = auctionService;
        this.bidService = bidService;
    }

    // BẮT ĐẦU PHIÊN
    @PostMapping("/start")
    public ApiResponse<Void> startAuction() {
        auctionService.startAuction();
        return new ApiResponse<>("success", "Auction started successfully", null);
    }

    // LẤY PRODUCT HIỆN TẠI
    @GetMapping("/current-product")
    public ApiResponse<Product> getCurrentProduct() {
        Product product = auctionService.getCurrentProduct();
        return new ApiResponse<>("success", "Current product fetched", product);
    }

    // BID
    @PostMapping("/bid")
    public ApiResponse<Void> placeBid(@RequestBody BidRequest request) {

        // lấy sản phẩm hiện tại
        Product product = auctionService.getCurrentProduct();

        // gọi service xử lý bid
        bidService.placeBid(product, request.getBidderId(), request.getAmount());

        return new ApiResponse<>("success", "Bid placed successfully", null);
    }

    // SẢN PHẨM TIẾP THEO
    @PostMapping("/next")
    public ApiResponse<Void> nextProduct() {
        auctionService.nextProduct();
        return new ApiResponse<>("success", "Moved to next product", null);
    }
}