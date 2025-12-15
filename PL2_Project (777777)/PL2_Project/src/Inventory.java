// Inventory.java
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class Inventory {
    private List<Product> products = new ArrayList<>();
    private List<Sale> sales = new ArrayList<>();

    public void addProduct(Product p) {
        if (p != null) products.add(p);
    }

    public Optional<Product> findProductById(String productId) {
        return products.stream().filter(p -> p.getProductId().equals(productId)).findFirst();
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public List<Sale> getAllSales() {
        return sales;
    }

    public List<Product> findLowStock(int threshold) {
        return products.stream().filter(p -> p.getStockQuantity() <= threshold).collect(Collectors.toList());
    }

    // Restock
    public boolean restock(String productId, int qty) {
        Optional<Product> opt = findProductById(productId);
        if (opt.isEmpty() || qty <= 0) return false;
        opt.get().increaseStock(qty);
        return true;
    }

    // process sale: check availability of each item, reduce stock, add sale to record and optional customer history.
    public boolean processSale(Sale sale) {
        // 1) Validate availability
        for (SaleItem item : sale.getItems()) {
            Product p = item.getProduct();
            if (!p.isAvailable(item.getQuantity())) {
                System.out.printf("Product %s not available in quantity %d%n", p.getProductId(), item.getQuantity());
                return false;
            }
            // For perishable products, also check expiry
            if (p instanceof PerishableProduct) {
                PerishableProduct pp = (PerishableProduct) p;
                if (pp.isExpired()) {
                    System.out.printf("Product %s (%s) is expired and cannot be sold.%n", pp.getProductId(), pp.getName());
                    return false;
                }
            }
        }

        // 2) Deduct stock
        for (SaleItem item : sale.getItems()) {
            Product p = item.getProduct();
            boolean ok = p.decreaseStock(item.getQuantity());
            if (!ok) {
                System.out.printf("Failed to decrease stock for %s%n", p.getProductId());
                return false;
            }
        }

        // 3) Record sale
        sales.add(sale);

        // 4) Add to customer history if exists
        if (sale.getCustomer() != null) {
            sale.getCustomer().addSaleToHistory(sale);
        }

        return true;
    }

    public double getTotalRevenue() {
        return sales.stream().mapToDouble(Sale::calculateTotal).sum();
    }

    public Product getMostSoldProduct() {
        // naive implementation: sum quantities by productId
        // build map productId -> qty sold
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        for (Sale s : sales) {
            for (SaleItem it : s.getItems()) {
                counts.put(it.getProduct().getProductId(), counts.getOrDefault(it.getProduct().getProductId(), 0) + it.getQuantity());
            }
        }
        String bestId = null;
        int bestQty = 0;
        for (var e : counts.entrySet()) {
            if (e.getValue() > bestQty) { bestQty = e.getValue(); bestId = e.getKey(); }
        }
        if (bestId == null) return null;
        return findProductById(bestId).orElse(null);
    }

    public List<PerishableProduct> getProductsNearExpiry(int daysThreshold) {
        List<PerishableProduct> res = new ArrayList<>();
        for (Product p : products) {
            if (p instanceof PerishableProduct) {
                PerishableProduct pp = (PerishableProduct) p;
                if (pp.isNearExpiry(daysThreshold)) res.add(pp);
            }
        }
        return res;
    }

    public void displayAllProducts() {
        System.out.println("=== Products ===");
        for (Product p : products) System.out.println(p);
    }

    public void displayAllSales() {
        System.out.println("=== Sales ===");
        for (Sale s : sales) System.out.println(s);
    }
}
