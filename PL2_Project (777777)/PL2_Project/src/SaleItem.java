// SaleItem.java
public class SaleItem {
    private int itemId;
    private Product product;
    private int quantity;
    private double priceAtSale; // unit price at time of sale

    private static int idCounter = 1;

    public SaleItem(Product product, int quantity) {
        this.itemId = idCounter++;
        this.product = product;
        this.quantity = quantity;
        this.priceAtSale = product.getSellingPrice();
    }

    public int getItemId() { return itemId; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getPriceAtSale() { return priceAtSale; }

    public double getSubtotal() {
        return priceAtSale * quantity;
    }

    @Override
    public String toString() {
        return String.format("%s x%d -> %.2f", product.getName(), quantity, getSubtotal());
    }
}
