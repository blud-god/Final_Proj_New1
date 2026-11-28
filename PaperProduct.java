/** A notebook, paper pack, or sticky-note product with a sheet count. */
public final class PaperProduct extends Product {
    private int sheetsPerPack;

    public PaperProduct(String id, String name, double unitPrice,
                        int quantity, int reorderLevel, int sheetsPerPack) {
        super(id, name, unitPrice, quantity, reorderLevel);
        setSheetsPerPack(sheetsPerPack);
    }

    public int getSheetsPerPack() {
        return sheetsPerPack;
    }

    public void setSheetsPerPack(int sheetsPerPack) {
        if (sheetsPerPack <= 0) {
            throw new IllegalArgumentException("Sheets per pack must be greater than zero.");
        }
        this.sheetsPerPack = sheetsPerPack;
    }

    @Override
    public String getCategory() {
        return "Paper Product";
    }

    @Override
    public String getCategoryDetails() {
        return "Sheets/pack: " + sheetsPerPack;
    }

    @Override
    public String getCategoryFieldLabel() {
        return "Sheets per pack (positive whole number)";
    }

    @Override
    public void setCategoryField(String value) {
        String checked = requireText(value, "Sheets per pack");
        final int sheets;
        try {
            sheets = Integer.parseInt(checked);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Sheets per pack must be a whole number.");
        }
        setSheetsPerPack(sheets);
    }
}
