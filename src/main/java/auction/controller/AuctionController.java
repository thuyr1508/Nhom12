package auction.controller;

import auction.model.Product;
import auction.service.AuctionService;
import auction.service.BidService;
import auction.dto.BidRequest;

public class AuctionController {

    private AuctionService auctionService;
    private BidService bidService;

    public AuctionController(AuctionService auctionService, BidService bidService) {
        this.auctionService = auctionService;
        this.bidService = bidService;
    }

    public void startAuction() {
        auctionService.startAuction();
    }

    public Product getCurrentProduct() {
        return auctionService.getCurrentProduct();
    }

    public void placeBid(BidRequest request) {
        Product product = auctionService.getCurrentProduct();
        bidService.placeBid(product, request.getBidderId(), request.getAmount());
    }

    public void nextProduct() {
        auctionService.nextProduct();
    }
}