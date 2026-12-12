
package ph.edu.dlsu.kiosk.controller.eatery;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.model.order.*;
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
    @FXML private Label todayTotalOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label completedOrdersLabel;
    @FXML private Label todayGrossSalesLabel;

    @FXML private TableView<Order> recentOrdersTable;
    @FXML private TableColumn<Order, String> recentOrderIdColumn;
    @FXML private TableColumn<Order, OrderStage> recentOrderStageColumn;
    @FXML private TableColumn<Order, String> recentOrderFulfillmentColumn;
    @FXML private TableColumn<Order, Integer> recentOrderLinesColumn;
    @FXML private TableColumn<Order, Price> recentOrderTotalColumn;

    private EateryAccount account;
    private OrderRepository orderRepository;

    public void initialize(EateryAccount account, OrderRepository orderRepository) {
        this.account = account;
        this.orderRepository = orderRepository;

        configureRecentOrdersTable();
        refresh();

        Timeline autoRefresh = new Timeline();
        autoRefresh.getKeyFrames().add(new KeyFrame(javafx.util.Duration.seconds(5), event -> {
            if (recentOrdersTable.getScene() == null || recentOrdersTable.getScene().getWindow() == null) {
                autoRefresh.stop();
                return;
            }
            refresh();
        }));
        autoRefresh.setCycleCount(Animation.INDEFINITE);
        autoRefresh.play();
    }

    private void configureRecentOrdersTable() {
        recentOrderIdColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        Format.shortId(cell.getValue().getId())
                )
        );

        recentOrderStageColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getCurrentStage()
                )
        );

        recentOrderFulfillmentColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getFulfillment()
                                .getClass()
                                .getSimpleName()
                                .replace("Fulfillment", "")
                )
        );

        recentOrderLinesColumn.setCellValueFactory(cell ->
                new SimpleIntegerProperty(
                        cell.getValue().getOrderLines().size()
                ).asObject()
        );

        recentOrderTotalColumn.setCellValueFactory(cell ->
                new SimpleObjectProperty<>(
                        cell.getValue().getTotalPrice()
                )
        );

        recentOrderTotalColumn.setCellFactory(_ ->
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
                .limit(10)
                .toList();

        recentOrdersTable.getItems().setAll(recentOrders);
    }
}
