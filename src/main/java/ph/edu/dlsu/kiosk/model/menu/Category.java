package ph.edu.dlsu.kiosk.model.menu;

public enum Category {
    BUDGET_MEALS("Budget Meals"),
    SOLO_MEALS("Solo Meals"),
    PROMOS("Promos"),
    DESSERT("Dessert"),
    BEVERAGES("Beverages"),
    ADDONS("Add-ons");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
