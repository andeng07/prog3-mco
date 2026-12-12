package ph.edu.dlsu.kiosk.controller.customer;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Duration;
import javafx.util.StringConverter;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.customer.Customer;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.order.DeliveryFulfillment;
import ph.edu.dlsu.kiosk.model.order.Fulfillment;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderEvent;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.model.order.OrderStage;
import ph.edu.dlsu.kiosk.model.order.PickupFulfillment;
import ph.edu.dlsu.kiosk.model.order.Quantity;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PlaceOrderController {
    private static final String PICKUP = "Pickup";
    private static final String DELIVERY = "Delivery";

    @FXML private ComboBox<Eatery> eateryComboBox;

    @FXML private TableView<MenuItem> menuTable;
    @FXML private TableColumn<MenuItem, String> menuNameColumn;
    @FXML private TableColumn<MenuItem, String> menuCategoryColumn;
    @FXML private TableColumn<MenuItem, String> menuPriceColumn;
    @FXML private TableColumn<MenuItem, String> menuDiscountColumn;

    @FXML private ListView<CartLine> cartListView;
    @FXML private ComboBox<String> fulfillmentComboBox;
    @FXML private Label totalLabel;

    private Customer customer;
    private EateryRepository eateryRepository;
    private MenuItemRepository menuItemRepository;
    private OrderRepository orderRepository;
    private ViewManager viewManager;

    private final ObservableList<CartLine> cart = FXCollections.observableArrayList();
    private Timeline autoRefresh;

    private static class CartLine {
        private final MenuItem item;
        private int quantity = 1;

        CartLine(MenuItem item) {
            this.item = item;
        }

        long lineTotal() {
            return item.getDiscountedPrice().getCentavos() * quantity;
        }

        @Override
        public String toString() {
            return item.getName().getValue() + "  x" + quantity + "  -  " + Format.peso(lineTotal());
        }
    }

    public void initialize(
            Customer customer,
            EateryRepository eateryRepository,
            MenuItemRepository menuItemRepository,
            OrderRepository orderRepository,
            ViewManager viewManager
    ) {
        this.customer = customer;
        this.eateryRepository = eateryRepository;
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.viewManager = viewManager;

        configureMenuTable();

        cartListView.setItems(cart);

        fulfillmentComboBox.getItems().setAll(PICKUP, DELIVERY);
        fulfillmentComboBox.setValue(PICKUP);
        fulfillmentComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateTotal());

        eateryComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Eatery eatery) {
                return eatery == null ? "" : eatery.getName().getValue();
            }

            @Override
            public Eatery fromString(String string) {
                return null;
            }
        });
        eateryComboBox.getItems().setAll(
                eateryRepository.getEateries().stream().filter(Eatery::isOpen).toList()
        );
        eateryComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            cart.clear();
            updateTotal();
            refreshMenu();
        });
        if (!eateryComboBox.getItems().isEmpty()) {
            eateryComboBox.setValue(eateryComboBox.getItems().getFirst());
        }

        updateTotal();
        startAutoRefresh();
    }

    private void configureMenuTable() {
        menuNameColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getName().getValue()));

        menuCategoryColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCategory().toString()));

        menuPriceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(Format.peso(cell.getValue().getDiscountedPrice())));

        menuDiscountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().hasDiscount()
                                ? cell.getValue().getDiscountPercent() + "% off"
                                : "-"));
    }

    private void startAutoRefresh() {
        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(3), event -> {
            if (menuTable.getScene() == null || menuTable.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }
            refreshMenu();
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    private void refreshMenu() {
        Eatery eatery = eateryComboBox.getValue();

        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        UUID selectedId = selected == null ? null : selected.getId().getValue();

        if (eatery == null) {
            menuTable.getItems().clear();
            return;
        }

        List<MenuItem> items = menuItemRepository.getMenuItems(eatery.getId()).stream()
                .filter(MenuItem::isAvailable)
                .toList();

        menuTable.getItems().setAll(items);

        if (selectedId != null) {
            for (MenuItem item : items) {
                if (item.getId().getValue().equals(selectedId)) {
                    menuTable.getSelectionModel().select(item);
                    break;
                }
            }
        }
    }

    private long deliveryFeeCentavos() {
        return DELIVERY.equals(fulfillmentComboBox.getValue())
                ? new DeliveryFulfillment().getFulfillmentFee().getCentavos()
                : 0;
    }

    private void updateTotal() {
        long total = 0;
        for (CartLine line : cart) {
            total += line.lineTotal();
        }
        if (!cart.isEmpty()) {
            total += deliveryFeeCentavos();
        }
        totalLabel.setText("Total: " + Format.peso(total));
    }

    @FXML
    private void handleAddToCart() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            show(Alert.AlertType.INFORMATION, "Add to Cart", "Select a menu item first.");
            return;
        }

        for (CartLine line : cart) {
            if (line.item.getId().equals(selected.getId())) {
                line.quantity++;
                cartListView.refresh();
                updateTotal();
                return;
            }
        }

        cart.add(new CartLine(selected));
        updateTotal();
    }

    @FXML
    private void handleRemoveFromCart() {
        CartLine selected = cartListView.getSelectionModel().getSelectedItem();

        if (selected == null) {
            show(Alert.AlertType.INFORMATION, "Remove", "Select a cart item to remove.");
            return;
        }

        if (selected.quantity > 1) {
            selected.quantity--;
            cartListView.refresh();
        } else {
            cart.remove(selected);
        }
        updateTotal();
    }

    @FXML
    private void handlePlaceOrder() throws IOException {
        Eatery eatery = eateryComboBox.getValue();

        if (eatery == null || cart.isEmpty()) {
            show(Alert.AlertType.WARNING, "Cannot Place Order", "Your cart is empty.");
            return;
        }

        List<OrderLine> lines = new ArrayList<>();

        for (CartLine cartLine : cart) {
            Optional<MenuItem> fresh = menuItemRepository.getMenuItem(cartLine.item.getId());

            if (fresh.isEmpty() || !fresh.get().isAvailable()) {
                show(Alert.AlertType.WARNING, "Item Unavailable",
                        cartLine.item.getName().getValue() + " is no longer available. Please remove it from your cart.");
                refreshMenu();
                return;
            }

            MenuItem item = fresh.get();
            lines.add(new OrderLine(
                    item.getId(),
                    item.getName(),
                    item.getDiscountedPrice(),
                    Quantity.of(cartLine.quantity).getValue()
            ));
        }

        Fulfillment fulfillment = DELIVERY.equals(fulfillmentComboBox.getValue())
                ? new DeliveryFulfillment()
                : new PickupFulfillment();

        List<OrderEvent> history = new ArrayList<>();
        history.add(new OrderEvent(OrderStage.PENDING, Instant.now()));

        Order order = new Order(
                new Id<>(UUID.randomUUID()),
                eatery.getId(),
                customer.getId(),
                fulfillment,
                lines,
                history
        );

        if (!orderRepository.save(order)) {
            show(Alert.AlertType.ERROR, "Order Failed", "Your order could not be saved. Please try again.");
            return;
        }

        show(Alert.AlertType.INFORMATION, "Order Placed", receipt(order, eatery));

        autoRefresh.stop();
        viewManager.showCustomerOrders(customer);
    }

    @FXML
    private void handleBack() throws IOException {
        autoRefresh.stop();
        viewManager.showCustomerOrders(customer);
    }

    private String receipt(Order order, Eatery eatery) {
        StringBuilder text = new StringBuilder();
        text.append("Order ID: ").append(Format.shortId(order.getId())).append("\n");
        text.append("Eatery: ").append(eatery.getName().getValue()).append("\n");
        text.append("Type: ").append(Format.fulfillment(order.getFulfillment())).append("\n");
        text.append("Status: ").append(Format.stage(order.getCurrentStage())).append("\n\nItems:\n");

        for (OrderLine line : order.getOrderLines()) {
            text.append("  - ")
                    .append(line.getMenuItemName().getValue())
                    .append(" x")
                    .append(line.getQuantity().getValue())
                    .append("  ")
                    .append(Format.peso(line.getUnitPrice().getCentavos() * line.getQuantity().getValue()))
                    .append("\n");
        }

        long fee = order.getFulfillment().getFulfillmentFee().getCentavos();
        if (fee > 0) {
            text.append("  - Delivery fee  ").append(Format.peso(fee)).append("\n");
        }

        text.append("\nTotal: ").append(Format.peso(order.getTotalPrice()));
        return text.toString();
    }

    private void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
