// Sale.java
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private String saleId;
    private LocalDateTime date;
    private Customer customer; // optional
    private List<SaleItem> items = new ArrayList<>();
    private Payment payment;
    private double discountPercent = 0.0; // discount percentage (0-100)
    private String promotionCode = ""; // optional promotion code

    public Sale(String saleId) {
        this.saleId = saleId;
        this.date = LocalDateTime.now();
    }

    public String getSaleId() { return saleId; }
    public LocalDateTime getDate() { return date; }
    public Customer getCustomer() { return customer; }
    public List<SaleItem> getItems() { return items; }
    public Payment getPayment() { return payment; }
    public double getDiscountPercent() { return discountPercent; }
    public String getPromotionCode() { return promotionCode; }

    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public void setDiscountPercent(double discountPercent) {
        if (discountPercent < 0) discountPercent = 0;
        if (discountPercent > 100) discountPercent = 100;
        this.discountPercent = discountPercent;
    }
    public void setPromotionCode(String promotionCode) {
        this.promotionCode = promotionCode != null ? promotionCode : "";
    }

    // add item (product must be validated by Inventory before finalizing the sale)
    public void addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) throw new IllegalArgumentException("Invalid product/quantity");
        items.add(new SaleItem(product, quantity));
    }

    public double calculateSubtotal() {
        double total = 0.0;
        for (SaleItem it : items) total += it.getSubtotal();
        return total;
    }

    public double calculateDiscountAmount() {
        return calculateSubtotal() * discountPercent / 100.0;
    }

    public double calculateTotal() {
        return calculateSubtotal() - calculateDiscountAmount();
    }

    // simple discount example (override or extend as needed)
    public double applyDiscount(double percent) {
        setDiscountPercent(percent);
        return calculateTotal();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Sale %s at %s\n", saleId, date));
        for (SaleItem it : items) sb.append("  - ").append(it).append("\n");
        sb.append(String.format("Total: %.2f\n", calculateTotal()));
        if (payment != null) sb.append("Payment: ").append(payment).append("\n");
        return sb.toString();
    }
}
