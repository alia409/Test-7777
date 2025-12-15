import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SaleItemRepository {
    private final String FILE = "SaleItems.txt";
    private final List<SaleItem> saleItems = new ArrayList<>();
    // Note: when loading we need ProductRepository to map productId -> actual Product
    // So loadFromFile(ProductRepository productRepo) below takes it as param.

    public SaleItemRepository() {
        // empty constructor; actual load must be called with productRepo to resolve products
    }

    public List<SaleItem> getAll() {
        return new ArrayList<>(saleItems);
    }

    public void add(SaleItem si) {
        if (si == null) return;
        saleItems.add(si);
        saveToFile();
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (SaleItem si : saleItems) {
                // saleId,productId,quantity,unitPrice,subtotal
                String saleId = (si.getItemId() > 0 && si instanceof SaleItemWithSaleId) ?
                        ((SaleItemWithSaleId) si).getSaleId() : ""; // fallback
                // If your SaleItem class doesn't store saleId, you can manage associations elsewhere.
                // Here we attempt to print saleId when available via helper subclass (optional).
                pw.println(saleId + "," + si.getProduct().getProductId() + "," + si.getQuantity() + "," + si.getPriceAtSale() + "," + si.getSubtotal());
            }
        } catch (Exception e) {
            System.out.println("Error saving sale items: " + e.getMessage());
        }
    }

    /**
     * Load sale items file and return list of SaleItem objects with product resolved via productRepo.
     * Note: We don't attach them to Sale here; caller should group by saleId and attach accordingly.
     */
    public List<SaleItemRecord> loadFromFile(ProductRepository productRepo) {
        saleItems.clear();
        List<SaleItemRecord> records = new ArrayList<>(); // records with saleId for grouping
        File f = new File(FILE);
        if (!f.exists()) {
            saveToFile();
            return records;
        }

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 5) continue;
                String saleId = parts[0];
                String productId = parts[1];
                int qty = 0;
                double unitPrice = 0.0;
                try { qty = Integer.parseInt(parts[2]); } catch (Exception ignored) {}
                try { unitPrice = Double.parseDouble(parts[3]); } catch (Exception ignored) {}
                double subtotal = 0.0;
                try { subtotal = Double.parseDouble(parts[4]); } catch (Exception ignored) {}

                Product prod = productRepo.findById(productId);
                if (prod == null) {
                    System.out.println("Warning: product " + productId + " in sale item not found during load.");
                    continue;
                }

                SaleItem si = new SaleItem(prod, qty); // priceAtSale captured from product.getSellingPrice() inside constructor
                // override priceAtSale if needed:
                // if SaleItem had a setter for priceAtSale you'd set it here; our SaleItem uses product price at construction.
                // For exact restoration you might need a different constructor or setter.

                records.add(new SaleItemRecord(saleId, si));
                saleItems.add(si);
            }
        } catch (Exception e) {
            System.out.println("Error loading sale items: " + e.getMessage());
        }
        return records;
    }

    // Helper record class to hold saleId association while loading
    public static class SaleItemRecord {
        private final String saleId;
        private final SaleItem saleItem;

        public SaleItemRecord(String saleId, SaleItem saleItem) {
            this.saleId = saleId;
            this.saleItem = saleItem;
        }

        public String getSaleId() { return saleId; }
        public SaleItem getSaleItem() { return saleItem; }
    }

    // Optional: if you want SaleItem to carry saleId when saving, you can create subclass; left optional.
    public static class SaleItemWithSaleId extends SaleItem {
        private final String saleId;

        public SaleItemWithSaleId(Product product, int quantity, String saleId) {
            super(product, quantity);
            this.saleId = saleId;
        }

        public String getSaleId() { return saleId; }
    }
}
