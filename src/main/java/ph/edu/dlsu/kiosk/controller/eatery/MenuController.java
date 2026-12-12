package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.category.Category;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.persistence.CategoryRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.view.Format;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class MenuController {
    private static final String FIELD_STYLE =
            "-fx-background-color: #f4f9f6; -fx-border-color: #c2dcd0; -fx-border-radius: 8; "
                    + "-fx-background-radius: 8; -fx-padding: 7 10;";

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-background-radius: 12; "
                    + "-fx-border-color: #d8e6de; -fx-border-radius: 12; -fx-padding: 14; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0, 77, 37, 0.08), 10, 0, 0, 3);";

    private static final String LIGHT_BUTTON =
            "-fx-background-color: #e6f2ec; -fx-text-fill: #00562b; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 12; "
                    + "-fx-cursor: hand;";

    private static final String DANGER_BUTTON =
            "-fx-background-color: #fdecea; -fx-text-fill: #c62828; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 12; "
                    + "-fx-cursor: hand;";

    @FXML private Label menuCountLabel;
    @FXML private FlowPane menuBox;

    private EateryAccount account;
    private MenuItemRepository menuItemRepository;
    private CategoryRepository categoryRepository;

    private final Map<UUID, String> categoryNames = new HashMap<>();

    private record FormData(Name name, Category category, Price price) {
    }

    private record ParseResult(FormData data, String error) {
    }

    public void initialize(
            EateryAccount account,
            MenuItemRepository menuItemRepository,
            CategoryRepository categoryRepository
    ) {
        this.account = account;
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;

        refresh();
    }

    public void refresh() {
        categoryNames.clear();
        for (Category category : categoryRepository.getCategories(account.getEateryId())) {
            categoryNames.put(category.getId().getValue(), category.getName().getValue());
        }

        List<MenuItem> items = menuItemRepository.getMenuItems(account.getEateryId());

        long available = items.stream().filter(MenuItem::isAvailable).count();
        menuCountLabel.setText(
                items.size() + (items.size() == 1 ? " item" : " items")
                        + (items.isEmpty() ? "" : "  •  " + available + " available")
        );

        menuBox.getChildren().clear();

        if (items.isEmpty()) {
            menuBox.getChildren().add(emptyState());
            return;
        }

        for (MenuItem item : items) {
            menuBox.getChildren().add(menuCard(item));
        }
    }

    private Node menuCard(MenuItem item) {
        VBox card = new VBox(8);
        card.setPrefWidth(300);
        card.setMinWidth(270);
        card.setStyle(CARD_STYLE);

        Label category = new Label(
                categoryNames.getOrDefault(item.getCategoryId().getValue(), "Uncategorized")
                        .toUpperCase()
        );
        category.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #5a6e63;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox top = new HBox(8, category, spacer, availabilityBadge(item));
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(item.getName().getValue());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label price = new Label(Format.peso(item.getPrice()));
        price.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

        Button edit = new Button("Edit");
        edit.setStyle(LIGHT_BUTTON);
        edit.setOnAction(event -> editMenuItem(item));

        Button toggle = new Button(item.isAvailable() ? "Mark Unavailable" : "Mark Available");
        toggle.setStyle(LIGHT_BUTTON);
        toggle.setOnAction(event -> toggleAvailability(item));

        Button remove = new Button("Remove");
        remove.setStyle(DANGER_BUTTON);
        remove.setOnAction(event -> removeMenuItem(item));

        FlowPane actions = new FlowPane(8, 8, edit, toggle, remove);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(top, name, price, new Separator(), actions);
        return card;
    }

    private Label availabilityBadge(MenuItem item) {
        Label badge = new Label(item.isAvailable() ? "AVAILABLE" : "UNAVAILABLE");
        badge.setStyle(item.isAvailable()
                ? "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                        + "-fx-background-color: #e6f2ec; -fx-background-radius: 20; -fx-padding: 3 10;"
                : "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #c62828; "
                        + "-fx-background-color: #fdecea; -fx-background-radius: 20; -fx-padding: 3 10;");
        return badge;
    }

    private Node emptyState() {
        VBox box = new VBox(6);
        box.setPrefWidth(300);
        box.setMinWidth(260);
        box.setStyle(CARD_STYLE);

        Label title = new Label("No menu items yet");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label hint = new Label("Use + Add Item to build this eatery's menu.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        box.getChildren().addAll(title, hint);
        return box;
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String describeNameError(Name.Error error) {
        if (error instanceof Name.Error.NameBlank) {
            return "cannot be blank.";
        } else if (error instanceof Name.Error.NameTooShort e) {
            return "must be at least " + e.getMinimumLength() + " characters.";
        } else if (error instanceof Name.Error.NameTooLong e) {
            return "must not exceed " + e.getMaximumLength() + " characters.";
        }

        return "is invalid.";
    }

    private ParseResult parse(String nameText, Category category, String priceText) {
        Result<Name, Name.Error> nameResult = Name.of(nameText.trim());

        if (nameResult.isFailure()) {
            return new ParseResult(null, "Name: " + describeNameError(nameResult.getError()));
        }

        if (category == null) {
            return new ParseResult(null, "Choose or add a category.");
        }

        long centavos;

        try {
            centavos = new BigDecimal(priceText.trim())
                    .setScale(2, RoundingMode.UNNECESSARY)
                    .movePointRight(2)
                    .longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return new ParseResult(null, "Price: enter a valid amount with up to two decimal places.");
        }

        Result<Price, Price.Error> priceResult = Price.ofCentavos(centavos);

        if (priceResult.isFailure()) {
            return new ParseResult(null, "Price: the price cannot be negative.");
        }

        return new ParseResult(
                new FormData(nameResult.getValue(), category, priceResult.getValue()),
                null
        );
    }

    private Optional<FormData> showForm(String title, MenuItem existing) {
        Dialog<FormData> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(existing == null
                ? "Add a new item to this eatery's menu."
                : "Update this menu item's details.");

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        ObservableList<Category> categories = FXCollections.observableArrayList(
                categoryRepository.getCategories(account.getEateryId())
        );

        TextField nameField = new TextField(
                existing == null ? "" : existing.getName().getValue()
        );
        nameField.setPromptText("e.g. Chicken Adobo");

        ComboBox<Category> categoryBox = new ComboBox<>(categories);
        categoryBox.setPromptText("Select a category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getName().getValue();
            }

            @Override
            public Category fromString(String string) {
                return null;
            }
        });

        if (existing != null) {
            categories.stream()
                    .filter(it -> it.getId().equals(existing.getCategoryId()))
                    .findFirst()
                    .ifPresent(categoryBox::setValue);
        }

        Button newCategoryButton = new Button("New...");
        newCategoryButton.setStyle(
                "-fx-background-color: #e6f2ec; -fx-text-fill: #00562b; -fx-font-weight: bold; "
                        + "-fx-background-radius: 8; -fx-padding: 7 12; -fx-cursor: hand;"
        );
        newCategoryButton.setOnAction(event ->
                promptNewCategory(categories, categoryBox)
        );

        HBox categoryRow = new HBox(8, categoryBox, newCategoryButton);
        HBox.setHgrow(categoryBox, Priority.ALWAYS);

        TextField priceField = new TextField(
                existing == null
                        ? ""
                        : String.format("%.2f", existing.getPrice().getCentavos() / 100.0)
        );
        priceField.setPromptText("0.00");

        for (TextField field : new TextField[]{nameField, priceField}) {
            field.setStyle(FIELD_STYLE);
            field.setMaxWidth(Double.MAX_VALUE);
        }

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(9);
        grid.setPadding(new Insets(14, 14, 4, 14));
        grid.setPrefWidth(460);

        Label section = new Label("Menu item details");
        section.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                + "-fx-padding: 0 0 2 0;");
        grid.add(section, 0, 0, 2, 1);

        addRow(grid, 1, "Name *", nameField);
        addRow(grid, 2, "Category *", categoryRow);
        addRow(grid, 3, "Base price (₱) *", priceField);
        grid.add(errorLabel, 0, 4, 2, 1);

        Label hint = new Label("Tip: use New... to create a category without leaving this form.");
        hint.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63;");
        hint.setWrapText(true);
        grid.add(hint, 0, 5, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(500);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.setStyle(
                "-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
                        + "-fx-background-radius: 8; -fx-padding: 7 18; -fx-cursor: hand;"
        );

        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            ParseResult result = parse(
                    nameField.getText(),
                    categoryBox.getValue(),
                    priceField.getText()
            );

            if (result.error() != null) {
                errorLabel.setText(result.error());
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != saveType) return null;

            return parse(
                    nameField.getText(),
                    categoryBox.getValue(),
                    priceField.getText()
            ).data();
        });

        return dialog.showAndWait();
    }

    private void addRow(GridPane grid, int row, String label, javafx.scene.Node control) {
        Label fieldLabel = new Label(label);
        fieldLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");
        grid.add(fieldLabel, 0, row);
        grid.add(control, 1, row);
    }

    private void promptNewCategory(
            ObservableList<Category> categories,
            ComboBox<Category> categoryBox
    ) {
        Dialog<Category> dialog = new Dialog<>();
        dialog.setTitle("New Category");
        dialog.setHeaderText("Create a category for this eatery's menu.");

        ButtonType createType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Rice Meals");
        nameField.setStyle(FIELD_STYLE);
        nameField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(9);
        grid.setPadding(new Insets(14, 14, 4, 14));
        grid.setPrefWidth(360);
        grid.add(new Label("Category name *"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(errorLabel, 0, 1, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setPrefWidth(400);

        Button createButton = (Button) dialog.getDialogPane().lookupButton(createType);
        createButton.setStyle(
                "-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
                        + "-fx-background-radius: 8; -fx-padding: 7 18; -fx-cursor: hand;"
        );

        final Category[] createdCategory = {null};

        createButton.addEventFilter(ActionEvent.ACTION, event -> {
            Result<Name, Name.Error> nameResult = Name.of(nameField.getText().trim());

            if (nameResult.isFailure()) {
                errorLabel.setText("Category name: " + describeNameError(nameResult.getError()));
                event.consume();
                return;
            }

            boolean duplicate = categories.stream().anyMatch(it ->
                    it.getName().getValue().equalsIgnoreCase(nameResult.getValue().getValue())
            );

            if (duplicate) {
                errorLabel.setText("A category with that name already exists.");
                event.consume();
                return;
            }

            Category category = new Category(
                    new Id<>(UUID.randomUUID()),
                    account.getEateryId(),
                    nameResult.getValue()
            );

            if (!categoryRepository.save(category)) {
                errorLabel.setText("The category could not be saved. Please try again.");
                event.consume();
                return;
            }

            createdCategory[0] = category;
        });

        dialog.setResultConverter(button ->
                button == createType ? createdCategory[0] : null
        );

        Optional<Category> created = dialog.showAndWait();

        if (created.isEmpty()) return;

        Category category = created.get();
        categories.add(category);
        categoryBox.setValue(category);
        categoryNames.put(category.getId().getValue(), category.getName().getValue());
    }

    @FXML
    private void handleAddMenuItem() {
        Optional<FormData> form = showForm("Add Menu Item", null);

        if (form.isEmpty()) return;

        FormData data = form.get();

        MenuItem item = new MenuItem(
                new Id<>(UUID.randomUUID()),
                account.getEateryId(),
                data.category().getId(),
                data.name(),
                data.price(),
                MenuItem.Status.AVAILABLE
        );

        if (!menuItemRepository.save(item)) {
            showError("Error", "The menu item could not be saved.");
            refresh();
            return;
        }

        refresh();
        showInformation("Menu Item Added", "The menu item was added successfully.");
    }

    private void editMenuItem(MenuItem selected) {
        Optional<FormData> form = showForm("Edit Menu Item", selected);

        if (form.isEmpty()) return;

        FormData data = form.get();

        selected.setName(data.name());
        selected.setCategoryId(data.category().getId());
        selected.setPrice(data.price());

        if (!menuItemRepository.save(selected)) {
            showError("Error", "The menu item could not be updated.");
            refresh();
            return;
        }

        refresh();
        showInformation("Menu Item Updated", "The menu item was updated successfully.");
    }

    private void removeMenuItem(MenuItem selected) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Menu Item");
        confirmation.setHeaderText("Remove " + selected.getName().getValue() + "?");
        confirmation.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        menuItemRepository.delete(selected.getId());

        refresh();
    }

    private void toggleAvailability(MenuItem selected) {
        if (selected.isAvailable()) {
            selected.makeUnavailable();
        } else {
            selected.makeAvailable();
        }

        menuItemRepository.save(selected);

        refresh();
    }
}
