
package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.order.*;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.Format;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class DashboardController {
    @FXML private Label eateryInfoLabel;
    @FXML private Label eateryStatusLabel;

    @FXML private Label todayTotalOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label completedOrdersLabel;
    @FXML private Label todayGrossSalesLabel;

    @FXML private VBox recentOrdersBox;

    private EateryAccount account;
    private OrderRepository orderRepository;

    public void initialize(EateryAccount account, OrderRepository orderRepository, EateryRepository eateryRepository) {
        this.account = account;
        this.orderRepository = orderRepository;

        eateryRepository.getEatery(account.getEateryId()).ifPresent(eatery -> {
            eateryInfoLabel.setText(
                    eatery.getName().getValue()
                            + "  •  "
                            + eatery.getLocation().getDetails().getValue()
            );

            eateryStatusLabel.setText(eatery.isOpen() ? "OPEN" : "CLOSED");
            eateryStatusLabel.setStyle(eatery.isOpen()
                    ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #00562b; "
                            + "-fx-background-color: #e6f2ec; -fx-background-radius: 20; -fx-padding: 5 12;"
                    : "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #c62828; "
                            + "-fx-background-color: #fdecea; -fx-background-radius: 20; -fx-padding: 5 12;");
        });

        refresh();

        Timeline autoRefresh = new Timeline();
        autoRefresh.getKeyFrames().add(new KeyFrame(javafx.util.Duration.seconds(5), event -> {
            if (recentOrdersBox.getScene() == null || recentOrdersBox.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }
            refresh();
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    public void refresh() {
        LocalDate today = LocalDate.now();

        List<Order> orders = orderRepository.getOrders(account.getEateryId());

        List<Order> todaysOrders = orders.stream()
                .filter(order -> order.getCreatedAt()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .equals(today))
                .toList();

        List<Order> completedToday = orders.stream()
                .filter(order -> order.getCompletedAt()
                        .map(instant -> instant.atZone(ZoneId.systemDefault())
                                .toLocalDate()
                                .equals(today))
                        .orElse(false))
                .toList();

        long activeOrders = orders.stream()
                .filter(Order::isActive)
                .count();

        long grossSales = completedToday.stream()
                .mapToLong(order -> order.getTotalPrice().getCentavos())
                .sum();

        todayTotalOrdersLabel.setText(String.valueOf(todaysOrders.size()));
        pendingOrdersLabel.setText(String.valueOf(activeOrders));
        completedOrdersLabel.setText(String.valueOf(completedToday.size()));
        todayGrossSalesLabel.setText(String.format("₱%.2f", grossSales / 100.0));

        List<Order> recentOrders = orders.stream()
                .sorted(Comparator.comparing(Order::getCreatedAt).reversed())
                .limit(8)
                .toList();

        renderRecentOrders(recentOrders);
    }

    private void renderRecentOrders(List<Order> orders) {
        recentOrdersBox.getChildren().clear();

        if (orders.isEmpty()) {
            Label empty = new Label("No orders yet. New kiosk orders will show up here.");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-size: 12px; -fx-text-fill: #5a6e63; -fx-padding: 6;");
            recentOrdersBox.getChildren().add(empty);
            return;
        }

        for (Order order : orders) {
            recentOrdersBox.getChildren().add(recentOrderRow(order));
        }
    }

    private Node recentOrderRow(Order order) {
        Label id = new Label("#" + Format.shortId(order.getId()));
        id.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #16291e;");

        Label meta = new Label(
                order.getLocation().getName().getValue()
                        + "  •  "
                        + Format.fulfillment(order.getFulfillment())
                        + "  •  "
                        + order.getOrderLines().size()
                        + (order.getOrderLines().size() == 1 ? " item" : " items")
        );
        meta.setStyle("-fx-font-size: 11px; -fx-text-fill: #5a6e63;");

        VBox left = new VBox(2, id, meta);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label total = new Label(Format.peso(order.getTotalPrice()));
        total.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #00562b;");

        HBox row = new HBox(12, left, stageBadge(order.getCurrentStage()), total);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; "
                + "-fx-border-color: #d8e6de; -fx-border-radius: 10; -fx-padding: 10 14;");

        return row;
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
}
