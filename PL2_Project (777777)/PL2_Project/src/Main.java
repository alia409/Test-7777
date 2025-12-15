
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // 1) Load repositories (file-based persistence)
        CategoryRepository categoryRepo = new CategoryRepository();
        ProductRepository productRepo = new ProductRepository();
        StockRepository stockRepo = new StockRepository();
        SaleRepository saleRepo = new SaleRepository();
        SaleItemRepository saleItemRepo = new SaleItemRepository();
        CustomerRepository customerRepo = new CustomerRepository();

        // 2) Ensure we have some sample products and categories, and persist them
        ensureSampleData(categoryRepo, productRepo);

        // 3) Apply stock from file -> product objects (for any existing data)
        stockRepo.applyToProducts(productRepo.getAll());

        // 4) Prepare inventory and load products
        Inventory inventory = new Inventory();
        for (Product p : productRepo.getAll()) {
            inventory.addProduct(p);
        }

        // 5) Load existing sales (if any) and attach items
        saleRepo.loadFromFileWithDependencies(productRepo, saleItemRepo);
        
        // 6) Build GUI through GUI class (all UI and operations are encapsulated there)
        GUI gui = new GUI(categoryRepo, productRepo, stockRepo, saleRepo, saleItemRepo, customerRepo, inventory);
        Stage stage = primaryStage;
        stage.setTitle("Hypermarket System");
        stage.setScene(gui.buildMainScene(stage));
        stage.show();
    }

    /**
     * Helper: add some demo categories and products and write them to text files
     * using CategoryRepository and ProductRepository.
     */
    private static void ensureSampleData(CategoryRepository categoryRepo,
                                         ProductRepository productRepo) {
        // Make sure categories exist (this writes to Categories.txt)
        categoryRepo.add(Category.DRINKS);
        categoryRepo.add(Category.SNACKS);
        categoryRepo.add(Category.DAIRY);

        // Add sample products only if they are not already in Products.txt
        if (productRepo.findById("P101") == null) {
            Product pepsi = new NonPerishableProduct(
                    "P101",
                    "Pepsi 330ml",
                    Category.DRINKS,
                    10.0,
                    100
            );
            productRepo.addProduct(pepsi); // writes to Products.txt
        }

        if (productRepo.findById("P202") == null) {
            Product chips = new NonPerishableProduct(
                    "P202",
                    "Chipsy Large",
                    Category.SNACKS,
                    15.0,
                    80
            );
            productRepo.addProduct(chips);
        }

        if (productRepo.findById("P303") == null) {
            Product milk = new PerishableProduct(
                    "P303",
                    "Fresh Milk 1L",
                    Category.DAIRY,
                    25.0,
                    60,
                    java.time.LocalDate.now().plusDays(30)
            );
            productRepo.addProduct(milk);
        }
    }

}
