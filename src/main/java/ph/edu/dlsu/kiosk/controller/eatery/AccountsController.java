
package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;

import java.util.Optional;

public class AccountsController {
    @FXML private Button addAccountButton;
    @FXML private Button editAccountButton;
    @FXML private Button deactivateAccountButton;

    @FXML private TableView<EateryAccount> accountsTable;
    @FXML private TableColumn<EateryAccount, Integer> accountIdColumn;
    @FXML private TableColumn<EateryAccount, Integer> accountEateryIdColumn;
    @FXML private TableColumn<EateryAccount, String> accountNameColumn;
    @FXML private TableColumn<EateryAccount, String> accountEmailColumn;

    private final ObservableList<EateryAccount> accounts =
            FXCollections.observableArrayList();

    private EateryAccount currentAccount;
    private AccountRepository accountRepository;

    @FXML
    private void initialize() {
        accountIdColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getId().getValue()
                )
        );

        accountEateryIdColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getEateryId().getValue()
                )
        );

        accountNameColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        formatName(cell.getValue().getName())
                )
        );

        accountEmailColumn.setCellValueFactory(
                cell -> new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getEmail().getValue()
                )
        );

        accountsTable.setItems(accounts);

        accountsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    boolean nothingSelected = newValue == null;
                    editAccountButton.setDisable(nothingSelected);
                    deactivateAccountButton.setDisable(nothingSelected);
                });

        editAccountButton.setDisable(true);
        deactivateAccountButton.setDisable(true);
    }

    public void initialize(
            EateryAccount account,
            AccountRepository accountRepository
    ) {
        this.currentAccount = account;
        this.accountRepository = accountRepository;

        loadAccounts();
    }

    private void loadAccounts() {
        accounts.setAll(
                accountRepository.getAccounts().stream()
                        .filter(EateryAccount.class::isInstance)
                        .map(EateryAccount.class::cast)
                        .filter(it -> it.getEateryId().equals(currentAccount.getEateryId()))
                        .toList()
        );
    }

    @FXML
    private void handleAddAccount() {
        Optional<String> firstName = prompt("Add Account", "First name");
        if (firstName.isEmpty()) return;

        Optional<String> middleName = prompt("Add Account", "Middle name (optional)");
        if (middleName.isEmpty()) return;

        Optional<String> lastName = prompt("Add Account", "Last name");
        if (lastName.isEmpty()) return;

        Optional<String> emailInput = prompt("Add Account", "Email address");
        if (emailInput.isEmpty()) return;

        Optional<String> passwordInput = promptPassword();
        if (passwordInput.isEmpty()) return;

        AccountName name = parseName(
                firstName.get(),
                middleName.get(),
                lastName.get()
        );

        if (name == null) return;

        Email email = parseEmail(emailInput.get());
        if (email == null) return;

        if (accountRepository.getAccount(email).isPresent()) {
            showError("An account with that email address already exists.");
            return;
        }

        Password password = parsePassword(passwordInput.get());
        if (password == null) return;

        int nextId = accountRepository.getAccounts().stream()
                .mapToInt(it -> it.getId().getValue())
                .max()
                .orElse(0) + 1;

        EateryAccount newAccount = new EateryAccount(
                new Id<Account, Integer>(nextId),
                currentAccount.getEateryId(),
                name,
                email,
                password,
                PermissionSet.empty()
        );

        accountRepository.save(newAccount);
        loadAccounts();
    }

    @FXML
    private void handleEditAccount() {
        EateryAccount selected = accountsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) return;

        Optional<String> firstName = prompt(
                "Edit Account",
                "First name",
                selected.getName().getFirstName().getValue()
        );
        if (firstName.isEmpty()) return;

        Optional<String> middleName = prompt(
                "Edit Account",
                "Middle name (optional)",
                selected.getName().getMiddleName() == null
                        ? ""
                        : selected.getName().getMiddleName().getValue()
        );
        if (middleName.isEmpty()) return;

        Optional<String> lastName = prompt(
                "Edit Account",
                "Last name",
                selected.getName().getLastName().getValue()
        );
        if (lastName.isEmpty()) return;

        Optional<String> emailInput = prompt(
                "Edit Account",
                "Email address",
                selected.getEmail().getValue()
        );
        if (emailInput.isEmpty()) return;

        AccountName name = parseName(
                firstName.get(),
                middleName.get(),
                lastName.get()
        );

        if (name == null) return;

        Email email = parseEmail(emailInput.get());
        if (email == null) return;

        boolean emailUsed = accountRepository.getAccount(email)
                .filter(it -> !it.getId().equals(selected.getId()))
                .isPresent();

        if (emailUsed) {
            showError("An account with that email address already exists.");
            return;
        }

        selected.setName(name);
        selected.setEmail(email);

        accountRepository.save(selected);
        loadAccounts();
    }

    @FXML
    private void handleDeactivateAccount() {
        EateryAccount selected = accountsTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Deactivate Account");
        confirmation.setHeaderText("Deactivate this account?");
        confirmation.setContentText(
                "The account for " + formatName(selected.getName())
                        + " will be permanently deleted."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        accountRepository.delete(selected.getId());
        loadAccounts();
    }

    private Optional<String> prompt(String title, String header) {
        return prompt(title, header, "");
    }

    private Optional<String> prompt(
            String title,
            String header,
            String initialValue
    ) {
        TextInputDialog dialog = new TextInputDialog(initialValue);
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(header + ":");

        return dialog.showAndWait();
    }

    private Optional<String> promptPassword() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Add Account");
        dialog.setHeaderText("Enter an account password");

        ButtonType confirmButton = new ButtonType(
                "Add",
                ButtonBar.ButtonData.OK_DONE
        );

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        dialog.getDialogPane().setContent(passwordField);
        dialog.getDialogPane().getButtonTypes().addAll(
                confirmButton,
                ButtonType.CANCEL
        );

        dialog.setResultConverter(button ->
                button == confirmButton ? passwordField.getText() : null
        );

        return dialog.showAndWait();
    }


    private AccountName parseName(
            String firstName,
            String middleName,
            String lastName
    ) {
        var result = AccountName.of(
                firstName,
                middleName.isBlank() ? null : middleName,
                lastName
        );

        if (result.isFailure()) {
            showNameError(result.getError());
            return null;
        }

        return result.getValue();
    }

    private Email parseEmail(String value) {
        var result = Email.of(value);

        if (result.isFailure()) {
            Email.Error error = result.getError();

            if (error instanceof Email.Error.EmailBlank) {
                showError("Email address cannot be blank.");
            } else if (error instanceof Email.Error.EmailTooLong e) {
                showError("Email address cannot exceed "
                        + e.getMaximumLength() + " characters.");
            } else {
                showError("Please enter a valid email address.");
            }

            return null;
        }

        return result.getValue();
    }

    private Password parsePassword(String value) {
        var result = Password.ofRaw(value);

        if (result.isFailure()) {
            Password.Error error = result.getError();

            if (error instanceof Password.Error.PasswordTooShort e) {
                showError("Password must contain at least "
                        + e.getMinLength() + " characters.");
            } else if (error instanceof Password.Error.PasswordTooLong e) {
                showError("Password cannot exceed "
                        + e.getMaxLength() + " characters.");
            } else {
                showError("Password contains invalid characters.");
            }

            return null;
        }

        return result.getValue();
    }

    private void showNameError(Name.Error error) {
        if (error instanceof Name.Error.NameBlank) {
            showError("Name cannot be blank.");
        } else if (error instanceof Name.Error.NameTooShort e) {
            showError("Name must contain at least "
                    + e.getMinimumLength() + " characters.");
        } else if (error instanceof Name.Error.NameTooLong e) {
            showError("Name cannot exceed "
                    + e.getMaximumLength() + " characters.");
        }
    }

    private String formatName(AccountName name) {
        String middle = name.getMiddleName() == null
                ? ""
                : name.getMiddleName().getValue();

        return String.join(
                " ",
                name.getFirstName().getValue(),
                middle,
                name.getLastName().getValue()
        ).replaceAll("\\s+", " ").trim();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Account");
        alert.setHeaderText("Unable to process account");
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleEditPermissions() {
        // Permissions are not handled on this page yet.
    }
}
