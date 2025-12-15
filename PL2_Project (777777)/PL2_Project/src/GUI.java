import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * GUI class encapsulates all JavaFX user-interface logic and operations.
 * It uses the repositories and inventory to perform actions like
 * showing products, showing sales, and running demo sales.
 */
public class GUI {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final StockRepository stockRepository;
    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final CustomerRepository customerRepository;
    private final Inventory inventory;

    // tables for tabular display
    private TableView<Product> productsTable;
    private TableView<Sale> salesTable;
    private TableView<Customer> customersTable;

    // UI elements used for theming (dark/light mode)
    private BorderPane root;
    private VBox leftMenu;
    private VBox centerContent;
    private HBox topBar;
    private TextArea outputArea;
    private Label lblProdSection;
    private Label lblSaleSection;
    private Label title;
    private Button btnToggleTheme;
    private Button btnShowProducts;
    private Button btnShowSales;
    private Button btnShowCustomers;
    private Button btnOffers;
    private Button btnGenerateReceipt;
    private Button btnDailyReport;
    private Button btnExit;

    private boolean darkMode = true;

    // pending items for the current sale (user can add multiple products)
    private java.util.List<PendingItem> currentSaleItems = new java.util.ArrayList<>();

    public GUI(CategoryRepository categoryRepository,
               ProductRepository productRepository,
               StockRepository stockRepository,
               SaleRepository saleRepository,
               SaleItemRepository saleItemRepository,
               CustomerRepository customerRepository,
               Inventory inventory) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.stockRepository = stockRepository;
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.customerRepository = customerRepository;
        this.inventory = inventory;
    }

    /**
     * Build and return the main scene for the application.
     */
    public Scene buildMainScene(Stage primaryStage) {
        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        // load offers from file so they persist across runs
        OffersManager.loadFromFile();

        // --- Product controls ---
        lblProdSection = new Label("Add / Manage Products");
        TextField tfProdId = new TextField();
        tfProdId.setPromptText("Product ID (e.g., P500)");
        TextField tfProdName = new TextField();
        tfProdName.setPromptText("Name");
        TextField tfProdCategory = new TextField();
        tfProdCategory.setPromptText("Category (e.g., DRINKS)");
        TextField tfProdPrice = new TextField();
        tfProdPrice.setPromptText("Price");
        TextField tfProdQty = new TextField();
        tfProdQty.setPromptText("Initial stock qty");
        Button btnAddProduct = new Button("Add Product");
        btnAddProduct.setOnAction(e ->
                addProductFromForm(tfProdId, tfProdName, tfProdCategory, tfProdPrice, tfProdQty, outputArea)
        );
        HBox productFormRow1 = new HBox(5, tfProdId, tfProdName, tfProdCategory);
        HBox productFormRow2 = new HBox(5, tfProdPrice, tfProdQty, btnAddProduct);

        // --- Sale controls ---
        lblSaleSection = new Label("Create Sale");
        TextField tfSaleId = new TextField();
        tfSaleId.setPromptText("Sale ID (optional, auto if empty)");
        TextField tfCustomerName = new TextField();
        tfCustomerName.setPromptText("Customer name");
        TextField tfCustomerPhone = new TextField();
        tfCustomerPhone.setPromptText("Customer phone");
        TextField tfCustomerEmail = new TextField();
        tfCustomerEmail.setPromptText("Customer email");
        TextField tfCustomerAddress = new TextField();
        tfCustomerAddress.setPromptText("Customer address");
        TextField tfSaleProductId = new TextField();
        tfSaleProductId.setPromptText("Product ID");
        TextField tfSaleQty = new TextField();
        tfSaleQty.setPromptText("Quantity");
        TextField tfDiscountPercent = new TextField();
        tfDiscountPercent.setPromptText("Discount % (0-100)");
        TextField tfPromotionCode = new TextField();
        tfPromotionCode.setPromptText("Promotion Code (optional)");
        Button btnAddItem = new Button("Add Item");
        btnAddItem.setOnAction(e ->
                addItemToCurrentSale(tfSaleProductId, tfSaleQty, outputArea)
        );
        Button btnMakeSale = new Button("Make Sale");
        btnMakeSale.setOnAction(e ->
                makeSaleFromForm(tfSaleId, tfCustomerName, tfCustomerPhone, tfCustomerEmail, tfCustomerAddress,
                        tfSaleProductId, tfSaleQty, tfDiscountPercent, tfPromotionCode, outputArea)
        );
        HBox saleFormRow1 = new HBox(5, tfSaleId, tfCustomerName, tfCustomerPhone);
        HBox saleFormRow2 = new HBox(5, tfCustomerEmail, tfCustomerAddress);
        HBox saleFormRow3 = new HBox(5, tfSaleProductId, tfSaleQty, btnAddItem);
        HBox saleFormRow4 = new HBox(5, tfDiscountPercent, tfPromotionCode, btnMakeSale);

        // --- Navigation / actions ---
        btnShowProducts = new Button("Show Products");
        btnShowSales = new Button("Show Sales");
        btnShowCustomers = new Button("Show Customers");
        btnOffers = new Button("Offers");
        btnGenerateReceipt = new Button("Print Receipt");
        btnDailyReport = new Button("Daily Report");
        btnExit = new Button("Exit");
        // Set same preferred width for all side buttons
        double sideButtonWidth = 160;
        btnShowProducts.setPrefWidth(sideButtonWidth);
        btnShowSales.setPrefWidth(sideButtonWidth);
        btnShowCustomers.setPrefWidth(sideButtonWidth);
        btnOffers.setPrefWidth(sideButtonWidth);
        btnGenerateReceipt.setPrefWidth(sideButtonWidth);
        btnDailyReport.setPrefWidth(sideButtonWidth);
        btnToggleTheme = new Button(darkMode ? "Light" : "Dark");
        btnToggleTheme.setPrefWidth(sideButtonWidth);
        btnExit.setPrefWidth(sideButtonWidth);
        btnExit.setOnAction(e -> primaryStage.close());

        btnOffers.setOnAction(e -> openOffersWindow());

        // --- Styling for buttons ---
        String primaryButtonStyle = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;";
        String secondaryButtonStyle = "-fx-background-color: #111827; -fx-text-fill: #e5e7eb; -fx-font-weight: normal;"
                + "-fx-background-radius: 6; -fx-padding: 6 12 6 12; -fx-border-color: #374151; -fx-border-radius: 6;";

        applyButtonStyleWithHover(btnAddProduct, primaryButtonStyle,
                "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"
                        + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        applyButtonStyleWithHover(btnMakeSale, primaryButtonStyle,
                "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"
                        + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        // Side button styles will be applied in applyTheme() based on current mode
        applyButtonStyleWithHover(btnExit,
                "-fx-background-color: #b91c1c; -fx-text-fill: white; -fx-font-weight: bold;"
                        + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;",
                "-fx-background-color: #991b1b; -fx-text-fill: white; -fx-font-weight: bold;"
                        + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;");

        // --- Tabular views (tables) ---
        createTables();

        // Build per-tab search controls and wrap table into a VBox so we can show a search bar above each table.
        // Products search
        ComboBox<String> cbProdCols = new ComboBox<>(FXCollections.observableArrayList(
                "Product ID", "Name", "Category", "Price", "Stock Qty", "All"));
        cbProdCols.setValue("All");
        TextField tfProdSearch = new TextField();
        tfProdSearch.setPromptText("Search products");
        Button btnProdSearch = new Button("Search");
        Button btnProdClear = new Button("Clear");
        HBox prodSearchBar = new HBox(6, cbProdCols, tfProdSearch, btnProdSearch, btnProdClear);

        // Sales search (by Sale ID)
        TextField tfSaleSearch = new TextField();
        tfSaleSearch.setPromptText("Search by Sale ID");
        Button btnSaleSearch = new Button("Search");
        Button btnSaleClear = new Button("Clear");
        HBox saleSearchBar = new HBox(6, tfSaleSearch, btnSaleSearch, btnSaleClear);

        // Customers search
        ComboBox<String> cbCustCols = new ComboBox<>(FXCollections.observableArrayList(
                "Customer ID", "Name", "Phone", "Email", "Address", "All"));
        cbCustCols.setValue("All");
        TextField tfCustSearch = new TextField();
        tfCustSearch.setPromptText("Search customers");
        Button btnCustSearch = new Button("Search");
        Button btnCustClear = new Button("Clear");
        HBox custSearchBar = new HBox(6, cbCustCols, tfCustSearch, btnCustSearch, btnCustClear);

        // Wrap tables with their search bars
        VBox prodBox = new VBox(8, prodSearchBar, productsTable);
        VBox salesBox = new VBox(8, saleSearchBar, salesTable);
        VBox custBox = new VBox(8, custSearchBar, customersTable);

        Tab tabProducts = new Tab("Products", prodBox);
        Tab tabSales = new Tab("Sales", salesBox);
        Tab tabCustomers = new Tab("Customers", custBox);
        tabProducts.setClosable(false);
        tabSales.setClosable(false);
        tabCustomers.setClosable(false);

        TabPane tabPane = new TabPane(tabProducts, tabSales, tabCustomers);

        // wire top-left buttons to update tables and switch tabs
        btnShowProducts.setOnAction(e -> {
            showProducts();
            tabPane.getSelectionModel().select(tabProducts);
        });
        btnShowSales.setOnAction(e -> {
            showSales();
            tabPane.getSelectionModel().select(tabSales);
        });
        btnShowCustomers.setOnAction(e -> {
            showCustomers();
            tabPane.getSelectionModel().select(tabCustomers);
        });

        btnGenerateReceipt.setOnAction(e -> generateReceiptForSelectedSale(outputArea));
        btnDailyReport.setOnAction(e -> generateDailyReport(outputArea));

        // Search button behaviors
        btnProdSearch.setOnAction(e -> {
            String col = cbProdCols.getValue();
            java.util.List<Product> results = productRepository.searchByColumn(col, tfProdSearch.getText());
            productsTable.setItems(FXCollections.observableArrayList(results));
        });
        btnProdClear.setOnAction(e -> {
            tfProdSearch.clear();
            showProducts();
        });

        btnSaleSearch.setOnAction(e -> {
            java.util.List<Sale> results = saleRepository.searchBySaleId(tfSaleSearch.getText());
            salesTable.setItems(FXCollections.observableArrayList(results));
        });
        btnSaleClear.setOnAction(e -> {
            tfSaleSearch.clear();
            showSales();
        });

        btnCustSearch.setOnAction(e -> {
            String col = cbCustCols.getValue();
            java.util.List<Customer> results = customerRepository.searchByColumn(col, tfCustSearch.getText());
            customersTable.setItems(FXCollections.observableArrayList(results));
        });
        btnCustClear.setOnAction(e -> {
            tfCustSearch.clear();
            showCustomers();
        });

        // refresh tables whenever user clicks a tab header
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == tabProducts) {
                showProducts();
            } else if (newTab == tabSales) {
                showSales();
            } else if (newTab == tabCustomers) {
                showCustomers();
            }
        });

        // --- Layout: top bar, left menu, center content ---
        title = new Label("Hypermarket Manager");
        topBar = new HBox(title);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12, 16, 12, 16));

        btnToggleTheme = new Button(darkMode ? "Light" : "Dark");
        // Toggle button style will be applied in applyTheme() based on current mode
        btnToggleTheme.setOnAction(e -> {
            darkMode = !darkMode;
            btnToggleTheme.setText(darkMode ? "Light" : "Dark");
            applyTheme();
        });

        leftMenu = new VBox(8, btnShowProducts, btnShowSales, btnShowCustomers, btnOffers,
            new Separator(), btnGenerateReceipt, btnDailyReport,
            new Separator(), btnToggleTheme, new Separator(), btnExit);
        leftMenu.setPadding(new Insets(12));

        centerContent = new VBox(10,
                lblProdSection,
                productFormRow1,
                productFormRow2,
                new Separator(),
                lblSaleSection,
                saleFormRow1,
                saleFormRow2,
                saleFormRow3,
                saleFormRow4,
                new Separator(),
                tabPane,
                new Separator(),
                outputArea
        );
        centerContent.setPadding(new Insets(12));

        root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(leftMenu);
        root.setCenter(centerContent);

        Scene scene = new Scene(root, 900, 550);

        // apply initial theme (dark by default)
        applyTheme();

        return scene;
    }

    // ----- UI actions -----
    private void showProducts() {
        // Always reload from file to reflect any external changes
        productRepository.loadFromFile();
        ObservableList<Product> data = FXCollections.observableArrayList(productRepository.getAll());
        productsTable.setItems(data);
    }

    private void showSales() {
        ObservableList<Sale> data = FXCollections.observableArrayList(saleRepository.getAll());
        salesTable.setItems(data);
    }

    private void showCustomers() {
        ObservableList<Customer> data = FXCollections.observableArrayList(customerRepository.getAll());
        customersTable.setItems(data);
    }

    private void runDemoSales(TextArea outputArea) {
        outputArea.clear();
        outputArea.appendText("Running demo sales...\n");
        createDemoSales(outputArea);
    }

    // ----- Business operations used by GUI -----
    private void createTables() {
        // Products table
        productsTable = new TableView<>();
        productsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Product, String> colProdId = new TableColumn<>("Product ID");
        colProdId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        TableColumn<Product, String> colProdName = new TableColumn<>("Name");
        colProdName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Product, String> colProdCategory = new TableColumn<>("Category");
        colProdCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        TableColumn<Product, Double> colProdPrice = new TableColumn<>("Price");
        colProdPrice.setCellValueFactory(new PropertyValueFactory<>("sellingPrice"));
        TableColumn<Product, Integer> colProdStock = new TableColumn<>("Stock Qty");
        colProdStock.setCellValueFactory(new PropertyValueFactory<>("stockQuantity"));

        productsTable.getColumns().addAll(colProdId, colProdName, colProdCategory, colProdPrice, colProdStock);

        // Sales table
        salesTable = new TableView<>();
        salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Sale, String> colSaleId = new TableColumn<>("Sale ID");
        colSaleId.setCellValueFactory(new PropertyValueFactory<>("saleId"));
        TableColumn<Sale, String> colSaleCustomer = new TableColumn<>("Customer");
        colSaleCustomer.setCellValueFactory(cellData -> {
            Customer c = cellData.getValue().getCustomer();
            String name = (c != null) ? c.getName() : "N/A";
            return new javafx.beans.property.SimpleStringProperty(name);
        });
        TableColumn<Sale, Double> colSaleDiscount = new TableColumn<>("Discount %");
        colSaleDiscount.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getDiscountPercent()));
        TableColumn<Sale, Double> colSaleTotal = new TableColumn<>("Total");
        colSaleTotal.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().calculateTotal()));

        salesTable.getColumns().addAll(colSaleId, colSaleCustomer, colSaleDiscount, colSaleTotal);

        // Customers table
        customersTable = new TableView<>();
        customersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer, Integer> colCustId = new TableColumn<>("Customer ID");
        colCustId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        TableColumn<Customer, String> colCustName = new TableColumn<>("Name");
        colCustName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Customer, String> colCustPhone = new TableColumn<>("Phone");
        colCustPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Customer, String> colCustEmail = new TableColumn<>("Email");
        colCustEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Customer, String> colCustAddress = new TableColumn<>("Address");
        colCustAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        customersTable.getColumns().addAll(colCustId, colCustName, colCustPhone, colCustEmail, colCustAddress);

        // initial data
        styleTable(productsTable);
        styleTable(salesTable);
        styleTable(customersTable);
        showProducts();
        showSales();
        showCustomers();
    }
    private void addProductFromForm(TextField tfId,
                                    TextField tfName,
                                    TextField tfCategory,
                                    TextField tfPrice,
                                    TextField tfQty,
                                    TextArea outputArea) {
        String id = tfId.getText().trim();
        String name = tfName.getText().trim();
        String categoryText = tfCategory.getText().trim().toUpperCase();
        String priceText = tfPrice.getText().trim();
        String qtyText = tfQty.getText().trim();

        if (id.isEmpty() || name.isEmpty() || categoryText.isEmpty() || priceText.isEmpty() || qtyText.isEmpty()) {
            outputArea.appendText("Please fill product ID, name, category, price, and quantity.\n");
            return;
        }

        double price;
        int qty;
        try {
            price = Double.parseDouble(priceText);
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException ex) {
            outputArea.appendText("Invalid number for price or quantity.\n");
            return;
        }
        if (price <= 0) {
            outputArea.appendText("Price must be greater than 0.\n");
            return;
        }
        if (qty < 0) {
            outputArea.appendText("Quantity cannot be negative.\n");
            return;
        }

        Category category;
        try {
            category = Category.valueOf(categoryText);
        } catch (Exception ex) {
            category = Category.OTHER;
        }

        if (productRepository.findById(id) != null) {
            outputArea.appendText("Product with id " + id + " already exists. Updating it.\n");
        }

        Product newProd = new NonPerishableProduct(id, name, category, price, qty);
        productRepository.addProduct(newProd);
        inventory.addProduct(newProd);
        stockRepository.syncFromProducts(productRepository.getAll());
        productRepository.saveToFile();
        showProducts(); // Immediately update table

        outputArea.appendText("Product " + id + " added/updated successfully.\n");

        tfId.clear();
        tfName.clear();
        tfCategory.clear();
        tfPrice.clear();
        tfQty.clear();
    }

    private void makeSaleFromForm(TextField tfSaleId,
                                  TextField tfCustomerName,
                                  TextField tfCustomerPhone,
                                  TextField tfCustomerEmail,
                                  TextField tfCustomerAddress,
                                  TextField tfProductId,
                                  TextField tfQty,
                                  TextField tfDiscountPercent,
                                  TextField tfPromotionCode,
                                  TextArea outputArea) {
        String saleId = tfSaleId.getText().trim();
        String customerName = tfCustomerName.getText().trim();
        String customerPhone = tfCustomerPhone.getText().trim();
        String customerEmail = tfCustomerEmail.getText().trim();
        String customerAddress = tfCustomerAddress.getText().trim();
        String productId = tfProductId.getText().trim();
        String qtyText = tfQty.getText().trim();
        String discountText = tfDiscountPercent.getText().trim();
        String promotionCode = tfPromotionCode.getText().trim();

        if (saleId.isEmpty()) {
            saleId = "S" + System.currentTimeMillis();
        }

        Sale sale = new Sale(saleId);

        // Apply discount if provided
        if (!discountText.isEmpty()) {
            try {
                double discount = Double.parseDouble(discountText);
                sale.setDiscountPercent(discount);
                if (discount > 0) {
                    outputArea.appendText("Discount applied: " + discount + "%\n");
                }
            } catch (NumberFormatException ex) {
                outputArea.appendText("Invalid discount percentage. Using 0%.\n");
            }
        }

        // Apply promotion code if provided
        if (!promotionCode.isEmpty()) {
            sale.setPromotionCode(promotionCode);
            outputArea.appendText("Promotion code applied: " + promotionCode + "\n");
        }

        // find existing customer or create new one
        Customer customer = null;
        // require basic identifiers
        if (customerName.isEmpty() || customerEmail.isEmpty() || customerPhone.isEmpty()) {
            outputArea.appendText("Please enter customer name, email, and phone.\n");
            return;
        }

        customer = customerRepository.findByIdentifiers(customerName, customerEmail, customerPhone);
        if (customer == null) {
            // not exist yet: require full info (address) before creating
            if (customerAddress.isEmpty()) {
                outputArea.appendText("Customer not found. Please enter address to register this new customer, then click 'Make Sale' again.\n");
                return;
            }
            Customer temp = new Customer(0, customerName, customerPhone, customerEmail, customerAddress);
            customer = customerRepository.addOrUpdate(temp);
            outputArea.appendText("New customer created with id " + customer.getCustomerId() + ".\n");
        } else {
            // existing customer: optionally update stored contact info
            if (!customerPhone.isEmpty()) customer.setPhone(customerPhone);
            if (!customerEmail.isEmpty()) customer.setEmail(customerEmail);
            if (!customerAddress.isEmpty()) customer.setAddress(customerAddress);
            customerRepository.addOrUpdate(customer);
            outputArea.appendText("Existing customer found with id " + customer.getCustomerId() + ".\n");
        }
        sale.setCustomer(customer);

        // if user typed product/qty but did not click "Add Item", try to add it now
        if (!productId.isEmpty() || !qtyText.isEmpty()) {
            addItemToCurrentSale(tfProductId, tfQty, outputArea);
        }

        if (currentSaleItems.isEmpty()) {
            outputArea.appendText("Please add at least one product to the sale.\n");
            return;
        }

        // add all pending items to the Sale
        for (PendingItem pi : currentSaleItems) {
            addItemByProductId(sale, pi.productId, pi.quantity);
        }
        if (sale.getItems().isEmpty()) {
            outputArea.appendText("No valid items were added to the sale.\n");
            return;
        }
        // Apply active offers automatically before finalizing the sale
        java.util.List<String> appliedOffers = OffersManager.applyOffers(sale);
        for (String msg : appliedOffers) {
            outputArea.appendText("Offer applied: " + msg + "\n");
        }

        // try to finish sale (will validate stock and availability)
        if (!finishSale(sale, outputArea)) {
            return; // do not save or update files if sale failed
        }

        // update quantities in files after every successful sale
        stockRepository.syncFromProducts(productRepository.getAll());
        productRepository.saveToFile();
        saleRepository.saveToFile();
        // Always reload from file and update table immediately
        productRepository.loadFromFile();
        saleRepository.saveToFile();
        showProducts();
        showSales();

        double finalTotal = sale.calculateTotal();
        outputArea.appendText("Sale " + saleId + " created. Total: " + finalTotal + "\n");

        // Automatically generate receipt
        String receiptPath = ReceiptGenerator.generateReceipt(sale);
        if (receiptPath != null) {
            outputArea.appendText("Receipt saved to: " + receiptPath + "\n");
        }

        tfSaleId.clear();
        tfCustomerName.clear();
        tfCustomerPhone.clear();
        tfCustomerEmail.clear();
        tfCustomerAddress.clear();
        tfProductId.clear();
        tfQty.clear();
        tfDiscountPercent.clear();
        tfPromotionCode.clear();
        currentSaleItems.clear();
    }

    private void createDemoSales(TextArea outputArea) {
        outputArea.appendText("\n--- SALE #1 (Ahmed Ali) ---\n");
        Sale sale1 = new Sale("S1");
        sale1.setCustomer(new Customer(1, "Ahmed Ali", ""));
        addItemByProductId(sale1, "P101", 3);
        addItemByProductId(sale1, "P202", 1);
        if (finishSale(sale1, outputArea)) {
            outputArea.appendText("Sale #1 completed. Total: " + sale1.calculateTotal() + "\n");
        }

        outputArea.appendText("\n--- SALE #2 (Mona Hassan) ---\n");
        Sale sale2 = new Sale("S2");
        sale2.setCustomer(new Customer(2, "Mona Hassan", ""));
        addItemByProductId(sale2, "P303", 2);
        addItemByProductId(sale2, "P101", 1);
        if (finishSale(sale2, outputArea)) {
            outputArea.appendText("Sale #2 completed. Total: " + sale2.calculateTotal() + "\n");
        }

        // Sync stock and save products to files after demo sales
        stockRepository.syncFromProducts(productRepository.getAll());
        productRepository.saveToFile();

        outputArea.appendText("\nStock and products saved to files after demo sales.\n");

        // refresh tables
        showProducts();
        showSales();
    }

    private void addItemByProductId(Sale sale, String productId, int quantity) {
        Product p = productRepository.findById(productId);
        if (p == null) {
            System.out.println("Product with id " + productId + " not found. Skipping item.");
            return;
        }
        try {
            sale.addItem(p, quantity);
        } catch (IllegalArgumentException ex) {
            System.out.println("Could not add item " + productId + ": " + ex.getMessage());
        }
    }

    /**
     * Add a single product/quantity from the form into the pending items list.
     * This allows the user to buy more than one product in a single sale.
     */
    private void addItemToCurrentSale(TextField tfProductId,
                                      TextField tfQty,
                                      TextArea outputArea) {
        String productId = tfProductId.getText().trim();
        String qtyText = tfQty.getText().trim();

        if (productId.isEmpty() || qtyText.isEmpty()) {
            outputArea.appendText("Please fill product ID and quantity, then click 'Add Item'.\n");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
        } catch (NumberFormatException ex) {
            outputArea.appendText("Invalid quantity for item.\n");
            return;
        }
        if (qty <= 0) {
            outputArea.appendText("Quantity for item must be greater than 0.\n");
            return;
        }

        if (productRepository.findById(productId) == null) {
            outputArea.appendText("Product with id " + productId + " not found.\n");
            return;
        }

        currentSaleItems.add(new PendingItem(productId, qty));
        outputArea.appendText("Item added to sale: " + productId + " x" + qty + "\n");

        tfProductId.clear();
        tfQty.clear();
    }

    // Simple holder for items before we actually create a Sale
    private static class PendingItem {
        final String productId;
        final int quantity;

        PendingItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    /**
     * Finish a sale: validate stock/availability through Inventory, then persist.
     * Returns true if the sale was successfully processed, false otherwise.
     */
    private boolean finishSale(Sale sale, TextArea outputArea) {
        if (!inventory.processSale(sale)) {
            outputArea.appendText("Requested quantity is not available for one or more products. Sale cancelled.\n");
            System.out.println("Sale " + sale.getSaleId() + " could not be processed (stock/validation failed).");
            return false;
        }

        saleRepository.addSale(sale);
        for (SaleItem it : sale.getItems()) {
            SaleItemRepository.SaleItemWithSaleId rec =
                    new SaleItemRepository.SaleItemWithSaleId(
                            it.getProduct(),
                            it.getQuantity(),
                            sale.getSaleId()
                    );
            saleItemRepository.add(rec);
        }
        return true;
    }

    /**
     * Apply dark theme styling to tables so they match the rest of the app.
     */
    private void styleTable(TableView<?> table) {
        if (darkMode) {
            table.setStyle(
                    "-fx-base: #020617;" +
                            "-fx-control-inner-background: #020617;" +
                            "-fx-control-inner-background-alt: #0b1120;" +
                            "-fx-table-cell-border-color: #111827;" +
                            "-fx-table-header-border-color: #111827;" +
                            "-fx-text-background-color: #e5e7eb;" +
                            "-fx-selection-bar: #38bdf8;" +
                            "-fx-selection-bar-non-focused: #0ea5e9;" +
                            "-fx-padding: 4;"
            );
        } else {
            table.setStyle(
                    "-fx-base: #f9fafb;" +
                            "-fx-control-inner-background: #ffffff;" +
                            "-fx-control-inner-background-alt: #f3f4f6;" +
                            "-fx-table-cell-border-color: #e5e7eb;" +
                            "-fx-table-header-border-color: #e5e7eb;" +
                            "-fx-text-background-color: #111827;" +
                            "-fx-selection-bar: #2563eb;" +
                            "-fx-selection-bar-non-focused: #93c5fd;" +
                            "-fx-padding: 4;"
            );
        }
    }

    /**
     * Helper to apply base and hover styles on buttons.
     */
    private void applyButtonStyleWithHover(Button button, String baseStyle, String hoverStyle) {
        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
    }

    /**
     * Apply dark or light theme to main layout elements.
     */
    private void applyTheme() {
        if (darkMode) {
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #020617, #020617 40%, #0b1120);");
            topBar.setStyle("-fx-background-color: linear-gradient(to right, #111827, #1f2937);");
            leftMenu.setStyle("-fx-background-color: #020617;");
            centerContent.setStyle("-fx-background-color: transparent;");
            title.setStyle("-fx-text-fill: #f9fafb; -fx-font-size: 20px; -fx-font-weight: bold;");
            lblProdSection.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 14px; -fx-font-weight: bold;");
            lblSaleSection.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 14px; -fx-font-weight: bold;");
            outputArea.setStyle("-fx-control-inner-background: #0b1120; -fx-text-fill: #e5e7eb;");

            // Dark mode: side buttons and toggle are dark
            String darkSideButtonStyle = "-fx-background-color: #111827; -fx-text-fill: #e5e7eb; -fx-font-weight: normal;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12; -fx-border-color: #374151; -fx-border-radius: 6;";
            String darkSideButtonHover = "-fx-background-color: #1f2937; -fx-text-fill: #e5e7eb; -fx-font-weight: normal;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12; -fx-border-color: #4b5563; -fx-border-radius: 6;";
            applyButtonStyleWithHover(btnShowProducts, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnShowSales, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnShowCustomers, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnGenerateReceipt, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnDailyReport, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnToggleTheme, darkSideButtonStyle, darkSideButtonHover);
            applyButtonStyleWithHover(btnExit,
                    "-fx-background-color: #b91c1c; -fx-text-fill: white; -fx-font-weight: bold;"
                            + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;",
                    "-fx-background-color: #991b1b; -fx-text-fill: white; -fx-font-weight: bold;"
                            + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        } else {
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #f3f4f6, #ffffff);");
            topBar.setStyle("-fx-background-color: linear-gradient(to right, #e5e7eb, #f9fafb);");
            leftMenu.setStyle("-fx-background-color: #e5e7eb;");
            centerContent.setStyle("-fx-background-color: transparent;");
            title.setStyle("-fx-text-fill: #111827; -fx-font-size: 20px; -fx-font-weight: bold;");
            lblProdSection.setStyle("-fx-text-fill: #111827; -fx-font-size: 14px; -fx-font-weight: bold;");
            lblSaleSection.setStyle("-fx-text-fill: #111827; -fx-font-size: 14px; -fx-font-weight: bold;");
            outputArea.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #111827;");

            // Light mode: side buttons and toggle are blue
            String lightSideButtonStyle = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;";
            String lightSideButtonHover = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;";
            applyButtonStyleWithHover(btnShowProducts, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnShowSales, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnShowCustomers, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnGenerateReceipt, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnDailyReport, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnToggleTheme, lightSideButtonStyle, lightSideButtonHover);
            applyButtonStyleWithHover(btnExit,
                    "-fx-background-color: #b91c1c; -fx-text-fill: white; -fx-font-weight: bold;"
                            + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;",
                    "-fx-background-color: #991b1b; -fx-text-fill: white; -fx-font-weight: bold;"
                            + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        }

        // refresh table styles for the selected theme
        if (productsTable != null) styleTable(productsTable);
        if (salesTable != null) styleTable(salesTable);
        if (customersTable != null) styleTable(customersTable);

        // Style the new buttons (Print Receipt, Daily Report)
        if (darkMode) {
            String darkButtonStyle = "-fx-background-color: #111827; -fx-text-fill: #e5e7eb; -fx-font-weight: normal;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12; -fx-border-color: #374151; -fx-border-radius: 6;";
            String darkButtonHover = "-fx-background-color: #1f2937; -fx-text-fill: #e5e7eb; -fx-font-weight: normal;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12; -fx-border-color: #4b5563; -fx-border-radius: 6;";
            applyButtonStyleWithHover(btnGenerateReceipt, darkButtonStyle, darkButtonHover);
            applyButtonStyleWithHover(btnDailyReport, darkButtonStyle, darkButtonHover);
        } else {
            String lightButtonStyle = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;";
            String lightButtonHover = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"
                    + "-fx-background-radius: 6; -fx-padding: 6 12 6 12;";
            applyButtonStyleWithHover(btnGenerateReceipt, lightButtonStyle, lightButtonHover);
            applyButtonStyleWithHover(btnDailyReport, lightButtonStyle, lightButtonHover);
        }
    }

    /**
     * Generate receipt for the selected sale in the sales table and open in new window.
     */
    private void generateReceiptForSelectedSale(TextArea outputArea) {
        Sale selectedSale = salesTable.getSelectionModel().getSelectedItem();
        if (selectedSale == null) {
            outputArea.appendText("Please select a sale from the Sales table first.\n");
            return;
        }

        // Generate receipt content
        String receiptContent = generateReceiptContent(selectedSale);

        // Save to file
        String receiptPath = ReceiptGenerator.generateReceipt(selectedSale);
        if (receiptPath != null) {
            outputArea.appendText("Receipt saved to: " + receiptPath + "\n");
        }

        // Open in new window
        openReceiptWindow(selectedSale.getSaleId(), receiptContent);
    }

    /**
     * Generate receipt content as string.
     */
    private String generateReceiptContent(Sale sale) {
        StringBuilder sb = new StringBuilder();
        java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Header
        sb.append("========================================\n");
        sb.append("      HYPERMARKET RECEIPT\n");
        sb.append("========================================\n");
        sb.append("Receipt ID: ").append(sale.getSaleId()).append("\n");
        sb.append("Date: ").append(sale.getDate().format(dateFormatter)).append("\n");
        sb.append("----------------------------------------\n");

        // Customer info
        if (sale.getCustomer() != null) {
            sb.append("Customer: ").append(sale.getCustomer().getName()).append("\n");
            if (sale.getCustomer().getPhone() != null && !sale.getCustomer().getPhone().isEmpty()) {
                sb.append("Phone: ").append(sale.getCustomer().getPhone()).append("\n");
            }
        } else {
            sb.append("Customer: Walk-in\n");
        }
        sb.append("----------------------------------------\n");

        // Items
        sb.append("Items:\n");
        sb.append(String.format("%-20s %6s %10s %10s\n", "Product", "Qty", "Unit Price", "Subtotal"));
        sb.append("----------------------------------------\n");
        for (SaleItem item : sale.getItems()) {
            String productName = item.getProduct().getName();
            if (productName.length() > 20) productName = productName.substring(0, 17) + "...";
            sb.append(String.format("%-20s %6d %10.2f %10.2f\n",
                    productName,
                    item.getQuantity(),
                    item.getPriceAtSale(),
                    item.getSubtotal()));
        }
        sb.append("----------------------------------------\n");

        // Totals
        double subtotal = sale.calculateSubtotal();
        double discount = sale.calculateDiscountAmount();
        double total = sale.calculateTotal();

        sb.append(String.format("%-20s %26.2f\n", "Subtotal:", subtotal));
        if (discount > 0) {
            sb.append(String.format("%-20s %26.2f\n", "Discount (" + sale.getDiscountPercent() + "%):", -discount));
            if (!sale.getPromotionCode().isEmpty()) {
                sb.append("Promotion Code: ").append(sale.getPromotionCode()).append("\n");
            }
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %26.2f\n", "TOTAL:", total));

        // Payment info
        if (sale.getPayment() != null) {
            sb.append("----------------------------------------\n");
            sb.append("Payment: ").append(sale.getPayment().toString()).append("\n");
        }

        sb.append("========================================\n");
        sb.append("Thank you for your purchase!\n");
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * Open receipt in a new window.
     */
    private void openReceiptWindow(String saleId, String receiptContent) {
        Stage receiptStage = new Stage();
        receiptStage.setTitle("Receipt - " + saleId);

        TextArea receiptArea = new TextArea(receiptContent);
        receiptArea.setEditable(false);
        receiptArea.setWrapText(false);
        receiptArea.setFont(javafx.scene.text.Font.font("Courier New", 12));

        // Apply theme styling
        if (darkMode) {
            receiptArea.setStyle("-fx-control-inner-background: #0b1120; -fx-text-fill: #e5e7eb;");
        } else {
            receiptArea.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #111827;");
        }

        Label statusLabel = new Label("");
        statusLabel.setStyle(darkMode ? "-fx-text-fill: #10b981;" : "-fx-text-fill: #059669;");

        Button btnClose = new Button("Close");
        btnClose.setOnAction(e -> receiptStage.close());
        Button btnSave = new Button("Save to File");
        btnSave.setOnAction(e -> {
            Sale sale = null;
            for (Sale s : saleRepository.getAll()) {
                if (s.getSaleId().equals(saleId)) {
                    sale = s;
                    break;
                }
            }
            if (sale != null) {
                String path = ReceiptGenerator.generateReceipt(sale);
                if (path != null) {
                    statusLabel.setText("✓ Receipt saved to: " + path);
                    outputArea.appendText("Receipt saved to: " + path + "\n");
                } else {
                    statusLabel.setText("✗ Error saving receipt");
                }
            } else {
                statusLabel.setText("✗ Sale not found");
            }
        });

        // Style buttons
        String buttonStyle = darkMode
                ? "-fx-background-color: #111827; -fx-text-fill: #e5e7eb; -fx-background-radius: 6; -fx-padding: 6 12;"
                : "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12;";
        btnClose.setStyle(buttonStyle);
        btnSave.setStyle(buttonStyle);

        HBox buttonBox = new HBox(10, btnSave, btnClose);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10));

        VBox root = new VBox(10, receiptArea, statusLabel, buttonBox);
        root.setPadding(new Insets(10));

        if (darkMode) {
            root.setStyle("-fx-background-color: #020617;");
        } else {
            root.setStyle("-fx-background-color: #ffffff;");
        }

        Scene scene = new Scene(root, 600, 500);
        receiptStage.setScene(scene);
        receiptStage.show();
    }

    /**
     * Generate daily report and open in new window.
     */
    private void generateDailyReport(TextArea outputArea) {
        java.util.List<Sale> allSales = saleRepository.getAll();

        // Generate report content
        String reportContent = generateDailyReportContent(allSales);

        // Save to file
        String reportPath = DailyReportGenerator.generateDailyReport(allSales);
        if (reportPath != null) {
            outputArea.appendText("Daily report saved to: " + reportPath + "\n");
        }

        // Open in new window
        openReportWindow(reportContent);
    }

    /**
     * Generate daily report content as string.
     */
    private String generateDailyReportContent(java.util.List<Sale> sales) {
        StringBuilder sb = new StringBuilder();
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter dateFormatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");

        // Filter sales for today
        java.util.List<Sale> dailySales = new java.util.ArrayList<>();
        for (Sale s : sales) {
            if (s.getDate().toLocalDate().equals(today)) {
                dailySales.add(s);
            }
        }

        // Header
        sb.append("========================================\n");
        sb.append("      DAILY SALES REPORT\n");
        sb.append("========================================\n");
        sb.append("Date: ").append(today.format(dateFormatter)).append("\n");
        sb.append("Generated: ").append(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("----------------------------------------\n");

        // Summary statistics
        int totalSales = dailySales.size();
        double totalRevenue = dailySales.stream().mapToDouble(Sale::calculateTotal).sum();
        double totalDiscounts = dailySales.stream().mapToDouble(Sale::calculateDiscountAmount).sum();
        int totalItemsSold = dailySales.stream()
                .flatMap(s -> s.getItems().stream())
                .mapToInt(SaleItem::getQuantity)
                .sum();

        sb.append("SUMMARY:\n");
        sb.append("  Total Sales: ").append(totalSales).append("\n");
        sb.append("  Total Items Sold: ").append(totalItemsSold).append("\n");
        sb.append("  Total Revenue: ").append(String.format("%.2f", totalRevenue)).append("\n");
        sb.append("  Total Discounts Given: ").append(String.format("%.2f", totalDiscounts)).append("\n");
        sb.append("  Net Revenue: ").append(String.format("%.2f", totalRevenue)).append("\n");
        sb.append("----------------------------------------\n");

        // Top products sold
        java.util.Map<String, Integer> productCounts = new java.util.HashMap<>();
        for (Sale sale : dailySales) {
            for (SaleItem item : sale.getItems()) {
                String productId = item.getProduct().getProductId();
                productCounts.put(productId, productCounts.getOrDefault(productId, 0) + item.getQuantity());
            }
        }

        if (!productCounts.isEmpty()) {
            sb.append("TOP PRODUCTS SOLD:\n");
            java.util.List<java.util.Map.Entry<String, Integer>> sortedProducts = new java.util.ArrayList<>(productCounts.entrySet());
            sortedProducts.sort((a, b) -> b.getValue().compareTo(a.getValue()));
            int limit = Math.min(10, sortedProducts.size());
            for (int i = 0; i < limit; i++) {
                java.util.Map.Entry<String, Integer> entry = sortedProducts.get(i);
                sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" units\n");
            }
            sb.append("----------------------------------------\n");
        }

        // Sales details
        sb.append("SALES DETAILS:\n");
        if (dailySales.isEmpty()) {
            sb.append("  No sales recorded for this date.\n");
        } else {
            for (Sale sale : dailySales) {
                sb.append("  Sale ID: ").append(sale.getSaleId()).append("\n");
                sb.append("    Time: ").append(sale.getDate().format(timeFormatter)).append("\n");
                if (sale.getCustomer() != null) {
                    sb.append("    Customer: ").append(sale.getCustomer().getName()).append("\n");
                }
                sb.append("    Items: ").append(sale.getItems().size()).append("\n");
                if (sale.getDiscountPercent() > 0) {
                    sb.append("    Discount: ").append(sale.getDiscountPercent()).append("%\n");
                }
                sb.append("    Total: ").append(String.format("%.2f", sale.calculateTotal())).append("\n");
                sb.append("    ---\n");
            }
        }

        sb.append("========================================\n");
        sb.append("End of Report\n");
        sb.append("========================================\n");

        return sb.toString();
    }

    /**
     * Open daily report in a new window.
     */
    private void openReportWindow(String reportContent) {
        Stage reportStage = new Stage();
        reportStage.setTitle("Daily Sales Report - " + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        TextArea reportArea = new TextArea(reportContent);
        reportArea.setEditable(false);
        reportArea.setWrapText(false);
        reportArea.setFont(javafx.scene.text.Font.font("Courier New", 12));

        // Apply theme styling
        if (darkMode) {
            reportArea.setStyle("-fx-control-inner-background: #0b1120; -fx-text-fill: #e5e7eb;");
        } else {
            reportArea.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #111827;");
        }

        Label statusLabel = new Label("");
        statusLabel.setStyle(darkMode ? "-fx-text-fill: #10b981;" : "-fx-text-fill: #059669;");

        Button btnClose = new Button("Close");
        btnClose.setOnAction(e -> reportStage.close());
        Button btnSave = new Button("Save to File");
        btnSave.setOnAction(e -> {
            String path = DailyReportGenerator.generateDailyReport(saleRepository.getAll());
            if (path != null) {
                statusLabel.setText("✓ Daily report saved to: " + path);
                outputArea.appendText("Daily report saved to: " + path + "\n");
            } else {
                statusLabel.setText("✗ Error saving report");
            }
        });

        // Style buttons
        String buttonStyle = darkMode
                ? "-fx-background-color: #111827; -fx-text-fill: #e5e7eb; -fx-background-radius: 6; -fx-padding: 6 12;"
                : "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12;";
        btnClose.setStyle(buttonStyle);
        btnSave.setStyle(buttonStyle);

        HBox buttonBox = new HBox(10, btnSave, btnClose);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10));

        VBox root = new VBox(10, reportArea, statusLabel, buttonBox);
        root.setPadding(new Insets(10));

        if (darkMode) {
            root.setStyle("-fx-background-color: #020617;");
        } else {
            root.setStyle("-fx-background-color: #ffffff;");
        }

        Scene scene = new Scene(root, 700, 600);
        reportStage.setScene(scene);
        reportStage.show();
    }

    /**
     * Open the Offers manager window which allows creating BuyXGetY or Discount offers.
     */
    private void openOffersWindow() {
        Stage offersStage = new Stage();
        offersStage.setTitle("Offers Manager");

        Button btnBuyXGetY = new Button("Buy X Get Y");
        Button btnDiscount = new Button("Discount %");
        ListView<String> lvOffers = new ListView<>();
        lvOffers.setPrefHeight(200);
        // populate
        refreshOffersList(lvOffers);

        Button btnRemove = new Button("Remove Selected");
        btnRemove.setOnAction(e -> {
            int idx = lvOffers.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                OffersManager.removeOffer(idx);
                refreshOffersList(lvOffers);
            }
        });

        btnBuyXGetY.setOnAction(e -> openBuyXGetYWindow(lvOffers));
        btnDiscount.setOnAction(e -> openDiscountWindow(lvOffers));

        HBox topBtns = new HBox(10, btnBuyXGetY, btnDiscount, btnRemove);
        topBtns.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, topBtns, new Label("Active Offers:"), lvOffers);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 480, 320);
        offersStage.setScene(scene);
        offersStage.show();
    }

    private void refreshOffersList(ListView<String> lv) {
        java.util.List<OffersManager.Offer> all = OffersManager.getAll();
        java.util.List<String> repr = new java.util.ArrayList<>();
        for (OffersManager.Offer o : all) repr.add(o.describe());
        lv.getItems().setAll(repr);
    }

    private void openBuyXGetYWindow(ListView<String> refreshTarget) {
        Stage st = new Stage();
        st.setTitle("Create Buy X Get Y Offer");

        TextField tfProd = new TextField();
        tfProd.setPromptText("Product ID (e.g., P101)");
        TextField tfBuy = new TextField();
        tfBuy.setPromptText("Buy X");
        TextField tfGet = new TextField();
        tfGet.setPromptText("Get Y (free)");
        Button btnAdd = new Button("Add Offer");
        Label status = new Label();

        btnAdd.setOnAction(e -> {
            String pid = tfProd.getText().trim();
            int buyX = 0;
            int getY = 0;
            try {
                buyX = Integer.parseInt(tfBuy.getText().trim());
                getY = Integer.parseInt(tfGet.getText().trim());
            } catch (Exception ex) {
                status.setText("Invalid numbers for Buy X / Get Y");
                return;
            }
            if (pid.isEmpty() || buyX <= 0 || getY < 0) {
                status.setText("Please enter valid product id and positive buy count.");
                return;
            }
            OffersManager.addBuyXGetYOffer(pid, buyX, getY);
            status.setText("Offer added.");
            if (refreshTarget != null) refreshOffersList(refreshTarget);
        });

        HBox row = new HBox(8, tfProd, tfBuy, tfGet, btnAdd);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox root = new VBox(8, row, status);
        root.setPadding(new Insets(10));
        Scene scene = new Scene(root, 540, 120);
        st.setScene(scene);
        st.show();
    }

    private void openDiscountWindow(ListView<String> refreshTarget) {
        Stage st = new Stage();
        st.setTitle("Create Discount Offer");

        TextField tfProd = new TextField();
        tfProd.setPromptText("Product ID (e.g., P101)");
        TextField tfPercent = new TextField();
        tfPercent.setPromptText("Discount % (0-100)");
        Button btnAdd = new Button("Add Offer");
        Label status = new Label();

        btnAdd.setOnAction(e -> {
            String pid = tfProd.getText().trim();
            double pct = 0.0;
            try {
                pct = Double.parseDouble(tfPercent.getText().trim());
            } catch (Exception ex) {
                status.setText("Invalid percent value.");
                return;
            }
            if (pid.isEmpty() || pct < 0 || pct > 100) {
                status.setText("Enter valid product id and percent 0-100.");
                return;
            }
            OffersManager.addDiscountOffer(pid, pct);
            status.setText("Discount offer added.");
            if (refreshTarget != null) refreshOffersList(refreshTarget);
        });

        HBox row = new HBox(8, tfProd, tfPercent, btnAdd);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox root = new VBox(8, row, status);
        root.setPadding(new Insets(10));
        Scene scene = new Scene(root, 520, 120);
        st.setScene(scene);
        st.show();
    }
}


