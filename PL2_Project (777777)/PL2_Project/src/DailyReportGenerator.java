import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Generates daily reports showing sales statistics for a specific date.
 */
public class DailyReportGenerator {
    private static final String REPORTS_DIR = "Reports";
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Generate a daily report for today's sales.
     * @param sales List of all sales (will filter by today's date)
     * @return The file path where report was saved, or null if error
     */
    public static String generateDailyReport(List<Sale> sales) {
        return generateDailyReport(sales, LocalDate.now());
    }

    /**
     * Generate a daily report for a specific date.
     * @param sales List of all sales (will filter by date)
     * @param date The date to generate report for
     * @return The file path where report was saved, or null if error
     */
    public static String generateDailyReport(List<Sale> sales, LocalDate date) {
        // Create Reports directory if it doesn't exist
        File reportsDir = new File(REPORTS_DIR);
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        String fileName = REPORTS_DIR + File.separator + "DailyReport_" + date.format(dateFormatter) + ".txt";
        
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            // Filter sales for the specified date
            List<Sale> dailySales = new java.util.ArrayList<>();
            for (Sale s : sales) {
                if (s.getDate().toLocalDate().equals(date)) {
                    dailySales.add(s);
                }
            }

            // Header
            pw.println("========================================");
            pw.println("      DAILY SALES REPORT");
            pw.println("========================================");
            pw.println("Date: " + date.format(dateFormatter));
            pw.println("Generated: " + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.println("----------------------------------------");

            // Summary statistics
            int totalSales = dailySales.size();
            double totalRevenue = dailySales.stream().mapToDouble(Sale::calculateTotal).sum();
            double totalDiscounts = dailySales.stream().mapToDouble(Sale::calculateDiscountAmount).sum();
            int totalItemsSold = dailySales.stream()
                    .flatMap(s -> s.getItems().stream())
                    .mapToInt(SaleItem::getQuantity)
                    .sum();

            pw.println("SUMMARY:");
            pw.println("  Total Sales: " + totalSales);
            pw.println("  Total Items Sold: " + totalItemsSold);
            pw.println("  Total Revenue: " + String.format("%.2f", totalRevenue));
            pw.println("  Total Discounts Given: " + String.format("%.2f", totalDiscounts));
            pw.println("  Net Revenue: " + String.format("%.2f", totalRevenue));
            pw.println("----------------------------------------");

            // Top products sold
            Map<String, Integer> productCounts = new HashMap<>();
            for (Sale sale : dailySales) {
                for (SaleItem item : sale.getItems()) {
                    String productId = item.getProduct().getProductId();
                    productCounts.put(productId, productCounts.getOrDefault(productId, 0) + item.getQuantity());
                }
            }
            
            if (!productCounts.isEmpty()) {
                pw.println("TOP PRODUCTS SOLD:");
                java.util.List<java.util.Map.Entry<String, Integer>> sortedProducts = new java.util.ArrayList<>(productCounts.entrySet());
                sortedProducts.sort((a, b) -> b.getValue().compareTo(a.getValue()));
                int limit = Math.min(10, sortedProducts.size());
                for (int i = 0; i < limit; i++) {
                    java.util.Map.Entry<String, Integer> entry = sortedProducts.get(i);
                    pw.println("  " + entry.getKey() + ": " + entry.getValue() + " units");
                }
                pw.println("----------------------------------------");
            }

            // Sales details - with full item information
            pw.println("SALES DETAILS:");
            if (dailySales.isEmpty()) {
                pw.println("  No sales recorded for this date.");
            } else {
                for (Sale sale : dailySales) {
                    pw.println("  Sale ID: " + sale.getSaleId());
                    pw.println("    Time: " + sale.getDate().format(timeFormatter));
                    if (sale.getCustomer() != null) {
                        pw.println("    Customer ID: " + sale.getCustomer().getCustomerId());
                        pw.println("    Customer Name: " + sale.getCustomer().getName());
                        if (sale.getCustomer().getPhone() != null && !sale.getCustomer().getPhone().isEmpty()) {
                            pw.println("    Customer Phone: " + sale.getCustomer().getPhone());
                        }
                    } else {
                        pw.println("    Customer: Walk-in");
                    }
                    pw.println("    Items (" + sale.getItems().size() + "):");
                    for (SaleItem item : sale.getItems()) {
                        pw.println("      - " + item.getProduct().getProductId() + " | " + 
                                item.getProduct().getName() + " | Qty: " + item.getQuantity() + 
                                " | Price: " + String.format("%.2f", item.getPriceAtSale()) + 
                                " | Subtotal: " + String.format("%.2f", item.getSubtotal()));
                    }
                    pw.println("    Subtotal: " + String.format("%.2f", sale.calculateSubtotal()));
                    if (sale.getDiscountPercent() > 0) {
                        pw.println("    Discount: " + sale.getDiscountPercent() + "%");
                        pw.println("    Discount Amount: " + String.format("%.2f", sale.calculateDiscountAmount()));
                        if (!sale.getPromotionCode().isEmpty()) {
                            pw.println("    Promotion Code: " + sale.getPromotionCode());
                        }
                    }
                    pw.println("    Total: " + String.format("%.2f", sale.calculateTotal()));
                    if (sale.getPayment() != null) {
                        pw.println("    Payment: " + sale.getPayment().toString());
                    }
                    pw.println("    ---");
                }
            }

            pw.println("========================================");
            pw.println("End of Report");
            pw.println("========================================");
            
            return fileName;
        } catch (Exception e) {
            System.out.println("Error generating daily report: " + e.getMessage());
            return null;
        }
    }
}

