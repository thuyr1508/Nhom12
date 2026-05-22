package auction.repository;

import auction.model.BidTransaction;
import java.io.*;
import java.util.*;
import java.time.LocalDateTime;

public class FileBidRepository implements BidRepository {
    private final String FILE_PATH = "database/bids.txt";

    public FileBidRepository() { new File("database").mkdirs(); }

    @Override
    public void save(BidTransaction bid) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH, true))) {
            out.println(bid.getProductId() + "|" + bid.getBidderId() + "|" + bid.getAmount() + "|" + bid.getTime().toString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    public List<BidTransaction> findByProductId(String productId) {
        List<BidTransaction> bids = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return bids;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4 && parts[0].equals(productId)) {
                    bids.add(new BidTransaction(parts[0], parts[1], Double.parseDouble(parts[2]), LocalDateTime.parse(parts[3])));
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return bids;
    }

    @Override
    public BidTransaction findLatestByProductId(String productId) {
        List<BidTransaction> bids = findByProductId(productId);
        return bids.isEmpty() ? null : bids.get(bids.size() - 1);
    }

    @Override
    public void clear() {
        try { new PrintWriter(FILE_PATH).close(); } catch (IOException e) { e.printStackTrace(); }
    }

    @Override public List<BidTransaction> findAll() { return new ArrayList<>(); }
    @Override public List<BidTransaction> findByBidderId(String bidderId) { return new ArrayList<>(); }
}