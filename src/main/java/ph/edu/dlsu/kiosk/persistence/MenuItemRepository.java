package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.Category;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class MenuItemRepository {
    private static final String COLUMNS =
            "id, eatery_id, name, description, category, price, discount_percent, status";

    private final Connection connection;

    public List<MenuItem> getMenuItems() {
        return queryMenuItems(
                "SELECT " + COLUMNS + " FROM MenuItem WHERE is_deleted = FALSE ORDER BY name",
                null
        );
    }

    public List<MenuItem> getMenuItems(Id<Eatery, UUID> eateryId) {
        return queryMenuItems(
                "SELECT " + COLUMNS + " FROM MenuItem WHERE is_deleted = FALSE AND eatery_id = ? ORDER BY name",
                eateryId.getValue().toString()
        );
    }

    public Optional<MenuItem> getMenuItem(Id<MenuItem, UUID> id) {
        List<MenuItem> found = queryMenuItems(
                "SELECT " + COLUMNS + " FROM MenuItem WHERE id = ? AND is_deleted = FALSE",
                id.getValue().toString()
        );

        return found.isEmpty() ? Optional.empty() : Optional.of(found.getFirst());
    }

    public boolean save(MenuItem menuItem) {
        String query = """
                INSERT INTO MenuItem (id, eatery_id, name, description, category, price, discount_percent, status, is_deleted)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, FALSE)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    name = VALUES(name),
                    description = VALUES(description),
                    category = VALUES(category),
                    price = VALUES(price),
                    discount_percent = VALUES(discount_percent),
                    status = VALUES(status)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, menuItem.getId().getValue().toString());
            statement.setString(2, menuItem.getEateryId().getValue().toString());
            statement.setString(3, menuItem.getName().getValue());
            statement.setString(4, menuItem.getDescription());
            statement.setString(5, menuItem.getCategory().name());
            statement.setLong(6, menuItem.getPrice().getCentavos());
            statement.setInt(7, menuItem.getDiscountPercent());
            statement.setString(8, menuItem.isAvailable()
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


    public List<Id<Ingredient, UUID>> getIngredientIds(Id<MenuItem, UUID> menuItemId) {
        String query = "SELECT ingredient_id FROM MenuItemIngredient WHERE menu_item_id = ?";
        List<Id<Ingredient, UUID>> ids = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, menuItemId.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    ids.add(new Id<>(UUID.fromString(resultSet.getString("ingredient_id"))));
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
        }

        return ids;
    }

    public boolean setIngredients(Id<MenuItem, UUID> menuItemId, Collection<Id<Ingredient, UUID>> ingredientIds) {
        String delete = "DELETE FROM MenuItemIngredient WHERE menu_item_id = ?";
        String insert = "INSERT INTO MenuItemIngredient (menu_item_id, ingredient_id) VALUES (?, ?)";

        boolean previousAutoCommit = true;

        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(delete)) {
                statement.setString(1, menuItemId.getValue().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                for (Id<Ingredient, UUID> ingredientId : ingredientIds) {
                    statement.setString(1, menuItemId.getValue().toString());
                    statement.setString(2, ingredientId.getValue().toString());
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


    private List<MenuItem> queryMenuItems(String query, String parameter) {
        List<MenuItem> menuItems = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    mapMenuItem(resultSet).ifPresent(menuItems::add);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return menuItems;
    }

    private Optional<MenuItem> mapMenuItem(ResultSet resultSet) throws SQLException {
        Id<MenuItem, UUID> menuItemId;
        Id<Eatery, UUID> eateryId;
        Category category;
        MenuItem.Status status;

        try {
            menuItemId = new Id<>(UUID.fromString(resultSet.getString("id")));
            eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));
            category = Category.valueOf(resultSet.getString("category"));
            status = MenuItem.Status.valueOf(resultSet.getString("status"));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }

        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
        Result<Price, Price.Error> priceResult = Price.ofCentavos(resultSet.getLong("price"));

        if (nameResult.isFailure() || priceResult.isFailure()) {
            return Optional.empty();
        }

        return Optional.of(
                new MenuItem(
                        menuItemId,
                        eateryId,
                        nameResult.getValue(),
                        resultSet.getString("description"),
                        category,
                        priceResult.getValue(),
                        resultSet.getInt("discount_percent"),
                        status
                )
        );
    }
}
