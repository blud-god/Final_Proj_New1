import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Immutable log entry for an add, update, delete, stock-in, or stock-out. */
public final class StockTransaction {
    public enum Type {
        ADD, UPDATE, DELETE, STOCK_IN, STOCK_OUT
    }

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int sequenceNumber;
    private final Type type;
    private final String productId;
    private final int quantity;
    private final LocalDateTime timestamp;
    private final String description;

    public StockTransaction(int sequenceNumber, Type type, String productId,
                            int quantity, String description) {
        if (sequenceNumber <= 0) {
            throw new IllegalArgumentException("Sequence number must be positive.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Transaction quantity cannot be negative.");
        }
        this.sequenceNumber = sequenceNumber;
        this.type = type;
        this.productId = Product.requireText(productId, "Product ID");
        this.quantity = quantity;
        this.description = Product.requireText(description, "Description");
        this.timestamp = LocalDateTime.now();
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public Type getType() {
        return type;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    public String toDisplayRow() {
        return String.format(Locale.US, "%-5d %-19s %-10s %-12s %8d  %s",
            sequenceNumber, timestamp.format(TIME_FORMAT), type,
            productId, quantity, description);
    }
}
