package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.location.Location;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.model.order.DeliveryFulfillment;
import ph.edu.dlsu.kiosk.model.order.Fulfillment;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderEvent;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.model.order.OrderStage;
import ph.edu.dlsu.kiosk.model.order.PickupFulfillment;
import ph.edu.dlsu.kiosk.model.order.Quantity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class OrderRepository {
    private static final String SELECT_ORDERS = """
            SELECT o.id, o.eatery_id, o.location_id, o.fulfillment, o.status,
                   l.name AS location_name
            FROM `Order` o
            JOIN Location l ON l.id = o.location_id
            """;

    private final Connection connection;

    private record OrderRow(
            String id,
            String eateryId,
            String locationId,
            String locationName,
            String fulfillment,
            String status
    ) {
    }

    public List<Order> getOrders() {
        return queryOrders("", null);
    }

    public List<Order> getOrders(Id<Eatery, UUID> eateryId) {
        return queryOrders(" WHERE o.eatery_id = ?", eateryId.getValue().toString());
    }

    public Optional<Order> getOrder(Id<Order, UUID> id) {
        List<Order> found = queryOrders(" WHERE o.id = ?", id.getValue().toString());
        return found.isEmpty() ? Optional.empty() : Optional.of(found.getFirst());
    }

    public boolean save(Order order) {
        String upsertOrder = """
                INSERT INTO `Order` (id, eatery_id, location_id, fulfillment, status)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    location_id = VALUES(location_id),
                    fulfillment = VALUES(fulfillment),
                    status = VALUES(status)
                """;
        String deleteLines = "DELETE FROM OrderLine WHERE order_id = ? AND eatery_id = ?";
        String insertLine = """
                INSERT INTO OrderLine (order_id, eatery_id, menu_item_id, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?)
                """;
        String deleteEvents = "DELETE FROM OrderEvent WHERE order_id = ?";
        String insertEvent = """
                INSERT INTO OrderEvent (order_id, stage, occurred_at)
                VALUES (?, ?, ?)
                """;

        String orderId = order.getId().getValue().toString();
        String eateryId = order.getEateryId().getValue().toString();
        boolean previousAutoCommit = true;

        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(upsertOrder)) {
                statement.setString(1, orderId);
                statement.setString(2, eateryId);
                statement.setString(3, order.getLocation().getId().getValue().toString());
                statement.setString(4, order.getFulfillment() instanceof DeliveryFulfillment ? "DELIVERY" : "PICKUP");
                statement.setString(5, order.getCurrentStage().name());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteLines)) {
                statement.setString(1, orderId);
                statement.setString(2, eateryId);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insertLine)) {
                for (OrderLine line : order.getOrderLines()) {
                    statement.setString(1, orderId);
                    statement.setString(2, eateryId);
                    statement.setString(3, line.getMenuItemId().getValue().toString());
                    statement.setInt(4, (int) line.getQuantity().getValue());
                    statement.setLong(5, line.getUnitPrice().getCentavos());
                    statement.addBatch();
                }
                statement.executeBatch();
            }

            try (PreparedStatement statement = connection.prepareStatement(deleteEvents)) {
                statement.setString(1, orderId);
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insertEvent)) {
                for (OrderEvent event : order.getHistory()) {
                    statement.setString(1, orderId);
                    statement.setString(2, event.getStage().name());
                    statement.setTimestamp(3, Timestamp.from(event.getOccurredAt()));
                    statement.addBatch();
                }
                statement.executeBatch();
            }

            connection.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try {
                connection.rollback();
            } catch (SQLException ignored) {
            }
            return false;
        } finally {
            try {
                connection.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
            }
        }
    }

    public boolean delete(Id<Order, UUID> id) {
        String query = "DELETE FROM `Order` WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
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

    private List<Order> queryOrders(String where, String parameter) {
        String query = SELECT_ORDERS + where + " ORDER BY o.seq";
        List<OrderRow> rows = new ArrayList<>();
        List<Order> orders = new ArrayList<>();

        try {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                if (parameter != null) {
                    statement.setString(1, parameter);
                }

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        rows.add(new OrderRow(
                                resultSet.getString("id"),
                                resultSet.getString("eatery_id"),
                                resultSet.getString("location_id"),
                                resultSet.getString("location_name"),
                                resultSet.getString("fulfillment"),
                                resultSet.getString("status")
                        ));
                    }
                }
            }

            for (OrderRow row : rows) {
                mapOrder(row).ifPresent(orders::add);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    private Optional<Order> mapOrder(OrderRow row) throws SQLException {
        Id<Order, UUID> orderId;
        Id<Eatery, UUID> eateryId;
        Id<Location, UUID> locationId;

        try {
            orderId = new Id<>(UUID.fromString(row.id()));
            eateryId = new Id<>(UUID.fromString(row.eateryId()));
            locationId = new Id<>(UUID.fromString(row.locationId()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        Fulfillment fulfillment = switch (row.fulfillment()) {
            case "DELIVERY" -> new DeliveryFulfillment();
            case "PICKUP" -> new PickupFulfillment();
            default -> null;
        };

        Result<Name, Name.Error> locationName = Name.of(row.locationName());
        if (fulfillment == null || locationName.isFailure()) {
            return Optional.empty();
        }

        Location location = new Location(locationId, locationName.getValue());
        List<OrderLine> orderLines = loadOrderLines(row.id(), row.eateryId());
        List<OrderEvent> history = loadOrderEvents(row.id());

        if (history.isEmpty()) {
            // Fallback to current status column if no events exist.
            try {
                OrderStage stage = OrderStage.valueOf(row.status());
                history.add(new OrderEvent(stage, java.time.Instant.now()));
            } catch (Exception ignored) {
                return Optional.empty();
            }
        }

        return Optional.of(new Order(orderId, eateryId, fulfillment, location, orderLines, history));
    }

    private List<OrderLine> loadOrderLines(String orderId, String eateryId) throws SQLException {
        String query = """
                SELECT ol.menu_item_id, ol.quantity, ol.unit_price, mi.name AS menu_item_name
                FROM OrderLine ol
                LEFT JOIN MenuItem mi
                    ON mi.id = ol.menu_item_id AND mi.eatery_id = ol.eatery_id
                WHERE ol.order_id = ? AND ol.eatery_id = ?
                ORDER BY ol.menu_item_id
                """;
        List<OrderLine> lines = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, orderId);
            statement.setString(2, eateryId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Id<MenuItem, UUID> menuItemId;
                    try {
                        menuItemId = new Id<>(UUID.fromString(resultSet.getString("menu_item_id")));
                    } catch (IllegalArgumentException e) {
                        continue;
                    }

                    String nameValue = resultSet.getString("menu_item_name");
                    if (nameValue == null || nameValue.isBlank()) {
                        nameValue = "Unknown Item";
                    }
                    Result<Name, Name.Error> name = Name.of(nameValue);
                    Result<Price, Price.Error> unitPrice = Price.ofCentavos(resultSet.getLong("unit_price"));
                    Result<Quantity, Quantity.Error> quantity = Quantity.of(resultSet.getInt("quantity"));

                    if (name.isFailure() || unitPrice.isFailure() || quantity.isFailure()) {
                        continue;
                    }

                    lines.add(new OrderLine(menuItemId, name.getValue(), unitPrice.getValue(), quantity.getValue()));
                }
            }
        }

        return lines;
    }

    private List<OrderEvent> loadOrderEvents(String orderId) throws SQLException {
        String query = "SELECT stage, occurred_at FROM OrderEvent WHERE order_id = ? ORDER BY occurred_at, id";
        List<OrderEvent> events = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    try {
                        Timestamp occurredAt = resultSet.getTimestamp("occurred_at");
                        if (occurredAt == null) {
                            continue;
                        }
                        events.add(new OrderEvent(
                                OrderStage.valueOf(resultSet.getString("stage")),
                                occurredAt.toInstant()
                        ));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }

        return events;
    }
}
