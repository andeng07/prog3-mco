package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.EateryLocation;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;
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
public class EateryRepository {
    private final Connection connection;

    public Optional<Eatery> getEatery(Id<Eatery, UUID> id) {
        String query = "SELECT id, name, email, contact_number, status FROM Eatery WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return mapRow(resultSet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public List<Eatery> getEateries() {
        String query = "SELECT id, name, email, contact_number, status FROM Eatery ORDER BY name";
        List<Eatery> eateries = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                mapRow(resultSet).ifPresent(eateries::add);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return eateries;
    }

    public boolean save(Eatery eatery) {
        String query = """
                INSERT INTO Eatery (id, name, email, contact_number, status)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name),
                    email = VALUES(email),
                    contact_number = VALUES(contact_number),
                    status = VALUES(status)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, eatery.getId().getValue().toString());
            statement.setString(2, eatery.getName().getValue());
            statement.setString(3, eatery.getEmail().getValue());
            statement.setString(4, eatery.getPhoneNumber().getValue());
            statement.setString(5, eatery.getStatus().name());
            boolean saved = statement.executeUpdate() > 0;
            if (saved) {
                replaceLocationLink(eatery);
            }
            return saved;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Eatery, UUID> id) {
        String query = "DELETE FROM Eatery WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<EateryLocation> getLocations(Id<Eatery, UUID> eateryId) {
        String query = """
                SELECT el.location_id, l.name
                FROM EateryLocation el
                JOIN Location l ON l.id = el.location_id
                WHERE el.eatery_id = ?
                ORDER BY l.name
                """;
        List<EateryLocation> locations = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, eateryId.getValue().toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    try {
                        Id<Location, UUID> locationId = new Id<>(UUID.fromString(resultSet.getString("location_id")));
                        Result<Name, Name.Error> name = Name.of(resultSet.getString("name"));
                        if (name.isSuccess()) {
                            locations.add(new EateryLocation(locationId, name.getValue()));
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return locations;
    }

    public boolean setLocations(Id<Eatery, UUID> eateryId, List<Id<Location, UUID>> locationIds) {
        String delete = "DELETE FROM EateryLocation WHERE eatery_id = ?";
        String insert = "INSERT INTO EateryLocation (eatery_id, location_id) VALUES (?, ?)";
        boolean previousAutoCommit = true;

        try {
            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(delete)) {
                statement.setString(1, eateryId.getValue().toString());
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement(insert)) {
                for (Id<Location, UUID> locationId : locationIds) {
                    statement.setString(1, eateryId.getValue().toString());
                    statement.setString(2, locationId.getValue().toString());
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

    private void replaceLocationLink(Eatery eatery) throws SQLException {
        String eateryId = eatery.getId().getValue().toString();
        EateryLocation location = eatery.getLocation();

        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM EateryLocation WHERE eatery_id = ?")) {
            delete.setString(1, eateryId);
            delete.executeUpdate();
        }

        if (location == null) {
            return;
        }

        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO EateryLocation (eatery_id, location_id) VALUES (?, ?)")) {
            insert.setString(1, eateryId);
            insert.setString(2, location.getLocationId().getValue().toString());
            insert.executeUpdate();
        }
    }

    private Optional<Eatery> mapRow(ResultSet resultSet) throws SQLException {
        UUID rawId;
        try {
            rawId = UUID.fromString(resultSet.getString("id"));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        Id<Eatery, UUID> eateryId = new Id<>(rawId);
        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));
        Result<Email, Email.Error> emailResult = Email.of(resultSet.getString("email"));
        Result<PhoneNumber, PhoneNumber.Error> numberResult =
                PhoneNumber.of(resultSet.getString("contact_number"));

        if (nameResult.isFailure() || emailResult.isFailure() || numberResult.isFailure()) {
            return Optional.empty();
        }

        Eatery.Status status;
        try {
            status = Eatery.Status.valueOf(resultSet.getString("status"));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }

        EateryLocation location = resolvePrimaryLocation(eateryId);

        return Optional.of(new Eatery(
                eateryId,
                nameResult.getValue(),
                emailResult.getValue(),
                status,
                numberResult.getValue(),
                location
        ));
    }

    private EateryLocation resolvePrimaryLocation(Id<Eatery, UUID> eateryId) {
        List<EateryLocation> locations = getLocations(eateryId);
        if (!locations.isEmpty()) {
            return locations.getFirst();
        }

        // Fallback to keep model invariant satisfied when no location link exists yet.
        return new EateryLocation(
                new Id<>(new UUID(0L, 0L)),
                Name.of("Unassigned").getValue()
        );
    }
}
