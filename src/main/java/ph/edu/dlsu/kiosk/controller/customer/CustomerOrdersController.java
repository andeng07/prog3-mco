package ph.edu.dlsu.kiosk.controller.customer;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Duration;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.customer.Customer;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CustomerOrdersController {
    @FXML private Label welcomeLabel;
    @FXML private Button viewDetailsButton;

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> orderIdColumn;
    @FXML private TableColumn<Order, String> eateryColumn;
    @FXML private TableColumn<Order, String> fulfillmentColumn;
    @FXML private TableColumn<Order, String> totalColumn;
    @FXML private TableColumn<Order, String> stageColumn;

    private Customer customer;
    private OrderRepository orderRepository;
    private EateryRepository eateryRepository;
    private ViewManager viewManager;

    private final Map<Id<Eatery, UUID>, String> eateryNames = new HashMap<>();
    private Timeline autoRefresh;

    public void initialize(
            Customer customer,
            OrderRepository orderRepository,
            EateryRepository eateryRepository,
            ViewManager viewManager
    ) {
        this.customer = customer;
        this.orderRepository = orderRepository;
        this.eateryRepository = eateryRepository;
        this.viewManager = viewManager;

        welcomeLabel.setText("Welcome, " + customer.getName().getValue());

        configureTable();

        viewDetailsButton.setDisable(true);
        ordersTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) ->
                        viewDetailsButton.setDisable(newValue == null)
                );

        refresh();
        startAutoRefresh();
    }

    private void configureTable() {
        orderIdColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.shortId(cell.getValue().getId())));

        eateryColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        eateryNames.getOrDefault(cell.getValue().getEateryId(), "-")));

        fulfillmentColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.fulfillment(cell.getValue().getFulfillment())));

        totalColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.peso(cell.getValue().getTotalPrice())));

        stageColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.stage(cell.getValue().getCurrentStage())));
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

    private void refresh() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        UUID selectedId = selected == null ? null : selected.getId().getValue();

        eateryNames.clear();
        for (Eatery eatery : eateryRepository.getEateries()) {
            eateryNames.put(eatery.getId(), eatery.getName().getValue());
        }

        ordersTable.getItems().setAll(orderRepository.getOrdersByCustomer(customer.getId()));

        if (selectedId != null) {
            for (Order order : ordersTable.getItems()) {
                if (order.getId().getValue().equals(selectedId)) {
                    ordersTable.getSelectionModel().select(order);
                    break;
                }
            }
        }
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    @FXML
    private void handlePlaceOrder() throws IOException {
        autoRefresh.stop();
        viewManager.showPlaceOrder(customer);
    }

    @FXML
    private void handleViewDetails() {
        Order order = ordersTable.getSelectionModel().getSelectedItem();

        if (order == null) return;

        StringBuilder details = new StringBuilder();
        details.append("Eatery: ").append(eateryNames.getOrDefault(order.getEateryId(), "-")).append("\n");
        details.append("Type: ").append(Format.fulfillment(order.getFulfillment())).append("\n");
        details.append("Status: ").append(Format.stage(order.getCurrentStage())).append("\n\nItems:\n");

        order.getOrderLines().forEach(line ->
                details.append("  - ")
                        .append(line.getMenuItemName().getValue())
                        .append(" x")
                        .append(line.getQuantity().getValue())
                        .append("  ")
                        .append(Format.peso(line.getUnitPrice().getCentavos() * line.getQuantity().getValue()))
                        .append("\n")
        );

        long fee = order.getFulfillment().getFulfillmentFee().getCentavos();
        if (fee > 0) {
            details.append("  - Delivery fee  ").append(Format.peso(fee)).append("\n");
        }

        details.append("\nTotal: ").append(Format.peso(order.getTotalPrice()));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Details");
        alert.setHeaderText("Order " + Format.shortId(order.getId()));
        alert.setContentText(details.toString());
        alert.showAndWait();
    }

    @FXML
    private void handleExit() throws IOException {
        autoRefresh.stop();
        viewManager.showLogin();
    }
}
