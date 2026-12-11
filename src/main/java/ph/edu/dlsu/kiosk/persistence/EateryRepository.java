package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;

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
        String query = "SELECT id, name, email, contact_number, status, location FROM Eatery WHERE id = ?";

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
        String query = "SELECT id, name, email, contact_number, status, location FROM Eatery";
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
                INSERT INTO Eatery (id, name, email, contact_number, status, location)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name),
                    email = VALUES(email),
                    contact_number = VALUES(contact_number),
                    status = VALUES(status),
                    location = VALUES(location)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, eatery.getId().getValue().toString());
            statement.setString(2, eatery.getName().getValue());
            statement.setString(3, eatery.getEmail().getValue());
            statement.setString(4, eatery.getPhoneNumber().getValue());
            statement.setString(5, eatery.getStatus().name());
            statement.setString(6, eatery.getLocation().getValue());

            return statement.executeUpdate() > 0;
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
        Result<Name, Name.Error> locationResult = Name.of(resultSet.getString("location"));

        if (nameResult.isFailure() || emailResult.isFailure()
                || numberResult.isFailure() || locationResult.isFailure()) {
            return Optional.empty();
        }

        Eatery.Status status;
        try {
            status = Eatery.Status.valueOf(resultSet.getString("status"));
        } catch (IllegalArgumentException | NullPointerException e) {
            return Optional.empty();
        }

        return Optional.of(
                new Eatery(
                        eateryId,
                        nameResult.getValue(),
                        emailResult.getValue(),
                        status,
                        numberResult.getValue(),
                        locationResult.getValue()
                )
        );
    }
}