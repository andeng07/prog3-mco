package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
import ph.edu.dlsu.kiosk.persistence.IngredientRepository;

import java.util.Optional;
import java.util.UUID;

public class IngredientsController {
    @FXML private Button addIngredientButton;
    @FXML private Button editIngredientButton;
    @FXML private Button toggleIngredientButton;
    @FXML private Button removeIngredientButton;

    @FXML private TableView<Ingredient> ingredientsTable;
    @FXML private TableColumn<Ingredient, String> ingredientIdColumn;
    @FXML private TableColumn<Ingredient, String> ingredientNameColumn;
    @FXML private TableColumn<Ingredient, String> ingredientStatusColumn;

    private EateryAccount account;
    private IngredientRepository ingredientRepository;

    @FXML
    private void initialize() {
        ingredientIdColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getId().getValue().toString().substring(0, 8).toUpperCase()));

        ingredientNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getName().getValue()));

        ingredientStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().isAvailable() ? "AVAILABLE" : "UNAVAILABLE"));

        ingredientsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> updateButtons());

        updateButtons();
    }

    public void initialize(EateryAccount account, IngredientRepository ingredientRepository) {
        this.account = account;
        this.ingredientRepository = ingredientRepository;

        refresh();
    }

    public void refresh() {
        ingredientsTable.getItems().setAll(ingredientRepository.getIngredients(account.getEateryId()));
        updateButtons();
    }

    private void updateButtons() {
        boolean noSelection = ingredientsTable.getSelectionModel().getSelectedItem() == null;

        editIngredientButton.setDisable(noSelection);
        toggleIngredientButton.setDisable(noSelection);
        removeIngredientButton.setDisable(noSelection);
    }

    private Optional<Name> askName(String title, String initialValue) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setContentText("Name:");

        Optional<String> input = dialog.showAndWait();

        if (input.isEmpty()) return Optional.empty();

        Result<Name, Name.Error> result = Name.of(input.get().trim());

        if (result.isFailure()) {
            Name.Error error = result.getError();
            String message = "Invalid name.";

            if (error instanceof Name.Error.NameBlank) {
                message = "The ingredient name cannot be blank.";
            } else if (error instanceof Name.Error.NameTooShort e) {
                message = "The name must contain at least " + e.getMinimumLength() + " characters.";
            } else if (error instanceof Name.Error.NameTooLong e) {
                message = "The name must not exceed " + e.getMaximumLength() + " characters.";
            }

            showError("Invalid Name", message);
            return Optional.empty();
        }

        return Optional.of(result.getValue());
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddIngredient() {
        Optional<Name> name = askName("Add Ingredient", "");
        if (name.isEmpty()) return;

        Ingredient ingredient = new Ingredient(
                new Id<>(UUID.randomUUID()),
                account.getEateryId(),
                name.get(),
                Ingredient.Status.AVAILABLE
        );

        if (!ingredientRepository.save(ingredient)) {
            showError("Error", "The ingredient could not be saved.");
        }

        refresh();
    }

    @FXML
    private void handleEditIngredient() {
        Ingredient selected = ingredientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Optional<Name> name = askName("Rename Ingredient", selected.getName().getValue());
        if (name.isEmpty()) return;

        selected.setName(name.get());

        if (!ingredientRepository.save(selected)) {
            showError("Error", "The ingredient could not be updated.");
        }

        refresh();
    }

    @FXML
    private void handleToggleIngredient() {
        Ingredient selected = ingredientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (selected.isAvailable()) {
            selected.makeUnavailable();
        } else {
            selected.makeAvailable();
        }

        if (!ingredientRepository.save(selected)) {
            showError("Error", "The ingredient could not be updated.");
        }

        refresh();
    }

    @FXML
    private void handleRemoveIngredient() {
        Ingredient selected = ingredientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove Ingredient");
        confirmation.setHeaderText("Remove " + selected.getName().getValue() + "?");
        confirmation.setContentText("It will also be removed from every menu item that uses it.");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        ingredientRepository.delete(selected.getId());
        refresh();
    }
}
