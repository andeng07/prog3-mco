package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.location.Location;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class LocationRepository {
    private final Connection connection;

    public List<Location> getLocations() {
        String query = "SELECT id, name FROM Location ORDER BY name";
        List<Location> locations = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                mapLocation(resultSet).ifPresent(locations::add);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locations;
    }

    public Optional<Location> getLocation(Id<Location, UUID> id) {
        String query = "SELECT id, name FROM Location WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapLocation(resultSet) : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<Location> getLocation(Name name) {
        String query = "SELECT id, name FROM Location WHERE name = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, name.getValue());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapLocation(resultSet) : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Location location) {
        String query = """
                INSERT INTO Location (id, name)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, location.getId().getValue().toString());
            statement.setString(2, location.getName().getValue());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Location, UUID> id) {
        String query = "DELETE FROM Location WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Optional<Location> mapLocation(ResultSet resultSet) throws SQLException {
        try {
            Id<Location, UUID> id = new Id<>(UUID.fromString(resultSet.getString("id")));
            Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
            if (nameResult.isFailure()) {
                return Optional.empty();
            }
            return Optional.of(new Location(id, nameResult.getValue()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
