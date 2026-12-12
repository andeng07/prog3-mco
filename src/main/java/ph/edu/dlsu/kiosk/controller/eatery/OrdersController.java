
package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.util.Duration;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.customer.Customer;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderStage;
import ph.edu.dlsu.kiosk.persistence.CustomerRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OrdersController {
    @FXML private Button viewOrderDetailsButton;
    @FXML private ComboBox<OrderStage> orderStageComboBox;
    @FXML private Button transitionOrderStageButton;

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> orderIdColumn;
    @FXML private TableColumn<Order, String> orderCustomerColumn;
    @FXML private TableColumn<Order, String> orderStageColumn;
    @FXML private TableColumn<Order, String> orderFulfillmentColumn;
    @FXML private TableColumn<Order, Number> orderLinesCountColumn;
    @FXML private TableColumn<Order, Price> orderTotalColumn;
    @FXML private TableColumn<Order, String> orderLastEventColumn;

    private EateryAccount account;
    private OrderRepository orderRepository;
    private CustomerRepository customerRepository;

    private final Map<Id<Customer, UUID>, String> customerNames = new HashMap<>();
    private Timeline autoRefresh;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a")
                    .withZone(ZoneId.systemDefault());

    @FXML
    private void initialize() {
        configureTable();

        ordersTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    viewOrderDetailsButton.setDisable(newValue == null);

                    orderStageComboBox.getItems().clear();

                    if (newValue != null) {
                        orderStageComboBox.getItems().setAll(
                                newValue.getAvailableTransitions()
                        );
                    }

                    orderStageComboBox.getSelectionModel().clearSelection();
                    updateTransitionButton();
                });

        orderStageComboBox.valueProperty()
                .addListener((observable, oldValue, newValue) ->
                        updateTransitionButton()
                );

        viewOrderDetailsButton.setDisable(true);
        transitionOrderStageButton.setDisable(true);
    }

    private void configureTable() {
        orderIdColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        Format.shortId(cell.getValue().getId())
                )
        );

        orderCustomerColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        customerNames.getOrDefault(cell.getValue().getCustomerId(), "-")
                )
        );

        orderStageColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCurrentStage().toString()
                )
        );

        orderFulfillmentColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getFulfillment()
                                .getClass()
                                .getSimpleName()
                                .replace("Fulfillment", "")
                )
        );

        orderLinesCountColumn.setCellValueFactory(cell ->
                new SimpleIntegerProperty(
                        cell.getValue().getOrderLines().size()
                )
        );

        orderTotalColumn.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cell.getValue().getTotalPrice()
                )
        );

        orderTotalColumn.setCellFactory(_ ->
                new javafx.scene.control.TableCell<>() {
                    @Override
                    protected void updateItem(Price price, boolean empty) {
                        super.updateItem(price, empty);

                        setText(empty || price == null
                                ? null
                                : String.format("₱%.2f", price.getCentavos() / 100.0)
                        );
                    }
                }
        );

        orderLastEventColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        DATE_FORMAT.format(
                                cell.getValue().getHistory()
                                        .getLast()
                                        .getOccurredAt()
                        )
                )
        );
    }

    public void initialize(
            EateryAccount account,
            OrderRepository orderRepository,
            CustomerRepository customerRepository
    ) {
        this.account = account;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;

        refresh();
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (ordersTable.getScene() == null || ordersTable.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }
            refresh();
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    public void refresh() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        UUID selectedId = selected == null ? null : selected.getId().getValue();
        OrderStage chosenStage = orderStageComboBox.getValue();

        customerNames.clear();
        for (Customer customer : customerRepository.getCustomers()) {
            customerNames.put(customer.getId(), customer.getName().getValue());
        }

        ordersTable.getItems().setAll(orderRepository.getOrders(account.getEateryId()));

        if (selectedId != null) {
            for (Order order : ordersTable.getItems()) {
                if (order.getId().getValue().equals(selectedId)) {
                    ordersTable.getSelectionModel().select(order);
                    break;
                }
            }

            if (chosenStage != null && orderStageComboBox.getItems().contains(chosenStage)) {
                orderStageComboBox.setValue(chosenStage);
            }
        }
    }

    private void updateTransitionButton() {
        Order selectedOrder =
                ordersTable.getSelectionModel().getSelectedItem();

        OrderStage nextStage = orderStageComboBox.getValue();

        transitionOrderStageButton.setDisable(
                selectedOrder == null
                        || nextStage == null
                        || !selectedOrder.getAvailableTransitions()
                        .contains(nextStage)
        );
    }

    @FXML
    private void handleViewOrderDetails() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();

        if (order == null) return;

        StringBuilder details = new StringBuilder();

        details.append("Order ID: ")
                .append(Format.shortId(order.getId()))
                .append("\n");

        details.append("Customer: ")
                .append(customerNames.getOrDefault(order.getCustomerId(), "-"))
                .append("\n");

        details.append("Stage: ")
                .append(order.getCurrentStage())
                .append("\n");

        details.append("Fulfillment: ")
                .append(order.getFulfillment().getClass().getSimpleName()
                        .replace("Fulfillment", ""))
                .append("\n\n");

        details.append("Order Lines:\n");

        order.getOrderLines().forEach(line ->
                details.append("- ")
                        .append(line.getMenuItemName().getValue())
                        .append(" x ")
                        .append(line.getQuantity().getValue())
                        .append(" @ ")
                        .append(line.getUnitPrice().getCentavos() / 100.0)
                        .append("\n")
        );

        details.append("\nTotal: ")
                .append(order.getTotalPrice().getCentavos() / 100.0);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Details");
        alert.setHeaderText("Order " + Format.shortId(order.getId()));
        alert.setContentText(details.toString());
        alert.showAndWait();
    }

    @FXML
    private void handleTransitionOrderStage() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        OrderStage nextStage = orderStageComboBox.getValue();

        if (order == null || nextStage == null) return;

        if (!order.transitionTo(nextStage)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Invalid Transition");
            alert.setHeaderText("Cannot transition order");
            alert.setContentText(
                    "The order cannot transition from "
                            + order.getCurrentStage()
                            + " to "
                            + nextStage
                            + "."
            );
            alert.showAndWait();
            return;
        }

        orderRepository.save(order);

        refresh();

        orderStageComboBox.getSelectionModel().clearSelection();
    }
}
