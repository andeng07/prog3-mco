package ph.edu.dlsu.kiosk.controller;

import javafx.event.ActionEvent;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import lombok.Setter;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.util.Optional;

public class LoginController {
    @Setter
    private AccountRepository accountRepository;
    @Setter
    private ViewManager viewManager;

    public ComboBox<String> accountTypeComboBox;
    public TextField emailField;
    public PasswordField passwordField;
    public Button loginButton;
    public Label statusLabel;

    @FXML
    private void initialize() {
        loginButton.setDefaultButton(true);
        Platform.runLater(emailField::requestFocus);
    }

    @FXML
    private void handleEmailEnter() {
        passwordField.requestFocus();
    }

    public void handleLogin(ActionEvent actionEvent) throws IOException {
        clearStatus();

        String accountType = accountTypeComboBox.getValue();
        String emailInput = emailField.getText();
        String passwordInput = passwordField.getText();

        if (accountType == null) {
            showError("Please select an Account Type");
            return;
        }

        if (emailInput == null || emailInput.isBlank()) {
            showError("Please enter an Email");
            return;
        }

        if (passwordInput == null || passwordInput.isBlank()) {
            showError("Please enter a Password");
            return;
        }

        Result<Email, Email.Error> emailResult = Email.of(emailInput);

        if (emailResult.isFailure()) {
            showError(getEmailErrorMessage(emailResult.getError()));
            return;
        }

        Result<Password, Password.Error> passwordResult =
                Password.ofRaw(passwordInput);

        if (passwordResult.isFailure()) {
            showError(getPasswordErrorMessage(passwordResult.getError()));
            return;
        }

        Optional<Account> accountResult =
                accountRepository.getAccount(emailResult.getValue());


        if (accountResult.isEmpty()) {
            showError("Cannot find account");
            return;
        }

        Account account = accountResult.get();

        if (!matchesAccountType(account, accountType)) {
            showError("Cannot find account");
            return;
        }

        if (!account.getPassword().equals(passwordResult.getValue())){
            showError("Wrong password!");
            return;
        }

        switch (account) {
            case AdminAccount a -> viewManager.showAdmin(a);
            case EateryAccount a -> viewManager.showEatery(a);
            default -> showError("An unexpected error occurred.");
        }
    }

    public void handleBack(ActionEvent actionEvent) throws IOException {
        viewManager.showLanding();
    }

    private boolean matchesAccountType(Account account, String accountType) {
        return switch (accountType) {
            case "Admin" -> account instanceof AdminAccount;
            case "Eatery" -> account instanceof EateryAccount;
            default -> false;
        };
    }

    private String getEmailErrorMessage(Email.Error error) {
        return switch (error) {
            case Email.Error.EmailBlank _ -> "Email cannot be blank";
            case Email.Error.EmailTooLong _ -> "Email is too long";
            case Email.Error.InvalidEmail _ -> "Invalid email address";
            default -> "An unexpected error occurred";
        };
    }

    private String getPasswordErrorMessage(Password.Error error) {
        return switch (error) {
            case Password.Error.PasswordTooLong _ -> "Password is too long";
            case Password.Error.PasswordTooShort _ -> "Password is too short";
            case Password.Error.InvalidPassword _ -> "Invalid password";
            default -> "An unexpected error occurred";
        };
    }

    private void showError(String message) {
        statusLabel.setTextFill(Color.RED);
        statusLabel.setText(message);
    }

    private void clearStatus() {
        statusLabel.setText("");
    }
}
