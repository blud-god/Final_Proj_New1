import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Business logic: stores Product references (not separate category arrays),
 * handles inventory changes, provides reports, and records transactions.
 * It never uses instanceof or category tests to choose product behavior.
 */
public final class Inventory {
    public enum SortBy {
        NAME, PRICE, QUANTITY
    }

    private final List<Product> products;
    private final List<StockTransaction> transactions;

    public Inventory() {
        this.products = new ArrayList<Product>();
        this.transactions = new ArrayList<StockTransaction>();
    }

    public List<Product> getProducts() {
        return Collections.unmodifiableList(new ArrayList<Product>(products));
    }

    public List<StockTransaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<StockTransaction>(transactions));
    }

    public int getProductCount() {
        return products.size();
    }

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (findById(product.getId()) != null) {
            throw new IllegalArgumentException("Duplicate product ID: " + product.getId());
        }
        products.add(product);
        record(StockTransaction.Type.ADD, product, product.getQuantity(),
            "Added " + product.getName() + " (" + product.getCategory() + ")");
    }

    /**
     * Meaningful recursion: walk the inventory to find an EXACT ID match.
     * Both CRUD and stock operations reuse this recursive search.
     */
    public Product findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return findByIdRecursive(id.trim().toUpperCase(Locale.ROOT), 0);
    }

    private Product findByIdRecursive(String wantedId, int index) {
        if (index >= products.size()) {
            return null;
        }
        Product current = products.get(index);
        if (current.getId().equals(wantedId)) {
            return current;
        }
        return findByIdRecursive(wantedId, index + 1);
    }

    public List<Product> searchByName(String namePart) {
        if (namePart == null || namePart.trim().isEmpty()) {
            throw new IllegalArgumentException("Search text cannot be empty.");
        }
        String query = namePart.trim().toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<Product>();
        for (Product product : products) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(product);
            }
        }
        return matches;
    }

    public Product updateProduct(String id, String name, double price,
                                 int reorderLevel, String categoryField) {
        Product product = requireProduct(id);
        product.updateDetails(name, price, reorderLevel, categoryField);
        record(StockTransaction.Type.UPDATE, product, product.getQuantity(),
            "Updated " + product.getName() + "; " + product.getCategoryDetails());
        return product;
    }

    public Product deleteProduct(String id) {
        Product product = requireProduct(id);
        products.remove(product);
        record(StockTransaction.Type.DELETE, product, product.getQuantity(),
            "Deleted " + product.getName());
        return product;
    }

    public Product stockIn(String id, int amount) {
        Product product = requireProduct(id);
        product.stockIn(amount);
        record(StockTransaction.Type.STOCK_IN, product, amount,
            "Restock; current stock: " + product.getQuantity());
        return product;
    }

    public Product stockOut(String id, int amount) {
        Product product = requireProduct(id);
        product.stockOut(amount);
        record(StockTransaction.Type.STOCK_OUT, product, amount,
            "Sale/issue; current stock: " + product.getQuantity());
        return product;
    }

    public List<Product> getLowStockProducts() {
        List<Product> lowStock = new ArrayList<Product>();
        for (Product product : products) {
            if (product.isLowStock()) {
                lowStock.add(product);
            }
        }
        return lowStock;
    }

    public void sortProducts(SortBy sortBy, boolean ascending) {
        if (sortBy == null) {
            throw new IllegalArgumentException("Please select a sort field.");
        }
        Comparator<Product> comparator;
        switch (sortBy) {
            case NAME:
                comparator = Comparator.comparing(Product::getName,
                    String.CASE_INSENSITIVE_ORDER);
                break;
            case PRICE:
                comparator = Comparator.comparingDouble(Product::getUnitPrice);
                break;
            case QUANTITY:
                comparator = Comparator.comparingInt(Product::getQuantity);
                break;
            default:
                throw new IllegalArgumentException("Unsupported sort field.");
        }
        comparator = comparator.thenComparing(Product::getId);
        products.sort(ascending ? comparator : comparator.reversed());
    }

    public String buildSummaryReport() {
        int totalUnits = 0;
        double totalValue = 0;
        Map<String, CategorySummary> categoryTotals =
            new LinkedHashMap<String, CategorySummary>();

        for (Product product : products) {
            totalUnits += product.getQuantity();
            totalValue += product.getInventoryValue();
            String category = product.getCategory();
            CategorySummary subtotal = categoryTotals.get(category);
            if (subtotal == null) {
                subtotal = new CategorySummary();
                categoryTotals.put(category, subtotal);
            }
            subtotal.add(product.getInventoryValue());
        }

        StringBuilder report = new StringBuilder();
        report.append("========== INVENTORY SUMMARY REPORT ==========\n");
        report.append("Total products: ").append(products.size()).append('\n');
        report.append("Total units: ").append(totalUnits).append('\n');
        report.append("Total inventory value: ").append(money(totalValue)).append("\n\n");
        report.append(String.format(Locale.US, "%-20s %10s %20s%n",
            "CATEGORY", "PRODUCTS", "INVENTORY VALUE"));
        report.append("------------------------------------------------------\n");
        for (Map.Entry<String, CategorySummary> entry : categoryTotals.entrySet()) {
            CategorySummary summary = entry.getValue();
            report.append(String.format(Locale.US, "%-20s %10d %20s%n",
                entry.getKey(), summary.getCount(), money(summary.getValue())));
        }
        if (categoryTotals.isEmpty()) {
            report.append("No products in inventory.\n");
        }

        report.append("\nLOW-STOCK PRODUCTS (quantity <= reorder level)\n");
        List<Product> lowStock = getLowStockProducts();
        if (lowStock.isEmpty()) {
            report.append("None.\n");
        } else {
            for (Product product : lowStock) {
                report.append(String.format(Locale.US,
                    "- %-8s %-24s Qty: %d  Reorder level: %d%n",
                    product.getId(), product.getName(),
                    product.getQuantity(), product.getReorderLevel()));
            }
        }
        return report.toString();
    }

    public String buildTransactionHistory() {
        StringBuilder history = new StringBuilder();
        history.append("================ TRANSACTION HISTORY ================\n");
        if (transactions.isEmpty()) {
            history.append("No transactions recorded.\n");
            return history.toString();
        }
        history.append(String.format(Locale.US,
            "%-5s %-19s %-10s %-12s %8s  %s%n",
            "SEQ", "TIMESTAMP", "TYPE", "PRODUCT ID", "QUANTITY", "DETAILS"));
        history.append("---------------------------------------------------------------------------------------------\n");
        for (StockTransaction transaction : transactions) {
            history.append(transaction.toDisplayRow()).append('\n');
        }
        return history.toString();
    }

    public void exportSummaryReport(Path filePath) throws IOException {
        writeReport(filePath, buildSummaryReport());
    }

    /** Optional bonus feature: export transaction history as text. */
    public void exportTransactionHistory(Path filePath) throws IOException {
        writeReport(filePath, buildTransactionHistory());
    }

    private void writeReport(Path filePath, String content) throws IOException {
        if (filePath == null) {
            throw new IllegalArgumentException("Export path cannot be null.");
        }
        Path parent = filePath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
    }

    private Product requireProduct(String id) {
        Product product = findById(id);
        if (product == null) {
            throw new IllegalArgumentException("Product ID not found: " + id);
        }
        return product;
    }

    private void record(StockTransaction.Type type, Product product,
                        int quantity, String description) {
        transactions.add(new StockTransaction(
            transactions.size() + 1, type, product.getId(), quantity, description));
    }

    private static String money(double amount) {
        return String.format(Locale.US, "PHP %,.2f", amount);
    }

    private static final class CategorySummary {
        private int count;
        private double value;

        private void add(double productValue) {
            count++;
            value += productValue;
        }

        private int getCount() {
            return count;
        }

        private double getValue() {
            return value;
        }
    }
}
