import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SaleRepository {
    private final String FILE = "Sales.txt";
    private final List<Sale> sales = new ArrayList<>();
    private final DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public SaleRepository() {
        // loading requires productRepo & saleItemRepo to attach items; so we provide loadWithDependencies below
    }

    public List<Sale> getAll() {
        return new ArrayList<>(sales);
    }

    /**
     * Search sales by sale id (partial, case-insensitive match).
     */
    public List<Sale> searchBySaleId(String query) {
        if (query == null || query.isBlank()) return getAll();
        String q = query.trim().toLowerCase();
        List<Sale> out = new ArrayList<>();
        for (Sale s : sales) {
            if (s.getSaleId() != null && s.getSaleId().toLowerCase().contains(q)) out.add(s);
        }
        return out;
    }

    public void addSale(Sale s) {
        if (s == null) return;
        sales.add(s);
        saveToFile();
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            for (Sale s : sales) {
                // saleId,isoDateTime,customerName
                String cust = s.getCustomer() != null ? s.getCustomer().getName() : "";
                pw.println(s.getSaleId() + "," + s.getDate().format(dtf) + "," + cust);
            }
        } catch (Exception e) {
            System.out.println("Error saving sales: " + e.getMessage());
        }
    }

    /**
     * Load sales and attach saleItems from saleItemRepo.
     *
     * @param productRepo product repository (to resolve products inside items)
     * @param saleItemRepo saleItem repository (used to load items and map to saleId)
     */
    public void loadFromFileWithDependencies(ProductRepository productRepo, SaleItemRepository saleItemRepo) {
        sales.clear();
        File f = new File(FILE);
        if (!f.exists()) {
            saveToFile();
            return;
        }

        Map<String, Sale> mapById = new HashMap<>();
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 2) continue;
                String saleId = parts[0];
                LocalDateTime dt = LocalDateTime.now();
                try { dt = LocalDateTime.parse(parts[1], dtf); } catch (Exception ignored) {}
                String custName = parts.length >= 3 ? parts[2] : "";
                Sale s = new Sale(saleId);
                // override date to the parsed one:
                // There is no setter for date in original Sale class; if needed, you can add a setter or use reflection.
                // For compatibility, we assume Sale has a setter or overloaded constructor. If not, you can ignore exact date restore.
                // Here we attempt to set via reflection if setter not present:
                try {
                    java.lang.reflect.Field dateField = Sale.class.getDeclaredField("date");
                    dateField.setAccessible(true);
                    dateField.set(s, dt);
                } catch (Exception ex) {
                    // ignore if cannot set
                }

                if (!custName.isEmpty()) {
                    Customer c = new Customer(0, custName, "");
                    s.setCustomer(c);
                }

                sales.add(s);
                mapById.put(saleId, s);
            }
        } catch (Exception e) {
            System.out.println("Error loading sales: " + e.getMessage());
        }

        // load sale items and attach to sales
        List<SaleItemRepository.SaleItemRecord> records = saleItemRepo.loadFromFile(productRepo);
        for (SaleItemRepository.SaleItemRecord rec : records) {
            String saleId = rec.getSaleId();
            // Skip records with empty / missing saleId (old data that was saved without saleId)
            if (saleId == null || saleId.isBlank()) {
                continue;
            }
            Sale target = mapById.get(saleId);
            if (target != null) {
                // attach sale item to sale
                target.getItems().add(rec.getSaleItem());
            } else {
                System.out.println("Warning: sale item for unknown saleId: " + saleId);
            }
        }
    }
}
