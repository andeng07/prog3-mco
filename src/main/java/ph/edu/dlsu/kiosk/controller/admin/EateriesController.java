package ph.edu.dlsu.kiosk.controller.admin;

import javafx.collections.FXCollections;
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
import javafx.scene.control.PasswordField;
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
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.EateryLocation;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;
import ph.edu.dlsu.kiosk.model.location.Location;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.LocationRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EateriesController {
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

    @FXML private Label eateriesCountLabel;
    @FXML private FlowPane eateriesBox;

    private final List<Eatery> eateries = new ArrayList<>();

    private EateryRepository eateryRepository;
    private LocationRepository locationRepository;
    private AccountRepository accountRepository;

    public void initialize(
            EateryRepository eateryRepository,
            LocationRepository locationRepository,
            AccountRepository accountRepository
    ) {
        this.eateryRepository = eateryRepository;
        this.locationRepository = locationRepository;
        this.accountRepository = accountRepository;

        loadEateries();
    }

    private void loadEateries() {
        eateries.clear();
        eateries.addAll(eateryRepository.getEateries());

        eateriesCountLabel.setText(
                eateries.size() + (eateries.size() == 1 ? " eatery" : " eateries")
        );

        eateriesBox.getChildren().clear();

        if (eateries.isEmpty()) {
            eateriesBox.getChildren().add(emptyState());
            return;
        }

        for (Eatery eatery : eateries) {
            eateriesBox.getChildren().add(eateryCard(eatery));
        }
    }

    private Node eateryCard(Eatery eatery) {
        VBox card = new VBox(8);
        card.setPrefWidth(330);
        card.setMinWidth(290);
        card.setStyle(CARD_STYLE);

        Label name = new Label(eatery.getName().getValue());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, name, spacer, statusBadge(eatery));
        header.setAlignment(Pos.CENTER_LEFT);

        Label location = new Label("Location  •  "
                + eatery.getLocation().getDetails().getValue());
        location.setWrapText(true);
        location.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");

        Label email = new Label(eatery.getEmail().getValue());
        email.setWrapText(true);
        email.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        Label phone = new Label(eatery.getPhoneNumber().getValue());
        phone.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        Button edit = new Button("Edit");
        edit.setStyle(LIGHT_BUTTON);
        edit.setOnAction(event -> editEatery(eatery));

        Button delete = new Button("Delete");
        delete.setStyle(DANGER_BUTTON);
        delete.setOnAction(event -> deleteEatery(eatery));

        HBox actions = new HBox(8, edit, delete);
        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(header, location, email, phone, new Separator(), actions);
        return card;
    }

    private Label statusBadge(Eatery eatery) {
        Label badge = new Label(eatery.isOpen() ? "OPEN" : "CLOSED");
        badge.setStyle(eatery.isOpen()
                ? "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                        + "-fx-background-color: #e6f2ec; -fx-background-radius: 20; -fx-padding: 3 10;"
                : "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #c62828; "
                        + "-fx-background-color: #fdecea; -fx-background-radius: 20; -fx-padding: 3 10;");
        return badge;
    }

    private Node emptyState() {
        VBox box = new VBox(6);
        box.setPrefWidth(330);
        box.setMinWidth(280);
        box.setStyle(CARD_STYLE);

        Label title = new Label("No eateries yet");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label hint = new Label("Use + Add Eatery to register the first one.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        box.getChildren().addAll(title, hint);
        return box;
    }

    @FXML
    private void handleAddEatery() {
        EateryForm form = new EateryForm(false, locationRepository.getLocations(), null);
        Optional<ParsedEateryForm> formResult = showForm(
                "Add Eatery",
                "Register a new eatery and its first staff account.",
                form,
                null
        );

        if (formResult.isEmpty()) return;

        ParsedEateryForm data = formResult.get();
        Location location = findOrCreateLocation(data.location());

        if (location == null) {
            showError("Unable to save the location.");
            return;
        }

        Id<Eatery, UUID> newEateryId = new Id<>(UUID.randomUUID());

        Eatery eatery = new Eatery(
                newEateryId,
                data.eateryName(),
                data.email(),
                data.status(),
                data.phoneNumber(),
                new EateryLocation(location.getId(), location.getName())
        );

        EateryAccount account = new EateryAccount(
                new Id<>(UUID.randomUUID()),
                newEateryId,
                data.accountName(),
                data.accountEmail(),
                data.password(),
                PermissionSet.empty()
        );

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

    private void editEatery(Eatery selected) {
        Location selectedLocation = locationRepository.getLocations().stream()
                .filter(it -> it.getId().getValue().equals(selected.getLocation().getLocationId().getValue()))
                .findFirst()
                .orElse(null);

        EateryForm form = new EateryForm(true, locationRepository.getLocations(), selectedLocation);
        form.eateryName.setText(selected.getName().getValue());
        form.eateryEmail.setText(selected.getEmail().getValue());
        form.phoneNumber.setText(selected.getPhoneNumber().getValue());
        form.locationBox.getEditor().setText(selected.getLocation().getDetails().getValue());
        form.status.setValue(selected.getStatus());

        Optional<ParsedEateryForm> formResult = showForm(
                "Edit Eatery",
                "Update the eatery details.",
                form,
                selected
        );

        if (formResult.isEmpty()) return;

        ParsedEateryForm data = formResult.get();
        Location location = findOrCreateLocation(data.location());

        if (location == null) {
            showError("Unable to save the location.");
            return;
        }

        selected.setName(data.eateryName());
        selected.setEmail(data.email());
        selected.setPhoneNumber(data.phoneNumber());
        selected.setLocation(new EateryLocation(location.getId(), location.getName()));

        if (data.status() == Eatery.Status.OPEN) {
            selected.open();
        } else {
            selected.close();
        }

        if (!eateryRepository.save(selected)) {
            showError("Unable to update the eatery.");
            return;
        }

        loadEateries();
    }

    private void deleteEatery(Eatery selected) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Eatery");
        confirmation.setHeaderText("Delete this eatery?");
        confirmation.setContentText(
                "Deleting " + selected.getName().getValue()
                        + " will also delete its associated eatery accounts."
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        // Eatery accounts are removed by the ON DELETE CASCADE constraint.
        if (!eateryRepository.delete(selected.getId())) {
            showError("Unable to delete the eatery. It may still have orders associated with it.");
            return;
        }

        loadEateries();
    }

    private Optional<ParsedEateryForm> showForm(
            String title,
            String header,
            EateryForm form,
            Eatery existing
    ) {
        Dialog<ParsedEateryForm> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(form.root);
        dialog.getDialogPane().setPrefWidth(540);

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

    private FormValidation validate(EateryForm form, Eatery existing) {
        Result<Name, Name.Error> nameResult = Name.of(form.eateryName.getText().trim());

        if (nameResult.isFailure()) {
            return new FormValidation(null, "Eatery name: " + describeNameError(nameResult.getError()));
        }

        Result<Email, Email.Error> emailResult = Email.of(form.eateryEmail.getText().trim());

        if (emailResult.isFailure()) {
            return new FormValidation(null, "Eatery email: " + describeEmailError(emailResult.getError()));
        }

        Result<PhoneNumber, PhoneNumber.Error> phoneResult =
                PhoneNumber.of(form.phoneNumber.getText().trim());

        if (phoneResult.isFailure()) {
            return new FormValidation(null,
                    "Phone number: use 09XXXXXXXXX or +639XXXXXXXXX.");
        }

        String locationText = form.locationBox.getEditor().getText() == null
                ? ""
                : form.locationBox.getEditor().getText().trim();
        Result<Name, Name.Error> locationResult = Name.of(locationText);

        if (locationResult.isFailure()) {
            return new FormValidation(null, "Location: " + describeNameError(locationResult.getError()));
        }

        Eatery.Status status = form.status.getValue();

        if (status == null) {
            return new FormValidation(null, "Choose a status.");
        }

        UUID editingId = existing == null ? null : existing.getId().getValue();

        boolean emailUsed = eateries.stream().anyMatch(it ->
                !it.getId().getValue().equals(editingId)
                        && it.getEmail().getValue().equalsIgnoreCase(emailResult.getValue().getValue())
        );

        if (emailUsed) {
            return new FormValidation(null, "Another eatery already uses that email.");
        }

        AccountName accountName = null;
        Email accountEmail = null;
        Password password = null;

        if (existing == null) {
            String middle = form.middleName.getText().isBlank()
                    ? null
                    : form.middleName.getText().trim();

            Result<AccountName, Name.Error> accountNameResult = AccountName.of(
                    form.firstName.getText().trim(),
                    middle,
                    form.lastName.getText().trim()
            );

            if (accountNameResult.isFailure()) {
                return new FormValidation(null,
                        "Account name: " + describeNameError(accountNameResult.getError()));
            }

            accountName = accountNameResult.getValue();

            Result<Email, Email.Error> accountEmailResult =
                    Email.of(form.accountEmail.getText().trim());

            if (accountEmailResult.isFailure()) {
                return new FormValidation(null,
                        "Account email: " + describeEmailError(accountEmailResult.getError()));
            }

            accountEmail = accountEmailResult.getValue();

            if (accountRepository.getAccount(accountEmail).isPresent()) {
                return new FormValidation(null, "An account with that email already exists.");
            }

            Result<Password, Password.Error> passwordResult =
                    Password.ofRaw(form.password.getText());

            if (passwordResult.isFailure()) {
                return new FormValidation(null,
                        "Password: " + describePasswordError(passwordResult.getError()));
            }

            password = passwordResult.getValue();
        }

        return new FormValidation(
                new ParsedEateryForm(
                        nameResult.getValue(),
                        emailResult.getValue(),
                        status,
                        phoneResult.getValue(),
                        locationResult.getValue(),
                        accountName,
                        accountEmail,
                        password
                ),
                null
        );
    }

    private Location findOrCreateLocation(Name name) {
        Optional<Location> existing = locationRepository.getLocation(name);

        if (existing.isPresent()) {
            return existing.get();
        }

        Location location = new Location(new Id<>(UUID.randomUUID()), name);

        return locationRepository.save(location) ? location : null;
    }

    private static class EateryForm {
        final GridPane root = new GridPane();

        final TextField eateryName = new TextField();
        final TextField eateryEmail = new TextField();
        final TextField phoneNumber = new TextField();
        final ComboBox<Location> locationBox = new ComboBox<>();

        final ComboBox<Eatery.Status> status =
                new ComboBox<>(FXCollections.observableArrayList(Eatery.Status.values()));

        final TextField firstName = new TextField();
        final TextField middleName = new TextField();
        final TextField lastName = new TextField();
        final TextField accountEmail = new TextField();
        final PasswordField password = new PasswordField();

        final Label errorLabel = new Label();

        EateryForm(boolean editing, List<Location> locations, Location selectedLocation) {
            root.setPadding(new Insets(14, 14, 4, 14));
            root.setHgap(12);
            root.setVgap(9);
            root.setPrefWidth(500);

            locationBox.setItems(FXCollections.observableArrayList(locations));
            locationBox.setEditable(true);
            locationBox.setPromptText("Select or type a new location");
            locationBox.setMaxWidth(Double.MAX_VALUE);
            locationBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(Location location) {
                    return location == null ? "" : location.getName().getValue();
                }

                @Override
                public Location fromString(String string) {
                    return null;
                }
            });

            if (selectedLocation != null) {
                locationBox.getEditor().setText(selectedLocation.getName().getValue());
            }

            eateryName.setPromptText("e.g. Jollibee");
            eateryEmail.setPromptText("eatery@example.com");
            phoneNumber.setPromptText("09XXXXXXXXX or +639XXXXXXXXX");
            firstName.setPromptText("First name");
            middleName.setPromptText("Optional");
            lastName.setPromptText("Last name");
            accountEmail.setPromptText("staff@example.com");
            password.setPromptText("At least 8 characters");

            for (TextField field : List.of(eateryName, eateryEmail, phoneNumber,
                    firstName, middleName, lastName, accountEmail, password)) {
                field.setStyle(FIELD_STYLE);
                field.setMaxWidth(Double.MAX_VALUE);
            }

            locationBox.setStyle(FIELD_STYLE);
            status.setStyle(FIELD_STYLE);
            status.setMaxWidth(Double.MAX_VALUE);
            status.setValue(Eatery.Status.OPEN);
            status.setConverter(new StringConverter<>() {
                @Override
                public String toString(Eatery.Status status) {
                    return status == null
                            ? ""
                            : (status == Eatery.Status.OPEN ? "Open" : "Closed");
                }

                @Override
                public Eatery.Status fromString(String string) {
                    return null;
                }
            });

            errorLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 12px;");
            errorLabel.setWrapText(true);

            int row = 0;

            addSection(row++, "Eatery details");
            addRow(row++, "Name *", eateryName);
            addRow(row++, "Email *", eateryEmail);
            addRow(row++, "Phone *", phoneNumber);
            addRow(row++, "Location *", locationBox);
            addRow(row++, "Status *", status);

            if (!editing) {
                addSection(row++, "Initial staff account");
                addRow(row++, "First name *", firstName);
                addRow(row++, "Middle name", middleName);
                addRow(row++, "Last name *", lastName);
                addRow(row++, "Email *", accountEmail);
                addRow(row++, "Password *", password);
            }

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

    private record ParsedEateryForm(
            Name eateryName,
            Email email,
            Eatery.Status status,
            PhoneNumber phoneNumber,
            Name location,
            AccountName accountName,
            Email accountEmail,
            Password password
    ) {
    }

    private record FormValidation(ParsedEateryForm data, String error) {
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
        alert.setTitle("Eateries");
        alert.setHeaderText("Unable to process request");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
