/** A ruler, pencil case, scissors, or similar item with a material. */
public final class SchoolAccessory extends Product {
    private String material;

    public SchoolAccessory(String id, String name, double unitPrice,
                           int quantity, int reorderLevel, String material) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setCategoryField(material);
    }

    public String getMaterial() {
        return material;
    }

    @Override
    public String getCategory() {
        return "School Accessory";
    }

    @Override
    public String getCategoryDetails() {
        return "Material: " + material;
    }

    @Override
    public String getCategoryFieldLabel() {
        return "Material";
    }

    @Override
    public void setCategoryField(String value) {
        this.material = requireText(value, "Material");
    }
}
