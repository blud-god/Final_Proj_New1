
public final class InventoryBoundaryTest {
    private static int passed = 0;

    public static void main(String[] args) {

        Inventory inventory = new Inventory();

        Product pen = new Stationery(
            "S020", "Gel Pen", 15.0, 5, 2, "Pilot"
        );

        inventory.addProduct(pen);

        check(pen.getQuantity() == 5,
            "Starting quantity is five");

        inventory.stockOut("S020", 5);

        check(pen.getQuantity() == 0,
            "Exact available stock can be sold");

        check(pen.isLowStock(),
            "Zero stock triggers low-stock status");

        check(inventory.getTransactions().size() == 2,
            "Add and stock-out are recorded");

        int historySize = inventory.getTransactions().size();

        expectError(() -> inventory.stockOut("S020", 1),
            "Selling more than available stock is rejected");

        check(pen.getQuantity() == 0,
            "Failed sale does not change quantity");

        check(inventory.getTransactions().size() == historySize,
            "Failed sale does not create a transaction");

        expectError(() -> inventory.stockIn("S020", 0),
            "Zero-quantity restock is rejected");

        check(pen.getQuantity() == 0,
            "Failed restock does not change quantity");

        inventory.stockIn("S020", 3);

        check(pen.getQuantity() == 3,
            "Valid restock increases stock");

        check(!pen.isLowStock(),
            "Restocking clears low-stock status");

        check(inventory.getTransactions().size() == 3,
            "Successful restock creates a transaction");

        expectError(() -> inventory.stockOut("S020", -2),
            "Negative stock-out is rejected");

        check(pen.getQuantity() == 3,
            "Negative stock-out leaves stock unchanged");

        System.out.println("PASS: " + passed
            + " boundary assertions.");
    }

    private static void check(
        boolean condition, String description) {

        if (!condition) {
            throw new AssertionError(
                "FAILED: " + description
            );
        }

        passed++;
    }

    private static void expectError(
        Runnable task, String description) {

        try {
            task.run();
        } catch (IllegalArgumentException expected) {
            passed++;
            return;
        }

        throw new AssertionError(
            "FAILED (no exception): " + description
        );
    }
}