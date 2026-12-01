import java.util.List;

/** Standalone tests using only standard Java; run with `java InventorySelfTest`. */
public final class InventorySelfTest {
    private static int passed = 0;

    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        Product pen = new Stationery("s001", "Blue Pen", 12.50, 3, 2, "Pilot");
        Product notebook = new PaperProduct("p001", "Notebook", 45.00, 5, 4, 80);
        Product ruler = new SchoolAccessory("a001", "Ruler", 18.00, 1, 2, "Plastic");

        inventory.addProduct(pen);
        inventory.addProduct(notebook);
        inventory.addProduct(ruler);
        check(inventory.getProductCount() == 3, "Add three categories");
        check(inventory.findById("S001") == pen, "Recursive exact ID search");
        check(inventory.findById("s00") == null, "ID search is not partial");
        check(inventory.searchByName("NOTE").size() == 1, "Case-insensitive name search");
        check(inventory.searchByName("book").get(0) == notebook, "Partial name match");
        expectError(() -> inventory.addProduct(
            new Stationery("S001", "Duplicate", 1, 1, 1, "X")), "Duplicate IDs rejected");

        check(inventory.getLowStockProducts().size() == 1, "Initial low-stock detection");
        inventory.stockIn("A001", 4);
        check(ruler.getQuantity() == 5, "Stock in increases quantity");
        inventory.stockOut("A001", 3);
        check(ruler.getQuantity() == 2 && ruler.isLowStock(), "Stock out and low-stock trigger");
        expectError(() -> inventory.stockOut("A001", 3), "Insufficient stock refused");
        check(ruler.getQuantity() == 2, "Refused stock-out leaves quantity unchanged");
        expectError(() -> inventory.stockOut("A001", 0), "Zero stock-out rejected");
        expectError(() -> inventory.stockIn("A001", -1), "Negative stock-in rejected");

        expectError(() -> inventory.updateProduct("P001", "Changed", 20, 3, "xyz"),
            "Category-specific noninteger rejected");
        check(notebook.getName().equals("Notebook") && notebook.getUnitPrice() == 45,
            "Invalid update does not partially modify common fields");
        inventory.updateProduct("P001", "Thick Notebook", 55, 6, "120");
        check(notebook.getName().equals("Thick Notebook")
            && notebook.getCategoryDetails().contains("120")
            && notebook.getReorderLevel() == 6, "Update common and category fields");

        inventory.sortProducts(Inventory.SortBy.PRICE, true);
        List<Product> order = inventory.getProducts();
        check(order.get(0) == pen && order.get(2) == notebook, "Ascending price sort");
        inventory.sortProducts(Inventory.SortBy.QUANTITY, false);
        check(inventory.getProducts().get(0) == notebook, "Descending quantity sort");
        inventory.sortProducts(Inventory.SortBy.NAME, true);
        check(inventory.getProducts().get(0) == pen, "Ascending name sort");
        inventory.sortProducts(Inventory.SortBy.NAME, false);
        check(inventory.getProducts().get(0) == notebook, "Descending name sort");

        String summary = inventory.buildSummaryReport();
        check(summary.contains("Total products: 3") && summary.contains("Total units: 10"),
            "Summary counts and total units");
        check(summary.contains("Stationery") && summary.contains("Paper Product")
            && summary.contains("School Accessory"), "Summary contains all categories");
        check(summary.contains("LOW-STOCK PRODUCTS"), "Summary lists low-stock items");

        inventory.deleteProduct("S001");
        check(inventory.getProductCount() == 2 && inventory.findById("S001") == null,
            "Delete removes product without gaps");
        check(inventory.getTransactions().size() == 7,
            "All successful add/stock/update/delete operations logged");
        check(inventory.buildTransactionHistory().contains("STOCK_OUT"), "History shows stock-out");
        check(inventory.getTransactions().get(6).getType() == StockTransaction.Type.DELETE,
            "Delete transaction is recorded");
        expectError(() -> new PaperProduct("bad", "Paper", 1, 1, 0, 0),
            "Invalid category-specific constructor rejected");
        expectError(() -> new Stationery("bad", "", 1, 1, 0, "X"),
            "Empty product name rejected");
        expectError(() -> new Stationery("bad", "Pen", -1, 1, 0, "X"),
            "Negative unit price rejected");
        expectError(() -> pen.setQuantity(-1), "Negative stock cannot be set");
        expectError(() -> inventory.updateProduct("P001", "", 60, 5, "200"),
            "Empty update name rejected");
        check(notebook.getCategoryDetails().contains("120"),
            "Invalid common-field update leaves category details unchanged");
        
         Inventory searchInventory = new Inventory();

        Product bluePen = new Stationery(
            "s010", "Blue Pen", 10.0, 4, 2, "Pilot"
        );

        Product pencilCase = new SchoolAccessory(
            "a010", "Pencil Case", 50.0, 2, 1, "Fabric"
        );

        searchInventory.addProduct(bluePen);
        searchInventory.addProduct(pencilCase);

        check(bluePen.getId().equals("S010"),
            "Product ID is converted to uppercase");

        check(searchInventory.findById("  s010  ") == bluePen,
            "Searching by ID ignores spaces and capitalization");

        check(searchInventory.searchByName("PEN").size() == 2,
            "Uppercase partial search returns two products");

        check(searchInventory.searchByName("  pen  ").size() == 2,
            "Search ignores extra spaces");

        check(searchInventory.findById(null) == null,
            "Null product ID returns no result");

        expectError(() -> searchInventory.searchByName("   "),
            "Blank name search is rejected");

        expectError(() -> searchInventory.addProduct(
            new Stationery(" S010 ", "Another Pen", 20, 1, 1, "Pilot")),
            "Duplicate product IDs are rejected");

        System.out.println("PASS: " + passed + " assertions; no external libraries needed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("FAILED: " + description);
        }
        passed++;
    }

    private static void expectError(Runnable task, String description) {
        try {
            task.run();
        } catch (IllegalArgumentException expected) {
            passed++;
            return;
        }
        throw new AssertionError("FAILED (no exception): " + description);
    }
}
