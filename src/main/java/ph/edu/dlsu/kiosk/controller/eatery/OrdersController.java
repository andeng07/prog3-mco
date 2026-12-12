package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.model.order.OrderStage;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class OrdersController {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, h:mm a")
                    .withZone(ZoneId.systemDefault());

    private static final List<OrderStage> TRANSITION_ORDER = List.of(
            OrderStage.CONFIRMED,
            OrderStage.PREPARING,
            OrderStage.READY,
            OrderStage.COMPLETED,
            OrderStage.REJECTED,
            OrderStage.CANCELLED
    );

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-background-radius: 12; "
                    + "-fx-border-color: #d8e6de; -fx-border-radius: 12; -fx-padding: 14; "
                    + "-fx-effect: dropshadow(gaussian, rgba(0, 77, 37, 0.08), 10, 0, 0, 3);";

    private static final String POSITIVE_BUTTON =
            "-fx-background-color: #00703c; -fx-text-fill: #ffffff; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 14; "
                    + "-fx-cursor: hand;";

    private static final String NEGATIVE_BUTTON =
            "-fx-background-color: #fdecea; -fx-text-fill: #c62828; -fx-font-weight: bold; "
                    + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 7 14; "
                    + "-fx-cursor: hand;";

    @FXML private Label ordersCountLabel;
    @FXML private FlowPane ordersBox;

    private EateryAccount account;
    private OrderRepository orderRepository;

    private Timeline autoRefresh;
    private String lastSignature;

    public void initialize(
            EateryAccount account,
            OrderRepository orderRepository
    ) {
        this.account = account;
        this.orderRepository = orderRepository;

        refresh();
        startAutoRefresh();
    }

    private void startAutoRefresh() {
        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            if (ordersBox.getScene() == null || ordersBox.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }

            refresh();
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    @FXML
    private void handleRefresh() {
        lastSignature = null;
        refresh();
    }

    public void refresh() {
        List<Order> orders = new ArrayList<>(
                orderRepository.getOrders(account.getEateryId())
        );

        orders.sort(Comparator.comparing(Order::getCreatedAt).reversed());

        long activeCount = orders.stream().filter(Order::isActive).count();
        ordersCountLabel.setText(
                orders.size() + (orders.size() == 1 ? " order" : " orders")
                        + (activeCount > 0 ? "  •  " + activeCount + " active" : "")
        );

        String signature = signature(orders);

        if (signature.equals(lastSignature)) {
            return;
        }

        lastSignature = signature;
        ordersBox.getChildren().clear();

        if (orders.isEmpty()) {
            ordersBox.getChildren().add(emptyState());
            return;
        }

        for (Order order : orders) {
            ordersBox.getChildren().add(orderCard(order));
        }
    }

    private String signature(List<Order> orders) {
        StringBuilder builder = new StringBuilder();

        for (Order order : orders) {
            builder.append(order.getId().getValue())
                    .append('|')
                    .append(order.getCurrentStage())
                    .append('|')
                    .append(order.getHistory().size())
                    .append('|')
                    .append(order.getTotalPrice().getCentavos())
                    .append('|')
                    .append(order.getOrderLines().size())
                    .append(';');
        }

        return builder.toString();
    }

    private Node orderCard(Order order) {
        VBox card = new VBox(10);
        card.setPrefWidth(360);
        card.setMinWidth(340);
        card.setStyle(CARD_STYLE);

        card.getChildren().add(cardHeader(order));
        card.getChildren().add(cardMeta(order));
        card.getChildren().add(new Separator());
        card.getChildren().add(itemsBox(order));
        card.getChildren().add(new Separator());
        card.getChildren().add(totalRow(order));
        card.getChildren().add(actionRow(order));

        return card;
    }

    private HBox cardHeader(Order order) {
        Label id = new Label("#" + Format.shortId(order.getId()));
        id.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, id, spacer, stageBadge(order.getCurrentStage()));
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private HBox cardMeta(Order order) {
        Label location = new Label(order.getLocation().getName().getValue());
        location.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");

        Label dot = new Label("•");
        dot.setStyle("-fx-font-size: 12px; -fx-text-fill: #a7c7b5;");

        Label fulfillment = new Label(Format.fulfillment(order.getFulfillment()));
        fulfillment.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label updated = new Label(DATE_FORMAT.format(
                order.getHistory().getLast().getOccurredAt()
        ));
        updated.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63;");

        HBox meta = new HBox(6, location, dot, fulfillment, spacer, updated);
        meta.setAlignment(Pos.CENTER_LEFT);
        return meta;
    }

    private VBox itemsBox(Order order) {
        VBox items = new VBox(6);

        for (OrderLine line : order.getOrderLines()) {
            Label name = new Label(
                    line.getMenuItemName().getValue() + "  x" + line.getQuantity().getValue()
            );
            name.setWrapText(true);
            name.setStyle("-fx-font-size: 12px; -fx-text-fill: #1e3529;");
            HBox.setHgrow(name, Priority.ALWAYS);

            Label amount = new Label(Format.peso(
                    line.getUnitPrice().getCentavos() * line.getQuantity().getValue()
            ));
            amount.setStyle("-fx-font-size: 12px; -fx-text-fill: #16291e;");

            HBox row = new HBox(8, name, amount);
            row.setAlignment(Pos.CENTER_LEFT);
            items.getChildren().add(row);
        }

        return items;
    }

    private HBox totalRow(Order order) {
        Label label = new Label("Total");
        label.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label value = new Label(Format.peso(order.getTotalPrice()));
        value.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

        HBox row = new HBox(8, label, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Node actionRow(Order order) {
        Set<OrderStage> transitions = order.getAvailableTransitions();

        if (transitions.isEmpty()) {
            Label closed = new Label("Order closed — no further actions.");
            closed.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63; -fx-font-style: italic;");
            return closed;
        }

        FlowPane actions = new FlowPane(8, 8);
        actions.setAlignment(Pos.CENTER_LEFT);

        for (OrderStage stage : TRANSITION_ORDER) {
            if (transitions.contains(stage)) {
                actions.getChildren().add(transitionButton(order, stage));
            }
        }

        return actions;
    }

    private Button transitionButton(Order order, OrderStage nextStage) {
        boolean negative = nextStage == OrderStage.REJECTED
                || nextStage == OrderStage.CANCELLED;

        Button button = new Button(transitionLabel(nextStage));
        button.setStyle(negative ? NEGATIVE_BUTTON : POSITIVE_BUTTON);
        button.setOnAction(event -> performTransition(order, nextStage));

        return button;
    }

    private String transitionLabel(OrderStage stage) {
        return switch (stage) {
            case CONFIRMED -> "Confirm";
            case PREPARING -> "Start Preparing";
            case READY -> "Mark Ready";
            case COMPLETED -> "Complete";
            case REJECTED -> "Reject";
            case CANCELLED -> "Cancel";
            case PENDING -> "Pending";
        };
    }

    private void performTransition(Order order, OrderStage nextStage) {
        OrderStage previousStage = order.getCurrentStage();

        if (!order.transitionTo(nextStage)) {
            show(Alert.AlertType.WARNING, "Invalid Transition",
                    "This order cannot move from "
                            + Format.stage(previousStage)
                            + " to "
                            + Format.stage(nextStage)
                            + ".");
            return;
        }

        if (!orderRepository.save(order)) {
            show(Alert.AlertType.ERROR, "Update Failed",
                    "The order status could not be saved. Please try again.");
            refresh();
            return;
        }

        refresh();
    }

    private Label stageBadge(OrderStage stage) {
        Label badge = new Label(Format.stage(stage).toUpperCase());
        badge.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 20; "
                        + "-fx-padding: 3 10; "
                        + switch (stage) {
                    case PENDING -> "-fx-text-fill: #b26a00; -fx-background-color: #fdf1dc;";
                    case CONFIRMED -> "-fx-text-fill: #1558a8; -fx-background-color: #e7f0fd;";
                    case PREPARING -> "-fx-text-fill: #6a4bb0; -fx-background-color: #efe9fb;";
                    case READY -> "-fx-text-fill: #00703c; -fx-background-color: #e6f2ec;";
                    case COMPLETED -> "-fx-text-fill: #00562b; -fx-background-color: #d9efe3;";
                    case REJECTED, CANCELLED -> "-fx-text-fill: #c62828; -fx-background-color: #fdecea;";
                }
        );
        return badge;
    }

    private Node emptyState() {
        VBox box = new VBox(6);
        box.setPrefWidth(360);
        box.setMinWidth(300);
        box.setStyle(CARD_STYLE);
        box.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("No orders yet");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label hint = new Label("New kiosk orders will appear here automatically.");
        hint.setWrapText(true);
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63;");

        box.getChildren().addAll(title, hint);
        return box;
    }

    private void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
