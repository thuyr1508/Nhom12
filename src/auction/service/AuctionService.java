package auction.service;

import auction.model.Product;
import auction.model.BidTransaction;
import auction.repository.BidRepository;
import java.time.LocalDateTime;
import java.util.List;

public class AuctionService {

    // danh sách sản phẩm sẽ được đấu giá lần lượt
    private final List<Product> products;
}