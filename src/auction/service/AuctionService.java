package auction.service;

import auction.model.Product;
import auction.model.BidTransaction;
import auction.repository.BidRepository;

// điều phối
public class AuctionService {
    private final AuctionRepository auctionRepository;
    private final BidService bidService;

    public AuctionService(AuctionRepository auctionRepository, BidService bidService) {
        this.auctionRepository = auctionRepository;
        this. bidService = bidService;
    }
}