/**
 * Abstract base class shared by every school-supplies product.
 * Private fields protect the product's data; subclasses provide category behavior.
 */
public abstract class Product {
    private final String id;
    private String name;
    private double unitPrice;
    private int quantity;
    private int reorderLevel;

    protected Product(String id, String name, double unitPrice,
                      int quantity, int reorderLevel) {
        this.id = requireText(id, "Product ID").toUpperCase(java.util.Locale.ROOT);
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
        setReorderLevel(reorderLevel);
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private static void checkPrice(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException("Unit price must be a finite, non-negative number.");
        }
    }

    private static void checkReorderLevel(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = requireText(name, "Product name");
    }

    public final double getUnitPrice() {
        return unitPrice;
    }

    public final void setUnitPrice(double unitPrice) {
        checkPrice(unitPrice);
        this.unitPrice = unitPrice;
    }

    public final int getQuantity() {
        return quantity;
    }

    /** Used for initialization; stock movements should use stockIn/stockOut. */
    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public final int getReorderLevel() {
        return reorderLevel;
    }

    public final void setReorderLevel(int reorderLevel) {
        checkReorderLevel(reorderLevel);
        this.reorderLevel = reorderLevel;
    }

    public final double getInventoryValue() {
        return unitPrice * quantity;
    }

    public final boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    public final void stockIn(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-in quantity must be greater than zero.");
        }
        if (amount > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("Stock-in would exceed the maximum allowed quantity.");
        }
        quantity += amount;
    }

    public final void stockOut(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Stock-out quantity must be greater than zero.");
        }
        if (amount > quantity) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available quantity: " + quantity + ".");
        }
        quantity -= amount;
    }

    /**
     * Validates common inputs BEFORE applying the category field and other edits.
     * The category setter validates before changing its private field, so an
     * invalid update cannot partially modify this product.
     */
    public final void updateDetails(String newName, double newPrice,
                                    int newReorderLevel, String newCategoryField) {
        String checkedName = requireText(newName, "Product name");
        checkPrice(newPrice);
        checkReorderLevel(newReorderLevel);
        setCategoryField(newCategoryField);
        this.name = checkedName;
        this.unitPrice = newPrice;
        this.reorderLevel = newReorderLevel;
    }

    public abstract String getCategory();

    public abstract String getCategoryDetails();

    public abstract String getCategoryFieldLabel();

    public abstract void setCategoryField(String value);
}
