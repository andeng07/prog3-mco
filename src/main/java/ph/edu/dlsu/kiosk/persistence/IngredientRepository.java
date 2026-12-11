package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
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
public class IngredientRepository {
    private final Connection connection;

    public List<Ingredient> getIngredients() {
        String query = "SELECT * FROM ingredient";
        List<Ingredient> ingredients = new ArrayList<>();

        try (
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                mapIngredient(resultSet).ifPresent(ingredients::add);
            }
            return ingredients;
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Optional<Ingredient> getIngredient(Id<Ingredient, UUID> id) {
        String query = "SELECT * FROM ingredient WHERE id = ?";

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
        // Confirm exact column names (e.g. eatery_id, price, status) with your DDL
        String query = """
                INSERT INTO ingredient (id, eatery_id, name, price, status)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    name = VALUES(name),
                    status = VALUES(status)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, ingredient.getId().getValue().toString());
            statement.setString(2, ingredient.getEateryId().getValue().toString());
            statement.setString(3, ingredient.getName().getValue());
            // Replace with Price's numeric/decimal getter and SQL setter for your schema
            statement.setString(4, ingredient.isAvailable()
                    ? Ingredient.Status.AVAILABLE.name()
                    : Ingredient.Status.UNAVAILABLE.name());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Ingredient, UUID> id) {
        String query = "DELETE FROM ingredient WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Id<Ingredient, UUID> id) {
        String query = "SELECT 1 FROM ingredient WHERE id = ?";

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

    private Optional<Ingredient> mapIngredient(ResultSet resultSet) throws SQLException {
        Id<Ingredient, UUID> ingredientId = new Id<>(UUID.fromString(resultSet.getString("id")));
        Id<Eatery, UUID> eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));

        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
        if (nameResult.isFailure()) {
            return Optional.empty();
        }

        Ingredient.Status status = Ingredient.Status.valueOf(resultSet.getString("status"));

        return Optional.of(
                new Ingredient(
                        ingredientId,
                        eateryId,
                        nameResult.getValue(),
                        status
                )
        );
    }
}