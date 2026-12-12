package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.category.Category;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class CategoryRepository {
    private final Connection connection;

    public List<Category> getCategories() {
        return queryCategories("SELECT id, eatery_id, name FROM Category ORDER BY name", null);
    }

    public List<Category> getCategories(Id<Eatery, UUID> eateryId) {
        return queryCategories(
                "SELECT id, eatery_id, name FROM Category WHERE eatery_id = ? ORDER BY name",
                eateryId.getValue().toString()
        );
    }

    public Optional<Category> getCategory(Id<Category, UUID> id) {
        String query = "SELECT id, eatery_id, name FROM Category WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapCategory(resultSet) : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<Category> getCategory(Id<Eatery, UUID> eateryId, Name name) {
        String query = "SELECT id, eatery_id, name FROM Category WHERE eatery_id = ? AND name = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, eateryId.getValue().toString());
            statement.setString(2, name.getValue());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapCategory(resultSet) : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Category category) {
        String query = """
                INSERT INTO Category (id, eatery_id, name)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    name = VALUES(name)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, category.getId().getValue().toString());
            statement.setString(2, category.getEateryId().getValue().toString());
            statement.setString(3, category.getName().getValue());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Category, UUID> id) {
        String query = "DELETE FROM Category WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private List<Category> queryCategories(String query, String parameter) {
        List<Category> categories = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    mapCategory(resultSet).ifPresent(categories::add);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    private Optional<Category> mapCategory(ResultSet resultSet) throws SQLException {
        try {
            Id<Category, UUID> id = new Id<>(UUID.fromString(resultSet.getString("id")));
            Id<Eatery, UUID> eateryId = new Id<>(UUID.fromString(resultSet.getString("eatery_id")));
            Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
            if (nameResult.isFailure()) {
                return Optional.empty();
            }
            return Optional.of(new Category(id, eateryId, nameResult.getValue()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
