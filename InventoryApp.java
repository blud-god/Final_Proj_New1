import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console UI only: reads and validates input, then calls Inventory's methods.
 * Uses the required do-while menu and switch statements.
 */
public final class InventoryApp {
    private final Inventory inventory;
    private final Scanner scanner;

    public InventoryApp() {
        this.inventory = new Inventory();
        this.scanner = new Scanner(System.in);
        loadSampleData();
    }

    public static void main(String[] args) {
        new InventoryApp().run();
    }

    public void run() {
        System.out.println("==============================================");
        System.out.println("  SCHOOL SUPPLIES INVENTORY MANAGEMENT SYSTEM");
        System.out.println("==============================================");
        System.out.println("Loaded " + inventory.getProductCount() + " sample products.");

        try {
            int choice;
            do {
                printMenu();
                choice = readInt("Choose an option: ", 0, 12);
                try {
                    switch (choice) {
                        case 1: addProduct(); break;
                        case 2: viewAllProducts(); break;
                        case 3: searchProduct(); break;
                        case 4: updateProduct(); break;
                        case 5: deleteProduct(); break;
                        case 6: stockIn(); break;
                        case 7: stockOut(); break;
                        case 8: showLowStock(); break;
                        case 9: sortProducts(); break;
                        case 10: showSummary(); break;
                        case 11: showHistory(); break;
                        case 12: exportReport(); break;
                        case 0: System.out.println("Thank you. Goodbye!"); break;
                        default: System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            } while (choice != 0);
        } catch (InputClosedException ex) {
            System.out.println("\nInput ended. Exiting safely.");
        }
    }

    private void printMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println(" 1. Add product");
        System.out.println(" 2. View all products");
        System.out.println(" 3. Search product");
        System.out.println(" 4. Update product");
        System.out.println(" 5. Delete product");
        System.out.println(" 6. Stock in (restock)");
        System.out.println(" 7. Stock out (sale / issue)");
        System.out.println(" 8. Low-stock alerts");
        System.out.println(" 9. Sort products");
        System.out.println("10. Summary report");
        System.out.println("11. Transaction history");
        System.out.println("12. Export a report (bonus)");
        System.out.println(" 0. Exit");
    }

    private void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");
        int category = readCategoryChoice();
        String id;
        do {
            id = readText("Product ID: ").toUpperCase(Locale.ROOT);
            if (inventory.findById(id) != null) {
                System.out.println("Error: Duplicate product ID. Enter a different ID.");
            } else {
                break;
            }
        } while (true);

        String name = readText("Product name: ");
        double price = readNonNegativeDouble("Unit price (PHP): ");
        int quantity = readInt("Initial quantity (0 or greater): ", 0, Integer.MAX_VALUE);
        int reorder = readInt("Reorder level (0 or greater): ", 0, Integer.MAX_VALUE);

        Product product;
        switch (category) {
            case 1:
                product = new Stationery(id, name, price, quantity, reorder,
                    readText("Brand: "));
                break;
            case 2:
                product = new PaperProduct(id, name, price, quantity, reorder,
                    readInt("Sheets per pack (positive integer): ", 1, Integer.MAX_VALUE));
                break;
            case 3:
                product = new SchoolAccessory(id, name, price, quantity, reorder,
                    readText("Material: "));
                break;
            default:
                throw new IllegalArgumentException("Unrecognized product category.");
        }
        inventory.addProduct(product);
        System.out.println("Product added successfully.");
        printProducts(inventory.searchByName(product.getName()));
    }

    private void viewAllProducts() {
        System.out.println("\n--- ALL PRODUCTS ---");
        printProducts(inventory.getProducts());
    }

    private void searchProduct() {
        System.out.println("\n--- SEARCH PRODUCT ---");
        System.out.println("1. Exact product ID");
        System.out.println("2. Name (case-insensitive partial match)");
        int option = readInt("Search by: ", 1, 2);
        if (option == 1) {
            Product product = inventory.findById(readText("Enter product ID: "));
            if (product == null) {
                System.out.println("No product found with that ID.");
            } else {
                printProducts(java.util.Collections.singletonList(product));
            }
        } else {
            List<Product> matches = inventory.searchByName(readText("Enter part of name: "));
            if (matches.isEmpty()) {
                System.out.println("No matching products found.");
            } else {
                printProducts(matches);
            }
        }
    }

    private void updateProduct() {
        System.out.println("\n--- UPDATE PRODUCT ---");
        Product product = askForExistingProduct();
        if (product == null) {
            return;
        }
        printProducts(java.util.Collections.singletonList(product));
        System.out.println("Enter all updated fields (quantity changes use Stock In/Out).");
        String name = readText("New product name: ");
        double price = readNonNegativeDouble("New unit price (PHP): ");
        int reorder = readInt("New reorder level: ", 0, Integer.MAX_VALUE);

        while (true) {
            String categoryValue = readText("New " + product.getCategoryFieldLabel() + ": ");
            try {
                Product updated = inventory.updateProduct(
                    product.getId(), name, price, reorder, categoryValue);
                System.out.println("Product updated successfully:");
                printProducts(java.util.Collections.singletonList(updated));
                return;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage() + " Please retry the category field.");
            }
        }
    }

    private void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");
        Product product = askForExistingProduct();
        if (product == null) {
            return;
        }
        printProducts(java.util.Collections.singletonList(product));
        if (readYesNo("Are you sure you want to delete this product? (Y/N): ")) {
            inventory.deleteProduct(product.getId());
            System.out.println("Product deleted; the inventory has no gaps.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void stockIn() {
        System.out.println("\n--- STOCK IN ---");
        Product product = askForExistingProduct();
        if (product == null) {
            return;
        }
        System.out.println("Current stock: " + product.getQuantity());
        while (true) {
            int amount = readInt("Quantity to add: ", 1, Integer.MAX_VALUE);
            try {
                inventory.stockIn(product.getId(), amount);
                System.out.println("Stock in successful. New quantity: " + product.getQuantity());
                return;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
                if (!readYesNo("Try a different quantity? (Y/N): ")) {
                    return;
                }
            }
        }
    }

    private void stockOut() {
        System.out.println("\n--- STOCK OUT ---");
        Product product = askForExistingProduct();
        if (product == null) {
            return;
        }
        System.out.println("Current stock: " + product.getQuantity());
        while (true) {
            int amount = readInt("Quantity to remove: ", 1, Integer.MAX_VALUE);
            try {
                inventory.stockOut(product.getId(), amount);
                System.out.println("Stock out successful. New quantity: " + product.getQuantity());
                if (product.isLowStock()) {
                    System.out.println("*** LOW-STOCK WARNING: " + product.getName()
                        + " has " + product.getQuantity() + " unit(s); reorder level is "
                        + product.getReorderLevel() + ". ***");
                }
                return;
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
                if (!readYesNo("Try a different quantity? (Y/N): ")) {
                    return;
                }
            }
        }
    }

    private void showLowStock() {
        System.out.println("\n--- LOW-STOCK ALERTS ---");
        List<Product> lowStock = inventory.getLowStockProducts();
        if (lowStock.isEmpty()) {
            System.out.println("No products at or below their reorder level.");
        } else {
            printProducts(lowStock);
            System.out.println("Low-stock products: " + lowStock.size());
        }
    }

    private void sortProducts() {
        System.out.println("\n--- SORT PRODUCTS ---");
        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Quantity");
        int field = readInt("Sort by: ", 1, 3);
        System.out.println("1. Ascending");
        System.out.println("2. Descending");
        boolean ascending = readInt("Order: ", 1, 2) == 1;
        Inventory.SortBy sortBy;
        switch (field) {
            case 1: sortBy = Inventory.SortBy.NAME; break;
            case 2: sortBy = Inventory.SortBy.PRICE; break;
            case 3: sortBy = Inventory.SortBy.QUANTITY; break;
            default: throw new IllegalArgumentException("Invalid sort field.");
        }
        inventory.sortProducts(sortBy, ascending);
        System.out.println("Products sorted by " + sortBy + " ("
            + (ascending ? "ascending" : "descending") + ").");
        printProducts(inventory.getProducts());
    }

    private void showSummary() {
        System.out.println();
        System.out.print(inventory.buildSummaryReport());
    }

    private void showHistory() {
        System.out.println();
        System.out.print(inventory.buildTransactionHistory());
    }

    private void exportReport() {
        System.out.println("\n--- EXPORT REPORT (BONUS FEATURE) ---");
        System.out.println("1. Summary report to exports/summary-report.txt");
        System.out.println("2. Transaction history to exports/transaction-history.txt");
        int choice = readInt("Export option: ", 1, 2);
        Path path = choice == 1
            ? Paths.get("exports", "summary-report.txt")
            : Paths.get("exports", "transaction-history.txt");
        try {
            if (choice == 1) {
                inventory.exportSummaryReport(path);
            } else {
                inventory.exportTransactionHistory(path);
            }
            System.out.println("Report exported successfully to: " + path.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Could not export report: " + ex.getMessage());
        }
    }

    private Product askForExistingProduct() {
        String id = readText("Product ID: ");
        Product product = inventory.findById(id);
        if (product == null) {
            System.out.println("Product ID not found: " + id);
        }
        return product;
    }

    private int readCategoryChoice() {
        System.out.println("1. Stationery (brand)");
        System.out.println("2. Paper Product (sheets per pack)");
        System.out.println("3. School Accessory (material)");
        return readInt("Category: ", 1, 3);
    }

    private void printProducts(List<Product> list) {
        if (list.isEmpty()) {
            System.out.println("No products to display.");
            return;
        }
        System.out.printf(Locale.US,
            "%-8s %-23s %-17s %12s %9s %9s %-27s%n",
            "ID", "NAME", "CATEGORY", "PRICE (PHP)", "QTY", "REORDER", "CATEGORY DETAILS");
        System.out.println("----------------------------------------------------------------------------------------------------------------------");
        for (Product product : list) {
            System.out.printf(Locale.US,
                "%-8.8s %-23.23s %-17.17s %,12.2f %,9d %,9d %-27.27s%n",
                product.getId(), product.getName(), product.getCategory(),
                product.getUnitPrice(), product.getQuantity(), product.getReorderLevel(),
                product.getCategoryDetails());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    private String readText(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Error: Input cannot be empty. Please try again.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int parsed = Integer.parseInt(value);
                if (parsed >= min && parsed <= max) {
                    return parsed;
                }
            } catch (NumberFormatException ex) {

            }
            System.out.println("Error: Enter a whole number from " + min
                + " to " + max + ". Please try again.");
        }
    }

    private double readNonNegativeDouble(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                double parsed = Double.parseDouble(value);
                if (Double.isFinite(parsed) && parsed >= 0) {
                    return parsed;
                }
            } catch (NumberFormatException ex) {

            }
            System.out.println("Error: Enter a non-negative, finite number (example: 25.50).");
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = readLine(prompt);
            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N")) {
                return false;
            }
            System.out.println("Error: Please enter Y or N.");
        }
    }

    private void loadSampleData() {
        // At least eight preloaded products across all three product categories.
        inventory.addProduct(new Stationery("S001", "Ballpoint Pen", 12.50, 40, 10, "Pilot"));
        inventory.addProduct(new Stationery("S002", "Pencil", 8.00, 15, 15, "Mongol"));
        inventory.addProduct(new Stationery("S003", "Highlighter", 35.00, 8, 10, "Stabilo"));
        inventory.addProduct(new PaperProduct("P001", "Notebook", 45.00, 25, 10, 80));
        inventory.addProduct(new PaperProduct("P002", "Bond Paper Pack", 240.00, 7, 8, 500));
        inventory.addProduct(new PaperProduct("P003", "Sticky Notes", 35.00, 20, 5, 100));
        inventory.addProduct(new SchoolAccessory("A001", "Ruler", 18.00, 12, 6, "Plastic"));
        inventory.addProduct(new SchoolAccessory("A002", "Pencil Case", 90.00, 4, 5, "Fabric"));
        inventory.addProduct(new SchoolAccessory("A003", "Scissors", 75.00, 10, 5, "Stainless Steel"));
    }

    /** Allows clean program termination when a piped input stream ends. */
    private static final class InputClosedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
