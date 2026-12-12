package ph.edu.dlsu.kiosk.controller.customer;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.customer.Customer;
import ph.edu.dlsu.kiosk.persistence.CustomerRepository;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.util.UUID;

public class CustomerEntryController {
    @FXML private TextField nameField;
    @FXML private Label statusLabel;

    private CustomerRepository customerRepository;
    private ViewManager viewManager;

    public void initialize(CustomerRepository customerRepository, ViewManager viewManager) {
        this.customerRepository = customerRepository;
        this.viewManager = viewManager;
    }

    @FXML
    private void handleEnter() throws IOException {
        statusLabel.setText("");

        String input = nameField.getText() == null ? "" : nameField.getText().trim();
        Result<Name, Name.Error> nameResult = Name.of(input);

        if (nameResult.isFailure()) {
            statusLabel.setText(describe(nameResult.getError()));
            return;
        }

        Customer customer = new Customer(new Id<>(UUID.randomUUID()), nameResult.getValue());

        if (!customerRepository.save(customer)) {
            statusLabel.setText("Could not save your name. Please try again.");
            return;
        }

        viewManager.showCustomerOrders(customer);
    }

    @FXML
    private void handleBack() throws IOException {
        viewManager.showLogin();
    }

    private String describe(Name.Error error) {
        if (error instanceof Name.Error.NameBlank) {
            return "Please enter your name.";
        } else if (error instanceof Name.Error.NameTooShort e) {
            return "Your name must be at least " + e.getMinimumLength() + " characters.";
        } else if (error instanceof Name.Error.NameTooLong e) {
            return "Your name must not exceed " + e.getMaximumLength() + " characters.";
        }

        return "Invalid name.";
    }
}
