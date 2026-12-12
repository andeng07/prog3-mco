package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.menu.Category;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.persistence.IngredientRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.view.Format;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class MenuController {
    @FXML private Button addMenuItemButton;
    @FXML private Button editMenuItemButton;
    @FXML private Button removeMenuItemButton;
    @FXML private Button toggleAvailabilityButton;

    @FXML private TableView<MenuItem> menuTable;
    @FXML private TableColumn<MenuItem, String> menuIdColumn;
    @FXML private TableColumn<MenuItem, String> menuNameColumn;
    @FXML private TableColumn<MenuItem, String> menuCategoryColumn;
    @FXML private TableColumn<MenuItem, String> menuPriceColumn;
    @FXML private TableColumn<MenuItem, String> menuDiscountColumn;
    @FXML private TableColumn<MenuItem, String> menuStatusColumn;

    private EateryAccount account;
    private MenuItemRepository menuItemRepository;
    private IngredientRepository ingredientRepository;

    private record FormData(
            Name name,
            String description,
            Category category,
            Price price,
            int discountPercent,
            List<Ingredient> ingredients
    ) {
    }

    private record ParseResult(FormData data, String error) {
    }

    @FXML
    private void initialize() {
        configureTable();

        menuTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    boolean selected = newValue != null;

                    editMenuItemButton.setDisable(!selected);
                    removeMenuItemButton.setDisable(!selected);
                    toggleAvailabilityButton.setDisable(!selected);
                });

        editMenuItemButton.setDisable(true);
        removeMenuItemButton.setDisable(true);
        toggleAvailabilityButton.setDisable(true);
    }

    private void configureTable() {
        menuIdColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.shortId(cell.getValue().getId())));

        menuNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getName().getValue()));

        menuCategoryColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCategory().toString()));

        menuPriceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.peso(cell.getValue().getPrice())));

        menuDiscountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().hasDiscount()
                                ? cell.getValue().getDiscountPercent() + "%"
                                : "-"));

        menuStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));
    }

    public void initialize(
            EateryAccount account,
            MenuItemRepository menuItemRepository,
            IngredientRepository ingredientRepository
    ) {
        this.account = account;
        this.menuItemRepository = menuItemRepository;
        this.ingredientRepository = ingredientRepository;

        refresh();
    }

    public void refresh() {
        menuTable.getItems().setAll(menuItemRepository.getMenuItems(account.getEateryId()));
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


    private String describe(Name.Error error) {
        if (error instanceof Name.Error.NameBlank) {
            return "The menu item name cannot be blank.";
        } else if (error instanceof Name.Error.NameTooShort e) {
            return "The name must contain at least " + e.getMinimumLength() + " characters.";
        } else if (error instanceof Name.Error.NameTooLong e) {
            return "The name must not exceed " + e.getMaximumLength() + " characters.";
        }

        return "Invalid name.";
    }

    private ParseResult parse(
            String nameText,
            String descriptionText,
            Category category,
            String priceText,
            String discountText,
            List<Ingredient> ingredients
    ) {
        Result<Name, Name.Error> nameResult = Name.of(nameText.trim());

        if (nameResult.isFailure()) {
            return new ParseResult(null, describe(nameResult.getError()));
        }

        if (category == null) {
            return new ParseResult(null, "Choose a category.");
        }

        long centavos;

        try {
            centavos = new BigDecimal(priceText.trim())
                    .setScale(2, RoundingMode.UNNECESSARY)
                    .movePointRight(2)
                    .longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return new ParseResult(null, "Enter a valid price with up to two decimal places.");
        }

        Result<Price, Price.Error> priceResult = Price.ofCentavos(centavos);

        if (priceResult.isFailure()) {
            return new ParseResult(null, "The price cannot be negative.");
        }

        int discount;

        try {
            discount = Integer.parseInt(discountText.trim());
        } catch (NumberFormatException e) {
            return new ParseResult(null, "Discount must be a whole number from 0 to 100.");
        }

        if (discount < 0 || discount > 100) {
            return new ParseResult(null, "Discount must be a whole number from 0 to 100.");
        }

        String description = descriptionText.isBlank() ? null : descriptionText.trim();

        return new ParseResult(
                new FormData(nameResult.getValue(), description, category, priceResult.getValue(), discount, ingredients),
                null
        );
    }

    private Optional<FormData> showForm(String title, MenuItem existing) {
        List<Ingredient> allIngredients = ingredientRepository.getIngredients(account.getEateryId());

        Dialog<FormData> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        TextField nameField = new TextField(existing == null ? "" : existing.getName().getValue());
        TextField descriptionField = new TextField(
                existing == null || existing.getDescription() == null ? "" : existing.getDescription());

        ComboBox<Category> categoryBox = new ComboBox<>(FXCollections.observableArrayList(Category.values()));
        categoryBox.setValue(existing == null ? Category.SOLO_MEALS : existing.getCategory());

        TextField priceField = new TextField(
                existing == null ? "" : String.format("%.2f", existing.getPrice().getCentavos() / 100.0));
        TextField discountField = new TextField(
                existing == null ? "0" : String.valueOf(existing.getDiscountPercent()));

        ListView<Ingredient> ingredientList = new ListView<>(FXCollections.observableArrayList(allIngredients));
        ingredientList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        ingredientList.setPrefHeight(130);
        ingredientList.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Ingredient item, boolean empty) {
                super.updateItem(item, empty);

                setText(empty || item == null
                        ? null
                        : item.getName().getValue() + (item.isAvailable() ? "" : " (unavailable)"));
            }
        });

        if (existing != null) {
            Set<UUID> linked = new HashSet<>();
            for (Id<Ingredient, UUID> id : menuItemRepository.getIngredientIds(existing.getId())) {
                linked.add(id.getValue());
            }

            for (int i = 0; i < allIngredients.size(); i++) {
                if (linked.contains(allIngredients.get(i).getId().getValue())) {
                    ingredientList.getSelectionModel().select(i);
                }
            }
        }

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #d32f2f;");
        errorLabel.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 10, 0, 10));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descriptionField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryBox, 1, 2);
        grid.add(new Label("Base price (₱):"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Discount (%):"), 0, 4);
        grid.add(discountField, 1, 4);
        grid.add(new Label("Ingredients:"), 0, 5);
        grid.add(ingredientList, 1, 5);
        grid.add(errorLabel, 0, 6, 2, 1);

        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            ParseResult result = parse(
                    nameField.getText(),
                    descriptionField.getText(),
                    categoryBox.getValue(),
                    priceField.getText(),
                    discountField.getText(),
                    List.copyOf(ingredientList.getSelectionModel().getSelectedItems())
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
                    descriptionField.getText(),
                    categoryBox.getValue(),
                    priceField.getText(),
                    discountField.getText(),
                    List.copyOf(ingredientList.getSelectionModel().getSelectedItems())
            ).data();
        });

        return dialog.showAndWait();
    }

    private List<Id<Ingredient, UUID>> idsOf(List<Ingredient> ingredients) {
        return ingredients.stream().map(Ingredient::getId).toList();
    }


    @FXML
    private void handleAddMenuItem() {
        Optional<FormData> form = showForm("Add Menu Item", null);

        if (form.isEmpty()) return;

        FormData data = form.get();
        boolean allIngredientsAvailable = data.ingredients().stream().allMatch(Ingredient::isAvailable);

        MenuItem item = new MenuItem(
                new Id<>(UUID.randomUUID()),
                account.getEateryId(),
                data.name(),
                data.description(),
                data.category(),
                data.price(),
                data.discountPercent(),
                allIngredientsAvailable ? MenuItem.Status.AVAILABLE : MenuItem.Status.UNAVAILABLE
        );

        if (!menuItemRepository.save(item) || !menuItemRepository.setIngredients(item.getId(), idsOf(data.ingredients()))) {
            showError("Error", "The menu item could not be saved.");
            refresh();
            return;
        }

        refresh();
        showInformation("Menu Item Added", "The menu item was added successfully.");
    }

    @FXML
    private void handleEditMenuItem() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();

        if (selected == null) return;

        Optional<FormData> form = showForm("Edit Menu Item", selected);

        if (form.isEmpty()) return;

        FormData data = form.get();

        selected.setName(data.name());
        selected.setDescription(data.description());
        selected.setCategory(data.category());
        selected.setPrice(data.price());
        selected.setDiscountPercent(data.discountPercent());

        if (!data.ingredients().stream().allMatch(Ingredient::isAvailable)) {
            selected.makeUnavailable();
        }

        if (!menuItemRepository.save(selected) || !menuItemRepository.setIngredients(selected.getId(), idsOf(data.ingredients()))) {
            showError("Error", "The menu item could not be updated.");
            refresh();
            return;
        }

        refresh();
        showInformation("Menu Item Updated", "The menu item was updated successfully.");
    }

    @FXML
    private void handleRemoveMenuItem() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();

        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Menu Item");
        confirmation.setHeaderText("Remove " + selected.getName().getValue() + "?");
        confirmation.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        menuItemRepository.delete(selected.getId());

        refresh();
    }

    @FXML
    private void handleToggleAvailability() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();

        if (selected == null) return;

        if (selected.isAvailable()) {
            selected.makeUnavailable();
        } else {
            selected.makeAvailable();
        }

        menuItemRepository.save(selected);

        refresh();
    }
}
