
package ph.edu.dlsu.kiosk.controller.eatery;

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

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DashboardController {
    @FXML private Label todayTotalOrdersLabel;
    @FXML private Label pendingOrdersLabel;
    @FXML private Label completedOrdersLabel;
    @FXML private Label todayGrossSalesLabel;

    @FXML private TableView<Order> recentOrdersTable;
    @FXML private TableColumn<Order, Integer> recentOrderIdColumn;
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
        populateSampleData();
        refresh();
    }

    private void configureRecentOrdersTable() {
        recentOrderIdColumn.setCellValueFactory(cell ->
                new SimpleIntegerProperty(
                        cell.getValue().getId().getValue()
                ).asObject()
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
                                : String.format("₱%.2f", price.getValue() / 100.0)
                        );
                    }
                }
        );
    }

    public void refresh() {
        LocalDate today = LocalDate.now();

        List<Order> orders = orderRepository.getOrders().stream()
                .filter(order -> order.getEateryId().equals(account.getEateryId()))
                .toList();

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
                .peek(IO::println)
                .mapToLong(order -> order.getTotalPrice().getValue())
                .peek(IO::println)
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

    private void populateSampleData() {
        Id<Eatery, Integer> eateryId = account.getEateryId();

        // Avoid adding duplicate sample data.
        boolean hasOrders = orderRepository.getOrders().stream()
                .anyMatch(order -> order.getEateryId().equals(eateryId));

        if (hasOrders) return;

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate twoDaysAgo = today.minusDays(2);

        List<Order> samples = List.of(
                // Today's orders
                createSampleOrder(1, eateryId, new PickupFulfillment(),
                        OrderStage.PENDING, today, 10, 15),

                createSampleOrder(2, eateryId, new DeliveryFulfillment(),
                        OrderStage.PREPARING, today, 10, 30),

                createSampleOrder(3, eateryId, new DeliveryFulfillment(),
                        OrderStage.COMPLETED, today, 9, 0),

                createSampleOrder(4, eateryId, new PickupFulfillment(),
                        OrderStage.REJECTED, today, 8, 30),

                createSampleOrder(5, eateryId, new PickupFulfillment(),
                        OrderStage.COMPLETED, today, 11, 0),

                // Yesterday's orders
                createSampleOrder(6, eateryId, new DeliveryFulfillment(),
                        OrderStage.CONFIRMED, yesterday, 14, 20),

                createSampleOrder(7, eateryId, new DeliveryFulfillment(),
                        OrderStage.CANCELLED, yesterday, 12, 45),

                // Older order
                createSampleOrder(8, eateryId, new PickupFulfillment(),
                        OrderStage.READY, twoDaysAgo, 16, 10)
        );

        samples.forEach(orderRepository::save);
    }

    private Order createSampleOrder(
            int orderId,
            Id<Eatery, Integer> eateryId,
            Fulfillment fulfillment,
            OrderStage finalStage,
            LocalDate date,
            int hour,
            int minute
    ) {
        Instant createdAt = date.atTime(hour, minute)
                .atZone(ZoneId.systemDefault())
                .toInstant();

        List<OrderLine> lines = List.of(
                new OrderLine(
                        new Id<>(101),
                        Name.of("Chicken Inasal").getValue(),
                        Price.ofCentavos(12500).getValue(),
                        Quantity.of(2).getValue()
                ),
                new OrderLine(
                        new Id<>(102),
                        Name.of("Iced Tea").getValue(),
                        Price.ofCentavos(3500).getValue(),
                        Quantity.of(1).getValue()
                )
        );

        List<OrderStage> stages = switch (finalStage) {
            case PENDING -> List.of(
                    OrderStage.PENDING
            );
            case CONFIRMED -> List.of(
                    OrderStage.PENDING,
                    OrderStage.CONFIRMED
            );
            case PREPARING -> List.of(
                    OrderStage.PENDING,
                    OrderStage.CONFIRMED,
                    OrderStage.PREPARING
            );
            case READY -> List.of(
                    OrderStage.PENDING,
                    OrderStage.CONFIRMED,
                    OrderStage.PREPARING,
                    OrderStage.READY
            );
            case COMPLETED -> List.of(
                    OrderStage.PENDING,
                    OrderStage.CONFIRMED,
                    OrderStage.PREPARING,
                    OrderStage.READY,
                    OrderStage.COMPLETED
            );
            case REJECTED -> List.of(
                    OrderStage.PENDING,
                    OrderStage.REJECTED
            );
            case CANCELLED -> List.of(
                    OrderStage.PENDING,
                    OrderStage.CONFIRMED,
                    OrderStage.CANCELLED
            );
        };

        List<OrderEvent> history = new ArrayList<>();

        for (int i = 0; i < stages.size(); i++) {
            history.add(new OrderEvent(
                    stages.get(i),
                    createdAt.plus(Duration.ofMinutes(i * 5L))
            ));
        }

        return new Order(
                new Id<>(orderId),
                eateryId,
                fulfillment,
                lines,
                history
        );
    }
}
