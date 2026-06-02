package auction.service;

import auction.model.Product;
import auction.mode.ProductStatus;
import auction.repository.ProductRepository;

import java.util.List;

public class AuctionMonitorService {
    private final BidService bidService;
     public AuctionMonitorService(BidService bidService) {
         this.bidService = bidService;
     }

    //Check auction đóng
    public void checkClosedAuctions() {
         List<Product> products = ProductRepository.readAllProducts();

         for (Product product : products) {
             ProductStatus oldStatus = product.getStatus();

             //Update status
             product.updateStatus();

             //Vừa mới đóng
             if (oldStatus != ProductStatus.CLOSED && product.getStatus() == ProductStatus.CLOSED) {
                 bidService.handleAuctionClose(product);
             }
         }
    }
}
