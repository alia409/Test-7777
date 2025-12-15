import java.util.ArrayList;
import java.util.List;

/**
 * Simple in-memory offers manager. Keeps active offers and can apply them to a Sale.
 * Two kinds of offers are supported:
 *  - Buy X Get Y: when customer buys at least X of a product, they receive Y free units.
 *  - Discount % on product: percentage discount applied to matching product items.
 */
public class OffersManager {
    private static final List<Offer> offers = new ArrayList<>();
    private static final java.nio.file.Path OFFERS_FILE = java.nio.file.Paths.get("Offers.txt");

    public static List<Offer> getAll() {
        return new ArrayList<>(offers);
    }

    public static void clearAll() {
        offers.clear();
        saveToFile();
    }

    public static void removeOffer(int index) {
        if (index >= 0 && index < offers.size()) offers.remove(index);
        saveToFile();
    }

    public static void addBuyXGetYOffer(String productId, int buyX, int getY) {
        offers.add(new BuyXGetYOffer(productId, buyX, getY));
        saveToFile();
    }

    public static void addDiscountOffer(String productId, double percent) {
        offers.add(new DiscountOffer(productId, percent));
        saveToFile();
    }

    public static void saveToFile() {
        java.util.List<String> lines = new java.util.ArrayList<>();
        for (Offer o : offers) {
            if (o instanceof BuyXGetYOffer) {
                BuyXGetYOffer b = (BuyXGetYOffer) o;
                lines.add(String.format("BUYXGETY,%s,%d,%d", b.productId, b.buyX, b.getY));
            } else if (o instanceof DiscountOffer) {
                DiscountOffer d = (DiscountOffer) o;
                lines.add(String.format("DISCOUNT,%s,%.2f", d.productId, d.percent));
            }
        }
        try {
            java.nio.file.Files.write(OFFERS_FILE, lines, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        } catch (java.io.IOException ex) {
            System.err.println("Failed to save offers file: " + ex.getMessage());
        }
    }

    public static void loadFromFile() {
        offers.clear();
        if (!java.nio.file.Files.exists(OFFERS_FILE)) return;
        try {
            java.util.List<String> lines = java.nio.file.Files.readAllLines(OFFERS_FILE);
            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 0) continue;
                String type = parts[0].trim().toUpperCase();
                try {
                    if ("BUYXGETY".equals(type) && parts.length >= 4) {
                        String pid = parts[1].trim();
                        int buy = Integer.parseInt(parts[2].trim());
                        int get = Integer.parseInt(parts[3].trim());
                        offers.add(new BuyXGetYOffer(pid, buy, get));
                    } else if ("DISCOUNT".equals(type) && parts.length >= 3) {
                        String pid = parts[1].trim();
                        double pct = Double.parseDouble(parts[2].trim());
                        offers.add(new DiscountOffer(pid, pct));
                    }
                } catch (Exception ignore) {
                    // skip malformed line
                }
            }
        } catch (java.io.IOException ex) {
            System.err.println("Failed to load offers file: " + ex.getMessage());
        }
    }

    /**
     * Apply all active offers to the given sale. Returns human-readable messages describing
     * what offers were applied (useful for UI feedback).
     */
    public static List<String> applyOffers(Sale sale) {
        List<String> msgs = new ArrayList<>();
        for (Offer o : offers) {
            List<String> r = o.apply(sale);
            if (r != null && !r.isEmpty()) msgs.addAll(r);
        }
        return msgs;
    }

    // Offer interface
    public interface Offer {
        List<String> apply(Sale sale);
        String describe();
    }

    // Buy X Get Y implementation (adds free sale items with price 0)
    public static class BuyXGetYOffer implements Offer {
        private final String productId;
        private final int buyX;
        private final int getY;

        public BuyXGetYOffer(String productId, int buyX, int getY) {
            this.productId = productId;
            this.buyX = Math.max(1, buyX);
            this.getY = Math.max(0, getY);
        }

        @Override
        public List<String> apply(Sale sale) {
            List<String> msgs = new ArrayList<>();
            int totalMatchedQty = 0;
            for (SaleItem it : new ArrayList<>(sale.getItems())) {
                if (it.getProduct().getProductId().equals(productId)) {
                    totalMatchedQty += it.getQuantity();
                }
            }
            if (totalMatchedQty >= buyX && getY > 0) {
                int times = totalMatchedQty / buyX;
                int freeQty = times * getY;
                Product p = null;
                for (SaleItem it : sale.getItems()) {
                    if (it.getProduct().getProductId().equals(productId)) {
                        p = it.getProduct();
                        break;
                    }
                }
                if (p != null && freeQty > 0) {
                    // add free item with price 0
                    sale.getItems().add(new SaleItem(p, freeQty, 0.0));
                    msgs.add("Buy " + buyX + " Get " + getY + " applied on " + productId + ": added " + freeQty + " free units");
                }
            }
            return msgs;
        }

        @Override
        public String describe() {
            return "Buy " + buyX + " Get " + getY + " on " + productId;
        }
    }

    // Discount percentage on specific product (adjusts sale item priceAtSale)
    public static class DiscountOffer implements Offer {
        private final String productId;
        private final double percent; // 0-100

        public DiscountOffer(String productId, double percent) {
            this.productId = productId;
            this.percent = Math.max(0.0, Math.min(100.0, percent));
        }

        @Override
        public List<String> apply(Sale sale) {
            List<String> msgs = new ArrayList<>();
            for (SaleItem it : sale.getItems()) {
                if (it.getProduct().getProductId().equals(productId)) {
                    double orig = it.getPriceAtSale();
                    double newPrice = orig * (1.0 - percent / 100.0);
                    // replace the sale item with an overridden-price item preserving quantity
                    SaleItem discounted = new SaleItem(it.getProduct(), it.getQuantity(), newPrice);
                    int idx = sale.getItems().indexOf(it);
                    if (idx >= 0) sale.getItems().set(idx, discounted);
                    msgs.add(String.format("%s discounted by %.2f%%: unit price %.2f -> %.2f", productId, percent, orig, newPrice));
                }
            }
            return msgs;
        }

        @Override
        public String describe() {
            return String.format("%s : %.2f%% off", productId, percent);
        }
    }
}
