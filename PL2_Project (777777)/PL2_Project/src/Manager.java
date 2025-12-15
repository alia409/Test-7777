// Manager.java
import java.util.List;

public class Manager {
    private int managerId;
    private String name;
    private double salary;
    private Inventory inventory;

    public Manager(int managerId, String name, double salary, Inventory inventory) {
        this.managerId = managerId;
        this.name = name;
        this.salary = salary;
        this.inventory = inventory;
    }

    public void addProduct(Product p) {
        inventory.addProduct(p);
    }

    public boolean updatePrice(String productId, double newPrice) {
        var opt = inventory.findProductById(productId);
        if (opt.isEmpty()) return false;
        opt.get().setSellingPrice(newPrice);
        return true;
    }

    public void checkInventory() {
        inventory.displayAllProducts();
    }

    public void generateReports() {
        System.out.println("=== Reports ===");
        System.out.printf("Total Revenue: %.2f%n", inventory.getTotalRevenue());
        Product most = inventory.getMostSoldProduct();
        System.out.println("Most sold product: " + (most != null ? most.getName() : "N/A"));
        List<Product> low = inventory.findLowStock(5);
        System.out.println("Low stock products:");
        for (Product p : low) System.out.println(" - " + p);
        List<PerishableProduct> near = inventory.getProductsNearExpiry(7);
        System.out.println("Near expiry products (7 days):");
        for (PerishableProduct pp : near) System.out.println(" - " + pp);
    }

    // Additional manager operations...
}
