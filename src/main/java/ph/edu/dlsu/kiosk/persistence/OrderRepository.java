package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.order.Fulfillment;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderEvent;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.model.order.OrderStage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class OrderRepository {
    private final Connection connection;

    public List<Order> getOrders() {
        String query = "SELECT id, eatery_id FROM `Order`";
        List<Order> orders = new ArrayList<>();

        try (
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                mapOrder(resultSet).ifPresent(orders::add);
            }
            return orders;
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Optional<Order> getOrder(Id<Order, UUID> id) {
        String query = "SELECT id, eatery_id FROM `Order` WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? mapOrder(resultSet)
                        : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Order order) {
        String upsertOrder = """
                INSERT INTO `Order` (id, eatery_id)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id)
                """;
        String deleteLines = "DELETE FROM OrderLine WHERE order_id = ?";
        String insertLine = """
                INSERT INTO OrderLine (order_id, menu_item_id, name, unit_price, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        String deleteEvents = "DELETE FROM OrderEvent WHERE order_id = ?";
        String insertEvent = """
                INSERT INTO OrderEvent (order_id, stage, occured_at)
                VALUES (?, ?, ?)
                """;

        try {
            try (PreparedStatement statement = connection.prepareStatement(upsertOrder)) {
                statement.setString(1, order.getId().getValue().toString());
                statement.setString(2, order.getEateryId().getValue().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteLines)) {
                statement.setString(1, order.getId().getValue().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insertLine)) {
                for (OrderLine line : order.getOrderLines()) {
                    statement.setString(1, order.getId().getValue().toString());
                    // Wire menu_item_id, name, unit_price, quantity once OrderLine getters are confirmed
                    statement.setString(2, "");
                    statement.setString(3, "");
                    statement.setLong(4, 0L);
                    statement.setInt(5, 0);
                    statement.addBatch();
                }
                statement.executeBatch();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteEvents)) {
                statement.setString(1, order.getId().getValue().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insertEvent)) {
                ZoneId zone = ZoneId.systemDefault();
                for (OrderEvent event : order.getHistory()) {
                    statement.setString(1, order.getId().getValue().toString());
                    statement.setString(2, event.getStage().name());
                    statement.setTime(3, Time.valueOf(event.getOccurredAt().atZone(zone).toLocalTime()));
                    statement.addBatch();
                }
                statement.executeBatch();
            }

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Order, UUID> id) {
        String deleteLines = "DELETE FROM OrderLine WHERE order_id = ?";
        String deleteEvents = "DELETE FROM OrderEvent WHERE order_id = ?";
        String deleteOrder = "DELETE FROM `Order` WHERE id = ?";

        try {
            try (PreparedStatement statement = connection.prepareStatement(deleteLines)) {
                statement.setString(1, id.getValue().toString());
                statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement(deleteEvents)) {
                statement.setString(1, id.getValue().toString());
                statement.executeUpdate();
            }
            try (PreparedStatement statement = connection.prepareStatement(deleteOrder)) {
                statement.setString(1, id.getValue().toString());
                return statement.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Id<Order, UUID> id) {
        String query = "SELECT 1 FROM `Order` WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Optional<Order> mapOrder(ResultSet resultSet) throws SQLException {
        Id<Order, UUID> orderId = new Id<>(UUID.fromString(resultSet.getString("id")));
        Id<Eatery, UUID> eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));

        // Construct Fulfillment and OrderLine once Fulfillment and OrderLine classes are shared
        Fulfillment fulfillment = null;
        List<OrderLine> orderLines = loadOrderLines(orderId);
        List<OrderEvent> history = loadOrderEvents(orderId);

        if (fulfillment == null || history.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                new Order(
                        orderId,
                        eateryId,
                        fulfillment,
                        orderLines,
                        history
                )
        );
    }

    private List<OrderLine> loadOrderLines(Id<Order, UUID> orderId) throws SQLException {
        String query = "SELECT menu_item_id, name, unit_price, quantity FROM OrderLine WHERE order_id = ?";
        List<OrderLine> lines = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, orderId.getValue().toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    // Construct OrderLine once OrderLine class and getters/constructors are shared
                }
            }
        }
        return lines;
    }

    private List<OrderEvent> loadOrderEvents(Id<Order, UUID> orderId) throws SQLException {
        String query = "SELECT stage, occured_at FROM OrderEvent WHERE order_id = ?";
        List<OrderEvent> events = new ArrayList<>();
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, orderId.getValue().toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    OrderStage stage = OrderStage.valueOf(rs.getString("stage"));
                    Time time = rs.getTime("occured_at");
                    Instant occurredAt = time.toLocalTime().atDate(today).atZone(zone).toInstant();
                    events.add(new OrderEvent(stage, occurredAt));
                }
            }
        }
        return events;
    }
}