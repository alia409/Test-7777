import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CustomerRepository {
    private final String FILE = "Customers.txt";
    private final List<Customer> customers = new ArrayList<>();

    public CustomerRepository() {
        loadFromFile();
    }

    public List<Customer> getAll() {
        return new ArrayList<>(customers);
    }

    /**
     * Search customers by a given column name and query string.
     * If column is "All" then search across all customer fields.
     */
    public List<Customer> searchByColumn(String column, String query) {
        if (query == null || query.isBlank()) return getAll();
        String q = query.trim().toLowerCase();
        List<Customer> out = new ArrayList<>();
        for (Customer c : customers) {
            boolean matched = false;
            switch (column == null ? "All" : column) {
                case "Customer ID":
                    matched = String.valueOf(c.getCustomerId()).toLowerCase().contains(q);
                    break;
                case "Name":
                    matched = c.getName() != null && c.getName().toLowerCase().contains(q);
                    break;
                case "Phone":
                    matched = c.getPhone() != null && c.getPhone().toLowerCase().contains(q);
                    break;
                case "Email":
                    matched = c.getEmail() != null && c.getEmail().toLowerCase().contains(q);
                    break;
                case "Address":
                    matched = c.getAddress() != null && c.getAddress().toLowerCase().contains(q);
                    break;
                case "All":
                default:
                    if (String.valueOf(c.getCustomerId()).toLowerCase().contains(q)) matched = true;
                    if (!matched && c.getName() != null && c.getName().toLowerCase().contains(q)) matched = true;
                    if (!matched && c.getPhone() != null && c.getPhone().toLowerCase().contains(q)) matched = true;
                    if (!matched && c.getEmail() != null && c.getEmail().toLowerCase().contains(q)) matched = true;
                    if (!matched && c.getAddress() != null && c.getAddress().toLowerCase().contains(q)) matched = true;
                    break;
            }
            if (matched) out.add(c);
        }
        return out;
    }

    public Customer findById(int id) {
        for (Customer c : customers) {
            if (c.getCustomerId() == id) return c;
        }
        return null;
    }

    /**
     * Find a customer by matching provided identifiers.
     * If a field is empty, it is ignored.
     */
    public Customer findByIdentifiers(String name, String email, String phone) {
        for (Customer c : customers) {
            boolean match = true;
            if (name != null && !name.isBlank()) {
                match &= name.equalsIgnoreCase(c.getName());
            }
            if (email != null && !email.isBlank()) {
                match &= email.equalsIgnoreCase(c.getEmail());
            }
            if (phone != null && !phone.isBlank()) {
                match &= phone.equalsIgnoreCase(c.getPhone());
            }
            if (match) return c;
        }
        return null;
    }

    public Customer addOrUpdate(Customer c) {
        if (c == null) return null;
        // if id is 0, assign new
        if (c.getCustomerId() == 0) {
            int newId = generateNewId();
            // create new Customer instance with new id but same data
            c = new Customer(newId, c.getName(), c.getPhone(), c.getEmail(), c.getAddress());
        }
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getCustomerId() == c.getCustomerId()) {
                customers.set(i, c);
                saveToFile();
                return c;
            }
        }
        customers.add(c);
        saveToFile();
        return c;
    }

    private int generateNewId() {
        int max = 0;
        for (Customer c : customers) {
            if (c.getCustomerId() > max) max = c.getCustomerId();
        }
        return max + 1;
    }

    public void loadFromFile() {
        customers.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            saveToFile();
            return;
        }
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                // id,name,phone,email,address
                if (parts.length < 3) continue;
                int id = 0;
                try { id = Integer.parseInt(parts[0]); } catch (Exception ignored) {}
                String name = parts.length >= 2 ? parts[1] : "";
                String phone = parts.length >= 3 ? parts[2] : "";
                String email = parts.length >= 4 ? parts[3] : "";
                String address = parts.length >= 5 ? parts[4] : "";
                customers.add(new Customer(id, name, phone, email, address));
            }
        } catch (Exception e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Customer c : customers) {
                // id,name,phone,email,address
                pw.println(c.getCustomerId() + "," +
                        c.getName() + "," +
                        c.getPhone() + "," +
                        c.getEmail() + "," +
                        c.getAddress());
            }
        } catch (Exception e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }
}





