// NonPerishableProduct.java
public class NonPerishableProduct extends Product {
    private int warrantyPeriodMonths; // optional

    public NonPerishableProduct(String productId, String name, Category category, double sellingPrice, int stockQuantity) {
        super(productId, name, category, sellingPrice, stockQuantity);
    }

    public NonPerishableProduct(String productId, String name, Category category, double sellingPrice, int stockQuantity, int warrantyPeriodMonths) {
        super(productId, name, category, sellingPrice, stockQuantity);
        this.warrantyPeriodMonths = warrantyPeriodMonths;
    }

    public int getWarrantyPeriodMonths() { return warrantyPeriodMonths; }
    public void setWarrantyPeriodMonths(int warrantyPeriodMonths) { this.warrantyPeriodMonths = warrantyPeriodMonths; }

    @Override
    public String toString() {
        return super.toString() + (warrantyPeriodMonths > 0 ? String.format(" (warranty: %d months)", warrantyPeriodMonths) : "");
    }
}
