package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class IngredientRepository {
    private final Connection connection;

    public List<Ingredient> getIngredients() {
        return queryIngredients("SELECT id, eatery_id, name, status FROM Ingredient ORDER BY name", null);
    }

    public List<Ingredient> getIngredients(Id<Eatery, UUID> eateryId) {
        return queryIngredients(
                "SELECT id, eatery_id, name, status FROM Ingredient WHERE eatery_id = ? ORDER BY name",
                eateryId.getValue().toString()
        );
    }

    public Optional<Ingredient> getIngredient(Id<Ingredient, UUID> id) {
        String query = "SELECT id, eatery_id, name, status FROM Ingredient WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? mapIngredient(resultSet)
                        : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Ingredient ingredient) {
        String upsert = """
                INSERT INTO Ingredient (id, eatery_id, name, status)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    name = VALUES(name),
                    status = VALUES(status)
                """;
        String sync = """
                UPDATE MenuItem m
                SET m.status = IF(EXISTS (
                        SELECT 1
                        FROM MenuItemIngredient x
                        JOIN Ingredient i ON i.id = x.ingredient_id
                        WHERE x.menu_item_id = m.id AND i.status = 'UNAVAILABLE'
                    ), 'UNAVAILABLE', 'AVAILABLE')
                WHERE m.id IN (
                    SELECT menu_item_id FROM MenuItemIngredient WHERE ingredient_id = ?
                )
                """;

        boolean previousAutoCommit = true;

        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(upsert)) {
                statement.setString(1, ingredient.getId().getValue().toString());
                statement.setString(2, ingredient.getEateryId().getValue().toString());
                statement.setString(3, ingredient.getName().getValue());
                statement.setString(4, ingredient.isAvailable()
                        ? Ingredient.Status.AVAILABLE.name()
                        : Ingredient.Status.UNAVAILABLE.name());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(sync)) {
                statement.setString(1, ingredient.getId().getValue().toString());
                statement.executeUpdate();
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

    public boolean delete(Id<Ingredient, UUID> id) {
        String query = "DELETE FROM Ingredient WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Id<Ingredient, UUID> id) {
        String query = "SELECT 1 FROM Ingredient WHERE id = ?";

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

    private List<Ingredient> queryIngredients(String query, String parameter) {
        List<Ingredient> ingredients = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    mapIngredient(resultSet).ifPresent(ingredients::add);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ingredients;
    }

    private Optional<Ingredient> mapIngredient(ResultSet resultSet) throws SQLException {
        Id<Ingredient, UUID> ingredientId;
        Id<Eatery, UUID> eateryId;
        Ingredient.Status status;

        try {
            ingredientId = new Id<>(UUID.fromString(resultSet.getString("id")));
            eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));
            status = Ingredient.Status.valueOf(resultSet.getString("status"));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }

        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));

        if (nameResult.isFailure()) {
            return Optional.empty();
        }

        return Optional.of(new Ingredient(ingredientId, eateryId, nameResult.getValue(), status));
    }
}
