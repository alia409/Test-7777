// StockRepository.java
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * StockRepository manages product stock quantities in a file "Stock.txt"
 * Key type: String productId
 *
 * Usage notes:
 * - Call loadFromFile() in constructor (done here).
 * - If you want to sync products at startup: stockRepo.syncFromProducts(productRepo.getAll());
 * - If you want to apply stored stock to product objects: stockRepo.applyToProducts(productRepo.getAll());
 *
 * Make sure Product class is visible in same package (or import it).
 */
public class StockRepository {

    private final String FILE = "Stock.txt";
    private final Map<String, Integer> stock = new HashMap<>();

    public StockRepository() {
        loadFromFile();
    }

    public int getQuantity(String productId) {
        if (productId == null) return 0;
        return stock.getOrDefault(productId, 0);
    }

    public void setQuantity(String productId, int qty) {
        if (productId == null) return;
        stock.put(productId, Math.max(0, qty));
        saveToFile();
    }

    public void increase(String productId, int amount) {
        if (productId == null || amount <= 0) return;
        setQuantity(productId, getQuantity(productId) + amount);
    }

    /**
     * Decrease stock by amount. Returns true if successful, false if not enough stock or invalid input.
     */
    public boolean decrease(String productId, int amount) {
        if (productId == null || amount <= 0) return false;
        int cur = getQuantity(productId);
        if (cur < amount) return false;
        setQuantity(productId, cur - amount);
        return true;
    }

    public void loadFromFile() {
        stock.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            // create empty file
            saveToFile();
            return;
        }

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 2) continue;
                String pid = parts[0];
                int qty = 0;
                try { qty = Integer.parseInt(parts[1]); } catch (NumberFormatException ignored) {}
                stock.put(pid, qty);
            }
        } catch (Exception e) {
            System.out.println("Error loading stock: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Map.Entry<String, Integer> e : stock.entrySet()) {
                pw.println(e.getKey() + "," + e.getValue());
            }
        } catch (Exception e) {
            System.out.println("Error saving stock: " + e.getMessage());
        }
    }

    /**
     * Sync the stock map from a list of Product objects.
     * This writes stock quantities from product.getStockQuantity() into the stock map and saves the file.
     *
     * @param products list of Product objects (must be accessible in this package)
     */
    public void syncFromProducts(List<Product> products) {
        if (products == null) return;
        for (Product p : products) {
            if (p == null) continue;
            stock.put(p.getProductId(), p.getStockQuantity());
        }
        saveToFile();
    }

    /**
     * Apply stock values from this repository into the Product objects
     * (i.e., set each product's internal stockQuantity to the value stored here).
     *
     * @param products list of Product objects (must be accessible in this package)
     */
    public void applyToProducts(List<Product> products) {
        if (products == null) return;
        for (Product p : products) {
            if (p == null) continue;
            Integer q = stock.get(p.getProductId());
            if (q != null) {
                p.setStockQuantity(q);
            }
        }
    }
}
