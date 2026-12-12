package ph.edu.dlsu.kiosk.controller.kiosk;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;
import ph.edu.dlsu.kiosk.model.category.Category;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.EateryLocation;
import ph.edu.dlsu.kiosk.model.location.Location;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.order.DeliveryFulfillment;
import ph.edu.dlsu.kiosk.model.order.Fulfillment;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderEvent;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.model.order.OrderStage;
import ph.edu.dlsu.kiosk.model.order.PickupFulfillment;
import ph.edu.dlsu.kiosk.model.order.Quantity;
import ph.edu.dlsu.kiosk.persistence.CategoryRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PlaceOrderController {
    private static final String PICKUP = "Pickup";
    private static final String DELIVERY = "Delivery";
    private static final String ALL_CATEGORIES = "All categories";

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-background-radius: 12; "
                    + "-fx-border-color: #d8e6de; -fx-border-radius: 12; -fx-padding: 14; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0, 77, 37, 0.08), 10, 0, 0, 3);";

    private static final String STEP_ACTIVE =
            "-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-size: 11px; "
                    + "-fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 5 12;";

    private static final String STEP_INACTIVE =
            "-fx-background-color: #e6f2ec; -fx-text-fill: #5a6e63; -fx-font-size: 11px; "
                    + "-fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 5 12;";

    @FXML private Label headerSubtitleLabel;

    @FXML private Label step1Label;
    @FXML private Label step2Label;
    @FXML private Label step3Label;
    @FXML private Label step4Label;

    @FXML private VBox eateryStep;
    @FXML private VBox menuStep;
    @FXML private VBox summaryStep;
    @FXML private VBox checkoutStep;

    @FXML private GridPane eateryGrid;
    @FXML private GridPane menuGrid;

    @FXML private Label menuEateryLabel;
    @FXML private Label menuLocationLabel;
    @FXML private Label menuStatusLabel;
    @FXML private ComboBox<String> categoryFilterComboBox;

    @FXML private Label cartCountLabel;
    @FXML private Label cartTotalLabel;
    @FXML private Button viewSummaryButton;

    @FXML private Label summaryEateryLabel;
    @FXML private Label summaryTotalLabel;
    @FXML private VBox summaryItemsBox;
    @FXML private Button checkoutButton;

    @FXML private Label checkoutEateryLabel;
    @FXML private ComboBox<EateryLocation> locationComboBox;
    @FXML private ComboBox<String> fulfillmentComboBox;
    @FXML private VBox checkoutItemsBox;
    @FXML private Label checkoutSubtotalLabel;
    @FXML private Label checkoutFeeLabel;
    @FXML private Label checkoutTotalLabel;
    @FXML private Button placeOrderButton;

    private EateryRepository eateryRepository;
    private MenuItemRepository menuItemRepository;
    private CategoryRepository categoryRepository;
    private OrderRepository orderRepository;
    private ViewManager viewManager;

    private final Map<UUID, Integer> cart = new LinkedHashMap<>();
    private final Map<UUID, MenuItem> catalog = new LinkedHashMap<>();
    private final Map<UUID, MenuCard> menuCards = new HashMap<>();
    private final Map<UUID, String> categoryNames = new HashMap<>();

    private List<MenuItem> currentMenuItems = List.of();
    private List<Category> currentCategories = List.of();
    private Eatery selectedEatery;
    private Timeline autoRefresh;

    private record CartLine(MenuItem item, int quantity) {
        long totalCentavos() {
            return item.getPrice().getCentavos() * quantity;
        }
    }

    public void initialize(
            EateryRepository eateryRepository,
            MenuItemRepository menuItemRepository,
            CategoryRepository categoryRepository,
            OrderRepository orderRepository,
            ViewManager viewManager
    ) {
        this.eateryRepository = eateryRepository;
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
        this.orderRepository = orderRepository;
        this.viewManager = viewManager;

        categoryFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (selectedEatery != null) {
                renderMenuCards();
            }
        });

        locationComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(EateryLocation location) {
                return location == null ? "" : location.getDetails().getValue();
            }

            @Override
            public EateryLocation fromString(String string) {
                return null;
            }
        });

        fulfillmentComboBox.getItems().setAll(PICKUP, DELIVERY);
        fulfillmentComboBox.setValue(PICKUP);
        fulfillmentComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (checkoutStep.isVisible()) {
                renderCheckoutTotals();
            }
        });

        renderEateries();
        showStep(eateryStep, 1);
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (menuStep.getScene() == null || menuStep.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }

            if (selectedEatery != null && menuStep.isVisible()) {
                reloadMenuData(false);
            }
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    private void showStep(VBox step, int index) {
        for (VBox pane : List.of(eateryStep, menuStep, summaryStep, checkoutStep)) {
            boolean active = pane == step;
            pane.setVisible(active);
            pane.setManaged(active);
        }

        Label[] labels = {step1Label, step2Label, step3Label, step4Label};

        for (int i = 0; i < labels.length; i++) {
            labels[i].setStyle(i + 1 == index ? STEP_ACTIVE : STEP_INACTIVE);
        }

        headerSubtitleLabel.setText(switch (index) {
            case 1 -> "Choose an open eatery to start your order.";
            case 2 -> "Tap the items you want. Your running total stays at the bottom.";
            case 3 -> "Review your order and adjust quantities before checkout.";
            case 4 -> "Choose your location and order type, then place your order.";
            default -> "";
        });
    }

    private void renderEateries() {
        eateryGrid.getChildren().clear();

        List<Eatery> openEateries = eateryRepository.getEateries().stream()
                .filter(Eatery::isOpen)
                .toList();

        if (openEateries.isEmpty()) {
            Label empty = new Label("No eateries are open right now. Please check back shortly.");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #5a6e63;");
            GridPane.setColumnSpan(empty, 3);
            eateryGrid.add(empty, 0, 0);
            return;
        }

        for (int i = 0; i < openEateries.size(); i++) {
            VBox card = eateryCard(openEateries.get(i));
            GridPane.setHgrow(card, Priority.ALWAYS);
            eateryGrid.add(card, i % 3, i / 3);
        }
    }

    private VBox eateryCard(Eatery eatery) {
        VBox card = new VBox(8);
        card.setStyle(CARD_STYLE);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(165);
        card.setPrefHeight(165);

        Label name = new Label(eatery.getName().getValue());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

        Label location = new Label("Location: " + eatery.getLocation().getDetails().getValue());
        location.setWrapText(true);
        location.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        Label status = new Label("OPEN");
        status.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                + "-fx-background-color: #e6f2ec; -fx-background-radius: 20; -fx-padding: 3 10;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button select = new Button("Select Eatery");
        select.setMaxWidth(Double.MAX_VALUE);
        select.setStyle("-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
                + "-fx-font-size: 12px; -fx-background-radius: 8; -fx-padding: 8 0; -fx-cursor: hand;");
        select.setOnAction(event -> selectEatery(eatery));

        card.getChildren().addAll(name, location, status, spacer, select);
        return card;
    }

    private void selectEatery(Eatery eatery) {
        selectedEatery = eatery;

        cart.clear();
        catalog.clear();
        currentMenuItems = List.of();
        currentCategories = List.of();
        categoryNames.clear();

        menuEateryLabel.setText(eatery.getName().getValue());
        menuLocationLabel.setText(eatery.getLocation().getDetails().getValue());

        loadLocations();
        reloadMenuData(true);
        updateCartBar();
        showStep(menuStep, 2);
    }

    private void loadLocations() {
        if (selectedEatery == null) {
            locationComboBox.getItems().clear();
            locationComboBox.setValue(null);
            return;
        }

        List<EateryLocation> locations = eateryRepository.getLocations(selectedEatery.getId());

        if (locations.isEmpty()) {
            locations = List.of(selectedEatery.getLocation());
        }

        locationComboBox.getItems().setAll(locations);
        locationComboBox.setValue(locations.getFirst());
    }

    private void reloadMenuData(boolean force) {
        if (selectedEatery == null) return;

        List<MenuItem> freshItems = menuItemRepository.getMenuItems(selectedEatery.getId()).stream()
                .filter(MenuItem::isAvailable)
                .toList();

        List<Category> freshCategories = categoryRepository.getCategories(selectedEatery.getId());

        boolean contentChanged = force || !sameMenu(currentMenuItems, freshItems);

        currentMenuItems = freshItems;
        currentCategories = freshCategories;

        categoryNames.clear();
        for (Category category : freshCategories) {
            categoryNames.put(category.getId().getValue(), category.getName().getValue());
        }

        catalog.clear();
        for (MenuItem item : freshItems) {
            catalog.put(item.getId().getValue(), item);
        }

        updateCategoryFilter();

        boolean pruned = cart.keySet().removeIf(id -> !catalog.containsKey(id));

        if (contentChanged) {
            renderMenuCards();
        }

        if (pruned) {
            updateCartBar();

            if (summaryStep.isVisible()) {
                renderSummary();
            }

            if (checkoutStep.isVisible()) {
                renderCheckoutSummary();
            }
        }
    }

    private boolean sameMenu(List<MenuItem> previous, List<MenuItem> current) {
        if (previous.size() != current.size()) return false;

        Map<UUID, MenuItem> currentById = new HashMap<>();
        for (MenuItem item : current) {
            currentById.put(item.getId().getValue(), item);
        }

        for (MenuItem old : previous) {
            MenuItem item = currentById.get(old.getId().getValue());

            if (item == null
                    || item.getPrice().getCentavos() != old.getPrice().getCentavos()
                    || !item.getName().equals(old.getName())
                    || !item.getCategoryId().equals(old.getCategoryId())) {
                return false;
            }
        }

        return true;
    }

    private void updateCategoryFilter() {
        List<String> values = new ArrayList<>();
        values.add(ALL_CATEGORIES);
        currentCategories.stream()
                .map(category -> category.getName().getValue())
                .distinct()
                .forEach(values::add);

        String previous = categoryFilterComboBox.getValue();

        if (!categoryFilterComboBox.getItems().equals(values)) {
            categoryFilterComboBox.getItems().setAll(values);

            if (previous == null || !values.contains(previous)) {
                categoryFilterComboBox.setValue(ALL_CATEGORIES);
            } else {
                categoryFilterComboBox.setValue(previous);
            }
        } else if (categoryFilterComboBox.getValue() == null) {
            categoryFilterComboBox.setValue(ALL_CATEGORIES);
        }
    }

    private void renderMenuCards() {
        menuGrid.getChildren().clear();
        menuCards.clear();

        String filter = categoryFilterComboBox.getValue();

        List<MenuItem> visibleItems = currentMenuItems.stream()
                .filter(item -> filter == null
                        || ALL_CATEGORIES.equals(filter)
                        || filter.equals(categoryName(item)))
                .toList();

        menuStatusLabel.setText(visibleItems.size()
                + (visibleItems.size() == 1 ? " item available" : " items available"));

        if (visibleItems.isEmpty()) {
            Label empty = new Label("No items are available in this category.");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #5a6e63;");
            GridPane.setColumnSpan(empty, 3);
            menuGrid.add(empty, 0, 0);
            return;
        }

        for (int i = 0; i < visibleItems.size(); i++) {
            MenuCard card = new MenuCard(visibleItems.get(i));
            menuCards.put(card.item.getId().getValue(), card);
            GridPane.setHgrow(card.root, Priority.ALWAYS);
            menuGrid.add(card.root, i % 3, i / 3);
        }
    }

    private String categoryName(MenuItem item) {
        return categoryNames.getOrDefault(item.getCategoryId().getValue(), "Uncategorized");
    }

    private void changeQuantity(MenuItem item, int delta) {
        UUID id = item.getId().getValue();
        catalog.put(id, item);

        int next = cart.getOrDefault(id, 0) + delta;

        if (next <= 0) {
            cart.remove(id);
        } else {
            cart.put(id, next);
        }

        MenuCard card = menuCards.get(id);
        if (card != null) {
            card.refresh();
        }

        updateCartBar();

        if (summaryStep.isVisible()) {
            renderSummary();
        }

        if (checkoutStep.isVisible()) {
            renderCheckoutSummary();
        }
    }

    private void updateCartBar() {
        int count = cart.values().stream().mapToInt(Integer::intValue).sum();

        cartCountLabel.setText(count + (count == 1 ? " item" : " items"));
        cartTotalLabel.setText(Format.peso(cartSubtotal()));
        viewSummaryButton.setDisable(cart.isEmpty());
    }

    private long cartSubtotal() {
        long total = 0;

        for (Map.Entry<UUID, Integer> entry : cart.entrySet()) {
            MenuItem item = catalog.get(entry.getKey());

            if (item != null) {
                total += item.getPrice().getCentavos() * entry.getValue();
            }
        }

        return total;
    }

    private List<CartLine> cartLines() {
        List<CartLine> lines = new ArrayList<>();

        for (Map.Entry<UUID, Integer> entry : cart.entrySet()) {
            MenuItem item = catalog.get(entry.getKey());

            if (item != null) {
                lines.add(new CartLine(item, entry.getValue()));
            }
        }

        return lines;
    }

    private void renderSummary() {
        summaryEateryLabel.setText(selectedEatery == null
                ? ""
                : selectedEatery.getName().getValue()
                        + "  •  "
                        + selectedEatery.getLocation().getDetails().getValue());

        summaryItemsBox.getChildren().clear();

        if (cart.isEmpty()) {
            Label empty = new Label("Your order is empty. Go back to the menu to add items.");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-size: 13px; -fx-text-fill: #5a6e63;");
            summaryItemsBox.getChildren().add(empty);
        } else {
            for (CartLine line : cartLines()) {
                summaryItemsBox.getChildren().add(summaryRow(line));
            }
        }

        summaryTotalLabel.setText(Format.peso(cartSubtotal()));
        checkoutButton.setDisable(cart.isEmpty());
    }

    private HBox summaryRow(CartLine line) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; "
                + "-fx-border-color: #d8e6de; -fx-border-radius: 10; -fx-padding: 12 14;");

        VBox info = new VBox(3);
        Label name = new Label(line.item().getName().getValue());
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");
        Label unit = new Label(Format.peso(line.item().getPrice()) + " each");
        unit.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63;");
        info.getChildren().addAll(name, unit);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minus = smallButton("-");
        Button plus = smallButton("+");

        Label quantity = new Label(String.valueOf(line.quantity()));
        quantity.setMinWidth(28);
        quantity.setAlignment(Pos.CENTER);
        quantity.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        minus.setOnAction(event -> changeQuantity(line.item(), -1));
        plus.setOnAction(event -> changeQuantity(line.item(), 1));

        Label lineTotal = new Label(Format.peso(line.totalCentavos()));
        lineTotal.setMinWidth(90);
        lineTotal.setAlignment(Pos.CENTER_RIGHT);
        lineTotal.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

        Button remove = new Button("Remove");
        remove.setStyle("-fx-background-color: transparent; -fx-text-fill: #c62828; "
                + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 4 6;");
        remove.setOnAction(event -> {
            cart.remove(line.item().getId().getValue());
            updateCartBar();
            renderSummary();
        });

        row.getChildren().addAll(info, spacer, minus, quantity, plus, lineTotal, remove);
        return row;
    }

    private Button smallButton(String text) {
        Button button = new Button(text);
        button.setMinWidth(30);
        button.setPrefWidth(30);
        button.setStyle("-fx-background-color: #e6f2ec; -fx-text-fill: #00562b; "
                + "-fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 15; "
                + "-fx-padding: 4 0; -fx-cursor: hand;");
        return button;
    }

    private void renderCheckoutSummary() {
        if (selectedEatery == null) {
            checkoutEateryLabel.setText("");
            return;
        }

        checkoutEateryLabel.setText(
                selectedEatery.getName().getValue()
                        + "  •  "
                        + selectedEatery.getLocation().getDetails().getValue()
        );

        checkoutItemsBox.getChildren().clear();

        if (cart.isEmpty()) {
            Label empty = new Label("Your order is empty.");
            empty.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");
            checkoutItemsBox.getChildren().add(empty);
        } else {
            for (CartLine line : cartLines()) {
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);

                Label name = new Label(line.item().getName().getValue() + "  x" + line.quantity());
                name.setWrapText(true);
                name.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label total = new Label(Format.peso(line.totalCentavos()));
                total.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

                row.getChildren().addAll(name, spacer, total);
                checkoutItemsBox.getChildren().add(row);
            }
        }

        renderCheckoutTotals();
        placeOrderButton.setDisable(cart.isEmpty() || selectedEatery == null);
    }

    private void renderCheckoutTotals() {
        long subtotal = cartSubtotal();
        long fee = deliveryFeeCentavos();

        checkoutSubtotalLabel.setText(Format.peso(subtotal));
        checkoutFeeLabel.setText(Format.peso(fee));
        checkoutTotalLabel.setText(Format.peso(subtotal + fee));
    }

    private long deliveryFeeCentavos() {
        return DELIVERY.equals(fulfillmentComboBox.getValue()) && !cart.isEmpty()
                ? new DeliveryFulfillment().getFulfillmentFee().getCentavos()
                : 0;
    }

    @FXML
    private void handleViewSummary() {
        if (cart.isEmpty()) {
            show(Alert.AlertType.INFORMATION, "Your Order", "Add at least one item before viewing the summary.");
            return;
        }

        renderSummary();
        showStep(summaryStep, 3);
    }

    @FXML
    private void handleCheckout() {
        if (cart.isEmpty()) {
            show(Alert.AlertType.INFORMATION, "Checkout", "Add at least one item before checking out.");
            return;
        }

        if (selectedEatery == null) {
            show(Alert.AlertType.WARNING, "Checkout", "Choose an eatery first.");
            return;
        }

        if (locationComboBox.getItems().isEmpty()) {
            loadLocations();
        }

        renderCheckoutSummary();
        showStep(checkoutStep, 4);
    }

    @FXML
    private void handleBackToMenu() {
        showStep(menuStep, 2);
    }

    @FXML
    private void handleBackToSummary() {
        renderSummary();
        showStep(summaryStep, 3);
    }

    @FXML
    private void handleChangeEatery() {
        if (cart.isEmpty()) {
            selectedEatery = null;
            renderEateries();
            showStep(eateryStep, 1);
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Change Eatery");
        confirmation.setHeaderText("Start over with another eatery?");
        confirmation.setContentText("Changing the eatery will clear the items in your order.");

        Optional<javafx.scene.control.ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != javafx.scene.control.ButtonType.OK) return;

        cart.clear();
        catalog.clear();
        menuCards.clear();
        currentMenuItems = List.of();
        currentCategories = List.of();
        categoryNames.clear();
        selectedEatery = null;

        updateCartBar();
        renderEateries();
        showStep(eateryStep, 1);
    }

    @FXML
    private void handleExit() throws IOException {
        if (!cart.isEmpty()) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Leave Order");
            confirmation.setHeaderText("Leave without placing this order?");
            confirmation.setContentText("The items in your order will be cleared.");

            Optional<javafx.scene.control.ButtonType> result = confirmation.showAndWait();

            if (result.isEmpty() || result.get() != javafx.scene.control.ButtonType.OK) return;
        }

        autoRefresh.stop();
        viewManager.showLanding();
    }

    @FXML
    private void handlePlaceOrder() throws IOException {
        Eatery eatery = selectedEatery;
        EateryLocation selectedLocation = locationComboBox.getValue();

        if (eatery == null) {
            show(Alert.AlertType.WARNING, "Cannot Place Order", "Choose an eatery first.");
            return;
        }

        if (cart.isEmpty()) {
            show(Alert.AlertType.WARNING, "Cannot Place Order", "Your cart is empty.");
            return;
        }

        if (selectedLocation == null) {
            show(Alert.AlertType.WARNING, "Cannot Place Order", "Choose a location for this order.");
            return;
        }

        List<OrderLine> lines = new ArrayList<>();

        for (CartLine cartLine : cartLines()) {
            Optional<MenuItem> fresh = menuItemRepository.getMenuItem(cartLine.item().getId());

            if (fresh.isEmpty() || !fresh.get().isAvailable()) {
                show(Alert.AlertType.WARNING, "Item Unavailable",
                        cartLine.item().getName().getValue()
                                + " is no longer available. Please remove it from your order.");
                reloadMenuData(true);
                return;
            }

            MenuItem item = fresh.get();
            lines.add(new OrderLine(
                    item.getId(),
                    item.getName(),
                    item.getPrice(),
                    Quantity.of(cartLine.quantity()).getValue()
            ));
        }

        Fulfillment fulfillment = DELIVERY.equals(fulfillmentComboBox.getValue())
                ? new DeliveryFulfillment()
                : new PickupFulfillment();

        Location location = new Location(
                selectedLocation.getLocationId(),
                selectedLocation.getDetails()
        );

        List<OrderEvent> history = new ArrayList<>();
        history.add(new OrderEvent(OrderStage.PENDING, Instant.now()));

        Order order = new Order(
                new Id<>(UUID.randomUUID()),
                eatery.getId(),
                fulfillment,
                location,
                lines,
                history
        );

        if (!orderRepository.save(order)) {
            show(Alert.AlertType.ERROR, "Order Failed", "Your order could not be saved. Please try again.");
            return;
        }

        show(Alert.AlertType.INFORMATION, "Order Placed", receipt(order, eatery));

        autoRefresh.stop();
        viewManager.showLanding();
    }

    private String receipt(Order order, Eatery eatery) {
        StringBuilder text = new StringBuilder();
        text.append("Order ID: ").append(Format.shortId(order.getId())).append("\n");
        text.append("Eatery: ").append(eatery.getName().getValue()).append("\n");
        text.append("Location: ").append(order.getLocation().getName().getValue()).append("\n");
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

    private final class MenuCard {
        private final MenuItem item;
        private final VBox root = new VBox(8);
        private final Button addButton = new Button("Add to Order");
        private final HBox stepper = new HBox(8);
        private final Label quantityLabel = new Label("0");

        private MenuCard(MenuItem item) {
            this.item = item;

            root.setStyle(CARD_STYLE);
            root.setMaxWidth(Double.MAX_VALUE);
            root.setMinHeight(175);
            root.setPrefHeight(175);

            Label category = new Label(categoryName(item).toUpperCase());
            category.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #5a6e63;");

            Label name = new Label(item.getName().getValue());
            name.setWrapText(true);
            name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

            Label price = new Label(Format.peso(item.getPrice()));
            price.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);

            addButton.setMaxWidth(Double.MAX_VALUE);
            addButton.setStyle("-fx-background-color: #00703c; -fx-text-fill: #ffffff; "
                    + "-fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 8; "
                    + "-fx-padding: 8 0; -fx-cursor: hand;");
            addButton.setOnAction(event -> changeQuantity(item, 1));

            Button minus = smallButton("-");
            Button plus = smallButton("+");

            quantityLabel.setMinWidth(28);
            quantityLabel.setAlignment(Pos.CENTER);
            quantityLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

            minus.setOnAction(event -> changeQuantity(item, -1));
            plus.setOnAction(event -> changeQuantity(item, 1));

            stepper.setAlignment(Pos.CENTER_LEFT);
            stepper.getChildren().addAll(minus, quantityLabel, plus);

            root.getChildren().addAll(category, name, price, spacer, addButton, stepper);
            refresh();
        }

        private void refresh() {
            int quantity = cart.getOrDefault(item.getId().getValue(), 0);
            boolean inCart = quantity > 0;

            addButton.setVisible(!inCart);
            addButton.setManaged(!inCart);
            stepper.setVisible(inCart);
            stepper.setManaged(inCart);
            quantityLabel.setText(String.valueOf(quantity));
        }
    }
}
