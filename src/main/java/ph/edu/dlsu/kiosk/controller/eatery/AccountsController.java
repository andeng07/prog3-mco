package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.account.variant.EateryPermission;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class AccountsController {
    private static final String FIELD_STYLE =
            "-fx-background-color: #f4f9f6; -fx-border-color: #c2dcd0; -fx-border-radius: 8; "
                    + "-fx-background-radius: 8; -fx-padding: 7 10;";

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-background-radius: 12; "
                    + "-fx-border-color: #d8e6de; -fx-border-radius: 12; -fx-padding: 14; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0, 77, 37, 0.08), 10, 0, 0, 3);";

    private static final String LIGHT_BUTTON =
            "-fx-background-color: #e6f2ec; -fx-text-fill: #00562b; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 14; "
                    + "-fx-cursor: hand;";

    private static final String DANGER_BUTTON =
            "-fx-background-color: #fdecea; -fx-text-fill: #c62828; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 14; "
                    + "-fx-cursor: hand;";

    @FXML private Label accountsCountLabel;
    @FXML private FlowPane accountsBox;

    private EateryAccount currentAccount;
    private AccountRepository accountRepository;

    public void initialize(
            EateryAccount account,
            AccountRepository accountRepository
    ) {
        this.currentAccount = account;
        this.accountRepository = accountRepository;

        loadAccounts();
    }

    private void loadAccounts() {
        List<EateryAccount> accounts = accountRepository.getAccounts().stream()
                .filter(EateryAccount.class::isInstance)
                .map(EateryAccount.class::cast)
                .filter(it -> it.getEateryId().equals(currentAccount.getEateryId()))
                .toList();

        accountsCountLabel.setText(
                accounts.size() + (accounts.size() == 1 ? " account" : " accounts")
        );

        accountsBox.getChildren().clear();

        if (accounts.isEmpty()) {
            accountsBox.getChildren().add(emptyState());
            return;
        }

        for (EateryAccount account : accounts) {
            accountsBox.getChildren().add(accountCard(account));
        }
    }

    private Node accountCard(EateryAccount account) {
        VBox card = new VBox(10);
        card.setPrefWidth(330);
        card.setMinWidth(290);
        card.setStyle(CARD_STYLE);

        Label avatar = new Label(initials(account.getName()));
        avatar.setMinSize(38, 38);
        avatar.setMaxSize(38, 38);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle("-fx-background-color: #e6f2ec; -fx-background-radius: 19; "
                + "-fx-text-fill: #00562b; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label name = new Label(formatName(account.getName()));
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label email = new Label(account.getEmail().getValue());
        email.setWrapText(true);
        email.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63;");

        VBox identity = new VBox(2, name, email);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Button edit = new Button("Edit");
        edit.setStyle(LIGHT_BUTTON);
        edit.setOnAction(event -> editAccount(account));

        Button deactivate = new Button("Deactivate");
        deactivate.setStyle(DANGER_BUTTON);
        deactivate.setOnAction(event -> deactivateAccount(account));

        HBox header = new HBox(10, avatar, identity);
        header.setAlignment(Pos.CENTER_LEFT);

        FlowPane permissions = permissionsRow(account.getPermissions());

        HBox actions = new HBox(8, edit, deactivate);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(header, permissions, new Separator(), actions);
        return card;
    }

    private FlowPane permissionsRow(PermissionSet<EateryPermission> permissions) {
        FlowPane row = new FlowPane(6, 6);
        row.setAlignment(Pos.CENTER_LEFT);

        boolean any = false;

        for (EateryPermission permission : EateryPermission.values()) {
            if (!permissions.hasPermission(permission)) continue;

            any = true;
            Label chip = new Label(permissionLabel(permission));
            chip.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                    + "-fx-background-color: #e6f2ec; -fx-background-radius: 20; -fx-padding: 3 10;");
            row.getChildren().add(chip);
        }

        if (!any) {
            Label none = new Label("No permissions");
            none.setStyle("-fx-font-size: 10px; -fx-text-fill: #5a6e63; -fx-font-style: italic;");
            row.getChildren().add(none);
        }

        return row;
    }

    private String initials(AccountName name) {
        String first = name.getFirstName().getValue();
        String last = name.getLastName().getValue();

        return (first.isEmpty() ? "" : first.substring(0, 1))
                + (last.isEmpty() ? "" : last.substring(0, 1));
    }

    private Node emptyState() {
        VBox box = new VBox(6);
        box.setPrefWidth(330);
        box.setMinWidth(280);
        box.setStyle(CARD_STYLE);

        Label title = new Label("No staff accounts yet");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label hint = new Label("Use + Add Account to create one for this eatery.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        box.getChildren().addAll(title, hint);
        return box;
    }

    @FXML
    private void handleAddAccount() {
        AccountForm form = new AccountForm(null);
        Optional<AccountFormData> result = showAccountForm("Add Account", form, null);

        if (result.isEmpty()) return;

        AccountFormData data = result.get();

        EateryAccount newAccount = new EateryAccount(
                new Id<>(UUID.randomUUID()),
                currentAccount.getEateryId(),
                data.name(),
                data.email(),
                data.password(),
                data.permissions()
        );

        if (!accountRepository.save(newAccount)) {
            showError("The account could not be saved. Please try again.");
            return;
        }

        loadAccounts();
    }

    private void editAccount(EateryAccount selected) {
        AccountForm form = new AccountForm(selected);
        Optional<AccountFormData> result = showAccountForm("Edit Account", form, selected);

        if (result.isEmpty()) return;

        AccountFormData data = result.get();

        selected.setName(data.name());
        selected.setEmail(data.email());
        selected.setPermissions(data.permissions());

        if (data.password() != null) {
            selected.setPassword(data.password());
        }

        if (!accountRepository.save(selected)) {
            showError("The account could not be updated. Please try again.");
            return;
        }

        loadAccounts();
    }

    private void deactivateAccount(EateryAccount selected) {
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

    private Optional<AccountFormData> showAccountForm(
            String title,
            AccountForm form,
            EateryAccount existing
    ) {
        Dialog<AccountFormData> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(existing == null
                ? "Create a new staff account for this eatery."
                : "Update this staff account's details and permissions.");

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form.root);
        dialog.getDialogPane().setPrefWidth(500);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.setStyle(
                "-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
                        + "-fx-background-radius: 8; -fx-padding: 7 18; -fx-cursor: hand;"
        );

        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            FormValidation validation = validate(form, existing);

            if (validation.error() != null) {
                form.errorLabel.setText(validation.error());
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != saveType) return null;

            return validate(form, existing).data();
        });

        return dialog.showAndWait();
    }

    private FormValidation validate(AccountForm form, EateryAccount existing) {
        String middle = form.middleName.getText().isBlank()
                ? null
                : form.middleName.getText().trim();

        Result<AccountName, Name.Error> nameResult = AccountName.of(
                form.firstName.getText().trim(),
                middle,
                form.lastName.getText().trim()
        );

        if (nameResult.isFailure()) {
            return new FormValidation(null,
                    "Name: " + describeNameError(nameResult.getError()));
        }

        Result<Email, Email.Error> emailResult = Email.of(form.email.getText().trim());

        if (emailResult.isFailure()) {
            return new FormValidation(null,
                    "Email: " + describeEmailError(emailResult.getError()));
        }

        boolean emailUsed = accountRepository.getAccount(emailResult.getValue())
                .filter(it -> existing == null || !it.getId().equals(existing.getId()))
                .isPresent();

        if (emailUsed) {
            return new FormValidation(null, "An account with that email already exists.");
        }

        Password password = null;

        if (existing == null) {
            Result<Password, Password.Error> passwordResult =
                    Password.ofRaw(form.password.getText());

            if (passwordResult.isFailure()) {
                return new FormValidation(null,
                        "Password: " + describePasswordError(passwordResult.getError()));
            }

            password = passwordResult.getValue();
        } else if (!form.password.getText().isBlank()) {
            Result<Password, Password.Error> passwordResult =
                    Password.ofRaw(form.password.getText());

            if (passwordResult.isFailure()) {
                return new FormValidation(null,
                        "New password: " + describePasswordError(passwordResult.getError()));
            }

            password = passwordResult.getValue();
        }

        EateryPermission[] selected = form.permissionCheckboxes.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toArray(EateryPermission[]::new);

        PermissionSet<EateryPermission> permissions =
                selected.length == 0 ? PermissionSet.empty() : PermissionSet.of(selected);

        return new FormValidation(
                new AccountFormData(
                        nameResult.getValue(),
                        emailResult.getValue(),
                        password,
                        permissions
                ),
                null
        );
    }

    private static class AccountForm {
        final GridPane root = new GridPane();

        final TextField firstName = new TextField();
        final TextField middleName = new TextField();
        final TextField lastName = new TextField();
        final TextField email = new TextField();
        final PasswordField password = new PasswordField();

        final Map<EateryPermission, CheckBox> permissionCheckboxes =
                new EnumMap<>(EateryPermission.class);

        final Label errorLabel = new Label();

        AccountForm(EateryAccount existing) {
            root.setPadding(new Insets(14, 14, 4, 14));
            root.setHgap(12);
            root.setVgap(9);
            root.setPrefWidth(460);

            if (existing != null) {
                firstName.setText(existing.getName().getFirstName().getValue());
                middleName.setText(existing.getName().getMiddleName() == null
                        ? ""
                        : existing.getName().getMiddleName().getValue());
                lastName.setText(existing.getName().getLastName().getValue());
                email.setText(existing.getEmail().getValue());
                password.setPromptText("Leave blank to keep the current password");
            } else {
                password.setPromptText("At least 8 characters");
            }

            firstName.setPromptText("First name");
            middleName.setPromptText("Optional");
            lastName.setPromptText("Last name");
            email.setPromptText("staff@example.com");

            for (TextField field : new TextField[]{firstName, middleName, lastName, email, password}) {
                field.setStyle(FIELD_STYLE);
                field.setMaxWidth(Double.MAX_VALUE);
            }

            int row = 0;

            addSection(row++, "Account details");
            addRow(row++, "First name *", firstName);
            addRow(row++, "Middle name", middleName);
            addRow(row++, "Last name *", lastName);
            addRow(row++, "Email *", email);
            addRow(row++, existing == null ? "Password *" : "New password", password);

            addSection(row++, "Permissions");
            VBox permissionBox = new VBox(6);

            for (EateryPermission permission : EateryPermission.values()) {
                CheckBox checkBox = new CheckBox(permissionLabel(permission));
                checkBox.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");

                if (existing != null && existing.getPermissions().hasPermission(permission)) {
                    checkBox.setSelected(true);
                }

                permissionCheckboxes.put(permission, checkBox);
                permissionBox.getChildren().add(checkBox);
            }

            root.add(permissionBox, 1, row++);

            errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
            errorLabel.setWrapText(true);
            root.add(errorLabel, 0, row, 2, 1);
        }

        private void addSection(int row, String title) {
            Label label = new Label(title);
            label.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                    + "-fx-padding: 8 0 2 0;");
            root.add(label, 0, row, 2, 1);
        }

        private void addRow(int row, String label, javafx.scene.control.Control control) {
            control.setMaxWidth(Double.MAX_VALUE);
            Label fieldLabel = new Label(label);
            fieldLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");
            root.add(fieldLabel, 0, row);
            root.add(control, 1, row);
        }
    }

    private record AccountFormData(
            AccountName name,
            Email email,
            Password password,
            PermissionSet<EateryPermission> permissions
    ) {
    }

    private record FormValidation(AccountFormData data, String error) {
    }

    private static String permissionLabel(EateryPermission permission) {
        return switch (permission) {
            case MANAGE_ORDERS -> "Manage orders";
            case MANAGE_ACCOUNTS -> "Manage accounts";
        };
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

    private String describeEmailError(Email.Error error) {
        if (error instanceof Email.Error.EmailBlank) {
            return "cannot be blank.";
        } else if (error instanceof Email.Error.EmailTooLong e) {
            return "must not exceed " + e.getMaximumLength() + " characters.";
        }

        return "must be a valid email address.";
    }

    private String describePasswordError(Password.Error error) {
        if (error instanceof Password.Error.PasswordTooShort e) {
            return "must be at least " + e.getMinLength() + " characters.";
        } else if (error instanceof Password.Error.PasswordTooLong e) {
            return "must not exceed " + e.getMaxLength() + " characters.";
        }

        return "contains invalid characters.";
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Account");
        alert.setHeaderText("Unable to process account");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
