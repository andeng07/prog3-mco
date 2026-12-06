
package ph.edu.dlsu.kiosk.controller.admin;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;

import java.util.Optional;

public class EateriesController {
    @FXML private Button addEateryButton;
    @FXML private Button editEateryButton;
    @FXML private Button deleteEateryButton;

    @FXML private TableView<Eatery> eateriesTable;
    @FXML private TableColumn<Eatery, Integer> eateryIdColumn;
    @FXML private TableColumn<Eatery, String> eateryNameColumn;
    @FXML private TableColumn<Eatery, String> eateryEmailColumn;
    @FXML private TableColumn<Eatery, String> eateryPhoneColumn;
    @FXML private TableColumn<Eatery, String> eateryLocationColumn;
    @FXML private TableColumn<Eatery, String> eateryStatusColumn;

    private final ObservableList<Eatery> eateries =
            FXCollections.observableArrayList();

    private EateryRepository eateryRepository;
    private AccountRepository accountRepository;

    @FXML
    private void initialize() {
        eateryIdColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getId().getValue()
                )
        );

        eateryNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getName().getValue()
                )
        );

        eateryEmailColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getEmail().getValue()
                )
        );

        eateryPhoneColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getPhoneNumber().getValue()
                )
        );

        eateryLocationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getLocation().getValue()
                )
        );

        eateryStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().isOpen() ? "Open" : "Closed"
                )
        );

        eateriesTable.setItems(eateries);

        eateriesTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    boolean nothingSelected = newValue == null;
                    editEateryButton.setDisable(nothingSelected);
                    deleteEateryButton.setDisable(nothingSelected);
                });

        editEateryButton.setDisable(true);
        deleteEateryButton.setDisable(true);
    }

    public void initialize(
            EateryRepository eateryRepository,
            AccountRepository accountRepository
    ) {
        this.eateryRepository = eateryRepository;
        this.accountRepository = accountRepository;

        loadEateries();
    }

    private void loadEateries() {
        eateries.setAll(eateryRepository.getEateries());
    }

    // ---------------------------------------------------------
    // Add
    // ---------------------------------------------------------

    @FXML
    private void handleAddEatery() {
        EateryForm form = new EateryForm(false);

        Optional<ButtonType> result = showForm(
                "Add Eatery",
                "Enter the eatery and initial account details.",
                form
        );

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        Name name = parseName(form.eateryName.getText(), "Eatery name");
        if (name == null) return;

        Email email = parseEmail(form.eateryEmail.getText());
        if (email == null) return;

        PhoneNumber phone = parsePhone(form.phoneNumber.getText());
        if (phone == null) return;

        Name location = parseName(form.location.getText(), "Location");
        if (location == null) return;

        AccountName accountName = parseAccountName(
                form.firstName.getText(),
                form.middleName.getText(),
                form.lastName.getText()
        );

        if (accountName == null) return;

        Email accountEmail = parseEmail(form.accountEmail.getText());
        if (accountEmail == null) return;

        Password password = parsePassword(form.password.getText());
        if (password == null) return;

        if (eateries.stream().anyMatch(it ->
                it.getEmail().equals(email))) {
            showError("An eatery with that email already exists.");
            return;
        }

        if (accountRepository.getAccount(accountEmail).isPresent()) {
            showError("An account with that email already exists.");
            return;
        }

        int eateryId = eateryRepository.getEateries().stream()
                .mapToInt(it -> it.getId().getValue())
                .max()
                .orElse(0) + 1;

        int accountId = accountRepository.getAccounts().stream()
                .mapToInt(it -> it.getId().getValue())
                .max()
                .orElse(0) + 1;

        Id<Eatery, Integer> newEateryId = new Id<>(eateryId);

        Eatery eatery = new Eatery(
                newEateryId,
                name,
                email,
                Eatery.Status.OPEN,
                phone,
                location
        );

        EateryAccount account = new EateryAccount(
                new Id<Account, Integer>(accountId),
                newEateryId,
                accountName,
                accountEmail,
                password,
                PermissionSet.empty()
        );

        // Save both records. Roll back if either save fails.
        if (!eateryRepository.save(eatery)) {
            showError("Unable to save the eatery.");
            return;
        }

        if (!accountRepository.save(account)) {
            eateryRepository.delete(newEateryId);
            showError("Unable to create the initial eatery account.");
            return;
        }

        loadEateries();
    }

    // ---------------------------------------------------------
    // Edit
    // ---------------------------------------------------------

    @FXML
    private void handleEditEatery() {
        Eatery selected = eateriesTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) return;

        EateryForm form = new EateryForm(true);

        form.eateryName.setText(selected.getName().getValue());
        form.eateryEmail.setText(selected.getEmail().getValue());
        form.phoneNumber.setText(selected.getPhoneNumber().getValue());
        form.location.setText(selected.getLocation().getValue());
        form.status.setValue(selected.isOpen()
                ? Eatery.Status.OPEN
                : Eatery.Status.CLOSED);

        Optional<ButtonType> result = showForm(
                "Edit Eatery",
                "Update eatery details.",
                form
        );

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        Name name = parseName(form.eateryName.getText(), "Eatery name");
        if (name == null) return;

        Email email = parseEmail(form.eateryEmail.getText());
        if (email == null) return;

        PhoneNumber phone = parsePhone(form.phoneNumber.getText());
        if (phone == null) return;

        Name location = parseName(form.location.getText(), "Location");
        if (location == null) return;

        boolean emailUsed = eateryRepository.getEateries().stream()
                .anyMatch(it ->
                        !it.getId().equals(selected.getId())
                                && it.getEmail().equals(email)
                );

        if (emailUsed) {
            showError("Another eatery already uses that email.");
            return;
        }

        selected.setName(name);
        selected.setEmail(email);
        selected.setPhoneNumber(phone);
        selected.setLocation(location);

        if (form.status.getValue() == Eatery.Status.OPEN) {
            selected.open();
        } else {
            selected.close();
        }

        eateryRepository.save(selected);
        loadEateries();
    }

    // ---------------------------------------------------------
    // Delete
    // ---------------------------------------------------------

    @FXML
    private void handleDeleteEatery() {
        Eatery selected = eateriesTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Eatery");
        confirmation.setHeaderText("Delete this eatery?");
        confirmation.setContentText(
                "Deleting " + selected.getName().getValue()
                        + " will also delete its associated eatery accounts."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        // Delete all accounts associated with this eatery.
        accountRepository.getAccounts().stream()
                .filter(EateryAccount.class::isInstance)
                .map(EateryAccount.class::cast)
                .filter(it -> it.getEateryId().equals(selected.getId()))
                .forEach(it -> accountRepository.delete(it.getId()));

        eateryRepository.delete(selected.getId());

        loadEateries();
    }

    // ---------------------------------------------------------
    // Dialog
    // ---------------------------------------------------------

    private Optional<ButtonType> showForm(
            String title,
            String header,
            EateryForm form
    ) {
        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(title);
        dialog.setHeaderText(header);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        dialog.getDialogPane().setContent(form.root);

        return dialog.showAndWait();
    }

    private static class EateryForm {
        final GridPane root = new GridPane();

        final TextField eateryName = new TextField();
        final TextField eateryEmail = new TextField();
        final TextField phoneNumber = new TextField();
        final TextField location = new TextField();

        final ChoiceBox<Eatery.Status> status =
                new ChoiceBox<>(
                        FXCollections.observableArrayList(Eatery.Status.values())
                );

        final TextField firstName = new TextField();
        final TextField middleName = new TextField();
        final TextField lastName = new TextField();
        final TextField accountEmail = new TextField();
        final PasswordField password = new PasswordField();

        EateryForm(boolean editing) {
            root.setPadding(new Insets(12));
            root.setHgap(10);
            root.setVgap(8);

            int row = 0;

            addRow(row++, "Eatery name", eateryName);
            addRow(row++, "Eatery email", eateryEmail);
            addRow(row++, "Phone number", phoneNumber);
            addRow(row++, "Location", location);

            if (editing) {
                status.setMaxWidth(Double.MAX_VALUE);
                addRow(row, "Status", status);
                return;
            }

            Label accountHeader = new Label("Initial Account");
            accountHeader.setStyle("-fx-font-weight: bold;");
            root.add(accountHeader, 0, row++, 2, 1);

            addRow(row++, "First name", firstName);
            addRow(row++, "Middle name (optional)", middleName);
            addRow(row++, "Last name", lastName);
            addRow(row++, "Account email", accountEmail);
            addRow(row, "Password", password);
        }

        private void addRow(int row, String label, Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
            root.add(new Label(label), 0, row);
            root.add(control, 1, row);
        }
    }

    // ---------------------------------------------------------
    // Validation
    // ---------------------------------------------------------

    private Name parseName(String value, String fieldName) {
        var result = Name.of(value.trim());

        if (result.isFailure()) {
            showError("Invalid " + fieldName + ": " + result.getError());
            return null;
        }

        return result.getValue();
    }

    private AccountName parseAccountName(
            String first,
            String middle,
            String last
    ) {
        var result = AccountName.of(
                first.trim(),
                middle.isBlank() ? null : middle.trim(),
                last.trim()
        );

        if (result.isFailure()) {
            showError("Invalid account name: " + result.getError());
            return null;
        }

        return result.getValue();
    }

    private Email parseEmail(String value) {
        var result = Email.of(value.trim());

        if (result.isFailure()) {
            showError("Invalid email address: " + result.getError());
            return null;
        }

        return result.getValue();
    }

    private PhoneNumber parsePhone(String value) {
        var result = PhoneNumber.of(value.trim());

        if (result.isFailure()) {
            showError("Invalid phone number: " + result.getError());
            return null;
        }

        return result.getValue();
    }

    private Password parsePassword(String value) {
        var result = Password.ofRaw(value);

        if (result.isFailure()) {
            showError("Invalid password: " + result.getError());
            return null;
        }

        return result.getValue();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eateries");
        alert.setHeaderText("Unable to process request");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
