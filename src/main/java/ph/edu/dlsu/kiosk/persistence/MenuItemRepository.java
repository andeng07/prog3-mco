package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class MenuItemRepository {
    private final Connection connection;

    public List<MenuItem> getMenuItems() {
        String query = "SELECT id, eatery_id, name, price, status FROM MenuItem WHERE is_deleted = FALSE";
        List<MenuItem> menuItems = new ArrayList<>();

        try (
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                mapMenuItem(resultSet).ifPresent(menuItems::add);
            }
            return menuItems;
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Optional<MenuItem> getMenuItem(Id<MenuItem, UUID> id) {
        String query = "SELECT id, eatery_id, name, price, status FROM MenuItem WHERE id = ? AND is_deleted = FALSE";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? mapMenuItem(resultSet)
                        : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(MenuItem menuItem) {
        String query = """
                INSERT INTO MenuItem (id, eatery_id, name, price, status, is_deleted)
                VALUES (?, ?, ?, ?, ?, FALSE)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    name = VALUES(name),
                    price = VALUES(price),
                    status = VALUES(status)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, menuItem.getId().getValue().toString());
            statement.setString(2, menuItem.getEateryId().getValue().toString());
            statement.setString(3, menuItem.getName().getValue());
            statement.setLong(4, menuItem.getPrice().getCentavos());
            statement.setString(5, menuItem.isAvailable()
                    ? MenuItem.Status.AVAILABLE.name()
                    : MenuItem.Status.UNAVAILABLE.name());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<MenuItem, UUID> id) {
        String query = "UPDATE MenuItem SET is_deleted = TRUE WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Id<MenuItem, UUID> id) {
        String query = "SELECT 1 FROM MenuItem WHERE id = ? AND is_deleted = FALSE";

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

    private Optional<MenuItem> mapMenuItem(ResultSet resultSet) throws SQLException {
        Id<MenuItem, UUID> menuItemId = new Id<>(UUID.fromString(resultSet.getString("id")));
        Id<Eatery, UUID> eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));

        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
        Result<Price, ?> priceResult = Price.ofCentavos(resultSet.getLong("price"));
        if (nameResult.isFailure() || priceResult.isFailure()) {
            return Optional.empty();
        }

        MenuItem.Status status = MenuItem.Status.valueOf(resultSet.getString("status"));

        return Optional.of(
                new MenuItem(
                        menuItemId,
                        eateryId,
                        nameResult.getValue(),
                        priceResult.getValue(),
                        status
                )
        );
    }
}