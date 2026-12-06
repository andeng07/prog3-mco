package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.menu.*;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.persistence.IngredientRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuController {
    @FXML private Button addMenuItemButton;
    @FXML private Button editMenuItemButton;
    @FXML private Button removeMenuItemButton;
    @FXML private Button toggleAvailabilityButton;

    @FXML private TableView<MenuItem> menuTable;
    @FXML private TableColumn<MenuItem, String> menuIdColumn;
    @FXML private TableColumn<MenuItem, String> menuNameColumn;
    @FXML private TableColumn<MenuItem, String> menuPriceColumn;
    @FXML private TableColumn<MenuItem, String> menuStatusColumn;

    private EateryAccount account;
    private MenuItemRepository menuItemRepository;
    private IngredientRepository ingredientRepository;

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
                new SimpleStringProperty(
                        String.valueOf(cell.getValue().getId().getValue())
                )
        );

        menuNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getName().getValue()
                )
        );

        menuPriceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        formatPrice(cell.getValue().getPrice())
                )
        );

        menuStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().isAvailable()
                                ? "AVAILABLE"
                                : "UNAVAILABLE"
                )
        );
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
        menuTable.getItems().setAll(
                menuItemRepository.getMenuItems().stream()
                        .filter(item ->
                                item.getEateryId().equals(account.getEateryId())
                        )
                        .toList()
        );
    }


    private String formatPrice(Price price) {
        return String.format("₱%.2f", price.getValue() / 100.0);
    }

    private int getNextId() {
        return menuItemRepository.getMenuItems().stream()
                .mapToInt(item -> item.getId().getValue())
                .max()
                .orElse(0) + 1;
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

    private Optional<String> showInputDialog(
            String title,
            String header,
            String prompt,
            String initialValue
    ) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);

        return dialog.showAndWait();
    }

    private Optional<Name> parseName(String input) {
        Result<Name, Name.Error> result = Name.of(input);

        if (result.isFailure()) {
            Name.Error error = result.getError();

            if (error instanceof Name.Error.NameBlank) {
                showError("Invalid Name", "The menu item name cannot be blank.");
            } else if (error instanceof Name.Error.NameTooShort e) {
                showError("Invalid Name",
                        "The name must contain at least "
                                + e.getMinimumLength() + " characters.");
            } else if (error instanceof Name.Error.NameTooLong e) {
                showError("Invalid Name",
                        "The name must not exceed "
                                + e.getMaximumLength() + " characters.");
            }

            return Optional.empty();
        }

        return Optional.of(result.getValue());
    }

    private Optional<Price> parsePrice(String input) {
        try {
            long centavos = new BigDecimal(input.trim())
                    .setScale(2, RoundingMode.UNNECESSARY)
                    .movePointRight(2)
                    .longValueExact();

            Result<Price, Price.Error> result =
                    Price.ofCentavos(centavos);

            if (result.isFailure()) {
                showError("Invalid Price", "The price cannot be negative.");
                return Optional.empty();
            }

            return Optional.of(result.getValue());

        } catch (NumberFormatException | ArithmeticException e) {
            showError(
                    "Invalid Price",
                    "Enter a valid price with up to two decimal places."
            );
            return Optional.empty();
        }
    }

    private Optional<List<Id<Ingredient, Integer>>> parseIngredients(
            String input
    ) {
        List<Id<Ingredient, Integer>> ingredientIds = new ArrayList<>();

        if (input.isBlank()) {
            return Optional.of(ingredientIds);
        }

        try {
            for (String token : input.split(",")) {
                int id = Integer.parseInt(token.trim());
                Id<Ingredient, Integer> ingredientId = new Id<>(id);

                Optional<Ingredient> ingredient =
                        ingredientRepository.getIngredient(ingredientId);

                if (ingredient.isEmpty()) {
                    showError(
                            "Invalid Ingredient",
                            "Ingredient ID " + id + " does not exist."
                    );
                    return Optional.empty();
                }

                if (!ingredient.get().getEateryId()
                        .equals(account.getEateryId())) {
                    showError(
                            "Invalid Ingredient",
                            "Ingredient ID " + id
                                    + " does not belong to your eatery."
                    );
                    return Optional.empty();
                }

                if (ingredientIds.contains(ingredientId)) {
                    showError(
                            "Invalid Ingredients",
                            "Duplicate ingredient ID: " + id
                    );
                    return Optional.empty();
                }

                ingredientIds.add(ingredientId);
            }

            return Optional.of(ingredientIds);

        } catch (NumberFormatException e) {
            showError(
                    "Invalid Ingredients",
                    "Enter ingredient IDs separated by commas."
            );
            return Optional.empty();
        }
    }

    @FXML
    private void handleAddMenuItem() {
        Optional<String> nameInput = showInputDialog(
                "Add Menu Item",
                "New Menu Item",
                "Name:",
                ""
        );

        if (nameInput.isEmpty()) return;

        Optional<Name> name = parseName(nameInput.get());
        if (name.isEmpty()) return;

        Optional<String> priceInput = showInputDialog(
                "Add Menu Item",
                "Menu Item Price",
                "Price (₱):",
                "0.00"
        );

        if (priceInput.isEmpty()) return;

        Optional<Price> price = parsePrice(priceInput.get());
        if (price.isEmpty()) return;


        MenuItem item = new MenuItem(
                new Id<>(getNextId()),
                account.getEateryId(),
                name.get(),
                price.get(),
                MenuItem.Status.AVAILABLE
        );

        menuItemRepository.save(item);

        refresh();

        showInformation("Menu Item Added", "The menu item was added successfully.");
    }

    @FXML
    private void handleEditMenuItem() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();

        if (selected == null) return;

        Optional<String> nameInput = showInputDialog(
                "Edit Menu Item",
                "Edit Menu Item Name",
                "Name:",
                selected.getName().getValue()
        );

        if (nameInput.isEmpty()) return;

        Optional<Name> name = parseName(nameInput.get());
        if (name.isEmpty()) return;

        Optional<String> priceInput = showInputDialog(
                "Edit Menu Item",
                "Edit Menu Item Price",
                "Price (₱):",
                String.format("%.2f", selected.getPrice().getValue() / 100.0)
        );

        if (priceInput.isEmpty()) return;

        Optional<Price> price = parsePrice(priceInput.get());
        if (price.isEmpty()) return;

        selected.setName(name.get());
        selected.setPrice(price.get());

        menuItemRepository.save(selected);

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
        confirmation.setContentText(
                "This action cannot be undone."
        );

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
