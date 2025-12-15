// Product.java
public abstract class Product {
    protected String productId;
    protected String name;
    protected Category category;
    protected double sellingPrice;
    protected int stockQuantity;

    public Product(String productId, String name, Category category, double sellingPrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.sellingPrice = sellingPrice;
        this.stockQuantity = stockQuantity;
    }

    // getters / setters
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public double getSellingPrice() { return sellingPrice; }
    public int getStockQuantity() { return stockQuantity; }

    public void setName(String name) { this.name = name; }
    public void setCategory(Category category) { this.category = category; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    // operations
    public synchronized void increaseStock(int qty) {
        if (qty > 0) this.stockQuantity += qty;
    }

    public synchronized boolean decreaseStock(int qty) {
        if (qty <= 0) return false;
        if (qty > stockQuantity) return false;
        stockQuantity -= qty;
        return true;
    }

    public boolean isAvailable(int qty) {
        return qty > 0 && stockQuantity >= qty;
    }

    @Override
    public String toString() {
        return String.format("%s [%s] - Price: %.2f - Stock: %d", name, productId, sellingPrice, stockQuantity);
    }
}
