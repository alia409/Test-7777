// Customer.java
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private String address;
    private List<Sale> salesHistory = new ArrayList<>();

    public Customer(int customerId, String name, String phone) {
        this(customerId, name, phone, "", "");
    }

    public Customer(int customerId, String name, String phone, String email, String address) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public List<Sale> getSalesHistory() { return salesHistory; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }

    public void addSaleToHistory(Sale sale) {
        if (sale != null) salesHistory.add(sale);
    }

    @Override
    public String toString() {
        return String.format("Customer %d: %s, Phone: %s, Email: %s, Address: %s",
                customerId, name, phone, email, address);
    }
}
