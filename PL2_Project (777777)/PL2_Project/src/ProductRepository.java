import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ProductRepository {
    private final String FILE = "Products.txt";
    private final List<Product> products = new ArrayList<>();

    public ProductRepository() {
        loadFromFile();
    }

    public List<Product> getAll() {
        return new ArrayList<>(products);
    }

    /**
     * Search products by a given column name and query string.
     * If column is "All" then search across all product fields.
     */
    public List<Product> searchByColumn(String column, String query) {
        if (query == null || query.isBlank()) return getAll();
        String q = query.trim().toLowerCase();
        List<Product> out = new ArrayList<>();
        for (Product p : products) {
            boolean matched = false;
            switch (column == null ? "All" : column) {
                case "Product ID":
                    matched = p.getProductId() != null && p.getProductId().toLowerCase().contains(q);
                    break;
                case "Name":
                    matched = p.getName() != null && p.getName().toLowerCase().contains(q);
                    break;
                case "Category":
                    matched = p.getCategory() != null && p.getCategory().name().toLowerCase().contains(q);
                    break;
                case "Price":
                    matched = String.valueOf(p.getSellingPrice()).toLowerCase().contains(q);
                    break;
                case "Stock Qty":
                    matched = String.valueOf(p.getStockQuantity()).toLowerCase().contains(q);
                    break;
                case "All":
                default:
                    if (p.getProductId() != null && p.getProductId().toLowerCase().contains(q)) matched = true;
                    if (!matched && p.getName() != null && p.getName().toLowerCase().contains(q)) matched = true;
                    if (!matched && p.getCategory() != null && p.getCategory().name().toLowerCase().contains(q)) matched = true;
                    if (!matched && String.valueOf(p.getSellingPrice()).toLowerCase().contains(q)) matched = true;
                    if (!matched && String.valueOf(p.getStockQuantity()).toLowerCase().contains(q)) matched = true;
                    break;
            }
            if (matched) out.add(p);
        }
        return out;
    }

    public Product findById(String productId) {
        if (productId == null) return null;
        for (Product p : products) {
            if (productId.equals(p.getProductId())) return p;
        }
        return null;
    }

    public void addProduct(Product p) {
        if (p == null) return;
        if (findById(p.getProductId()) == null) {
            products.add(p);
            saveToFile();
        } else {
            // replace existing (update)
            updateProduct(p);
        }
    }

    public void updateProduct(Product p) {
        if (p == null) return;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getProductId().equals(p.getProductId())) {
                products.set(i, p);
                saveToFile();
                return;
            }
        }
        // if not found, add
        products.add(p);
        saveToFile();
    }

    public void loadFromFile() {
        products.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            saveToFile(); // create empty file
            return;
        }

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                // Split into max 8 parts to allow commas in name if needed (not ideal but ok)
                String[] parts = line.split(",", -1);
                // Expected: productId,name,category,sellingPrice,stockQuantity,type,expirationDateOrEmpty,warrantyMonthsOrEmpty
                if (parts.length < 6) {
                    System.out.println("Invalid product line (skip): " + line);
                    continue;
                }

                String productId = parts[0];
                String name = parts[1];
                Category category = null;
                try {
                    category = Category.valueOf(parts[2]);
                } catch (Exception ex) {
                    category = Category.OTHER;
                }
                double sellingPrice = 0.0;
                try { sellingPrice = Double.parseDouble(parts[3]); } catch (Exception ignored) {}
                int stockQty = 0;
                try { stockQty = Integer.parseInt(parts[4]); } catch (Exception ignored) {}
                String type = parts[5].toUpperCase();

                if ("PERISHABLE".equals(type)) {
                    LocalDate expiry = null;
                    if (parts.length >= 7 && parts[6] != null && !parts[6].isEmpty()) {
                        try { expiry = LocalDate.parse(parts[6]); } catch (Exception ex) { expiry = null; }
                    }
                    PerishableProduct pp = new PerishableProduct(productId, name, category, sellingPrice, stockQty, expiry);
                    products.add(pp);
                } else {
                    // Non perishable
                    int warranty = 0;
                    if (parts.length >= 8 && parts[7] != null && !parts[7].isEmpty()) {
                        try { warranty = Integer.parseInt(parts[7]); } catch (Exception ignored) {}
                    }
                    NonPerishableProduct np = new NonPerishableProduct(productId, name, category, sellingPrice, stockQty, warranty);
                    products.add(np);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading products: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Product p : products) {
                // productId,name,category,sellingPrice,stockQuantity,type,expirationDateOrEmpty,warrantyMonthsOrEmpty
                StringBuilder sb = new StringBuilder();
                sb.append(p.getProductId()).append(",");
                sb.append(p.getName()).append(",");
                sb.append(p.getCategory() != null ? p.getCategory().name() : Category.OTHER.name()).append(",");
                sb.append(p.getSellingPrice()).append(",");
                sb.append(p.getStockQuantity()).append(",");

                if (p instanceof PerishableProduct) {
                    PerishableProduct pp = (PerishableProduct) p;
                    sb.append("PERISHABLE").append(",");
                    sb.append(pp.getExpirationDate() != null ? pp.getExpirationDate().toString() : "");
                    sb.append(",");
                    sb.append(""); // warranty empty
                } else if (p instanceof NonPerishableProduct) {
                    NonPerishableProduct np = (NonPerishableProduct) p;
                    sb.append("NON_PERISHABLE").append(",");
                    sb.append("").append(",");
                    sb.append(np.getWarrantyPeriodMonths());
                } else {
                    sb.append("NON_PERISHABLE").append(",").append(",").append("");
                }

                pw.println(sb.toString());
            }
        } catch (Exception e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }
}
