// PerishableProduct.java
import java.time.LocalDate;

public class PerishableProduct extends Product {
    private LocalDate expirationDate;

    public PerishableProduct(String productId, String name, Category category, double sellingPrice, int stockQuantity, LocalDate expirationDate) {
        super(productId, name, category, sellingPrice, stockQuantity);
        this.expirationDate = expirationDate;
    }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public boolean isExpired() {
        return expirationDate != null && LocalDate.now().isAfter(expirationDate);
    }

    public boolean isNearExpiry(int daysThreshold) {
        if (expirationDate == null) return false;
        return !isExpired() && !LocalDate.now().isAfter(expirationDate.minusDays(daysThreshold));
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" (expires: %s)", expirationDate);
    }
}
