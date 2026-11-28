/** A pen, pencil, marker, or similar item with its own brand. */
public final class Stationery extends Product {
    private String brand;

    public Stationery(String id, String name, double unitPrice,
                      int quantity, int reorderLevel, String brand) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setCategoryField(brand);
    }

    public String getBrand() {
        return brand;
    }

    @Override
    public String getCategory() {
        return "Stationery";
    }

    @Override
    public String getCategoryDetails() {
        return "Brand: " + brand;
    }

    @Override
    public String getCategoryFieldLabel() {
        return "Brand";
    }

    @Override
    public void setCategoryField(String value) {
        this.brand = requireText(value, "Brand");
    }
}
