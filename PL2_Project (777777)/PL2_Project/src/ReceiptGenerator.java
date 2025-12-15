import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;

/**
 * Generates formatted receipts for sales and saves them to text files.
 */
public class ReceiptGenerator {
    private static final String RECEIPTS_DIR = "Receipts";
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Generate and save a receipt for a sale.
     * @param sale The sale to generate receipt for
     * @return The file path where receipt was saved, or null if error
     */
    public static String generateReceipt(Sale sale) {
        // Create Receipts directory if it doesn't exist
        File receiptsDir = new File(RECEIPTS_DIR);
        if (!receiptsDir.exists()) {
            receiptsDir.mkdirs();
        }

        String fileName = RECEIPTS_DIR + File.separator + "Receipt_" + sale.getSaleId() + ".txt";
        
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            // Header
            pw.println("========================================");
            pw.println("      HYPERMARKET RECEIPT");
            pw.println("========================================");
            pw.println("Receipt ID: " + sale.getSaleId());
            pw.println("Date: " + sale.getDate().format(dateFormatter));
            pw.println("----------------------------------------");
            
            // Customer info - detailed
            if (sale.getCustomer() != null) {
                pw.println("Customer ID: " + sale.getCustomer().getCustomerId());
                pw.println("Customer Name: " + sale.getCustomer().getName());
                if (sale.getCustomer().getPhone() != null && !sale.getCustomer().getPhone().isEmpty()) {
                    pw.println("Phone: " + sale.getCustomer().getPhone());
                }
                if (sale.getCustomer().getEmail() != null && !sale.getCustomer().getEmail().isEmpty()) {
                    pw.println("Email: " + sale.getCustomer().getEmail());
                }
                if (sale.getCustomer().getAddress() != null && !sale.getCustomer().getAddress().isEmpty()) {
                    pw.println("Address: " + sale.getCustomer().getAddress());
                }
            } else {
                pw.println("Customer: Walk-in");
            }
            pw.println("----------------------------------------");
            
            // Items - detailed information
            pw.println("Items:");
            pw.println(String.format("%-12s %-25s %6s %10s %10s", "Product ID", "Product Name", "Qty", "Unit Price", "Subtotal"));
            pw.println("----------------------------------------");
            for (SaleItem item : sale.getItems()) {
                String productId = item.getProduct().getProductId();
                String productName = item.getProduct().getName();
                if (productName.length() > 25) productName = productName.substring(0, 22) + "...";
                pw.println(String.format("%-12s %-25s %6d %10.2f %10.2f",
                        productId,
                        productName,
                        item.getQuantity(),
                        item.getPriceAtSale(),
                        item.getSubtotal()));
            }
            pw.println("----------------------------------------");
            
            // Totals
            double subtotal = sale.calculateSubtotal();
            double discount = sale.calculateDiscountAmount();
            double total = sale.calculateTotal();
            
            pw.println(String.format("%-20s %26.2f", "Subtotal:", subtotal));
            if (discount > 0) {
                pw.println(String.format("%-20s %26.2f", "Discount (" + sale.getDiscountPercent() + "%):", -discount));
                if (!sale.getPromotionCode().isEmpty()) {
                    pw.println("Promotion Code: " + sale.getPromotionCode());
                }
            }
            pw.println("----------------------------------------");
            pw.println(String.format("%-20s %26.2f", "TOTAL:", total));
            
            // Payment info
            if (sale.getPayment() != null) {
                pw.println("----------------------------------------");
                pw.println("Payment: " + sale.getPayment().toString());
            }
            
            pw.println("========================================");
            pw.println("Thank you for your purchase!");
            pw.println("========================================");
            
            return fileName;
        } catch (Exception e) {
            System.out.println("Error generating receipt: " + e.getMessage());
            return null;
        }
    }
}

