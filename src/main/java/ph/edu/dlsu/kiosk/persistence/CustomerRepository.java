package ph.edu.dlsu.kiosk.persistence;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.customer.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class CustomerRepository {
    private final Connection connection;

    public List<Customer> getCustomers() {
        String query = "SELECT id, name FROM Customer";
        List<Customer> customers = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                mapCustomer(resultSet).ifPresent(customers::add);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return customers;
    }

    public Optional<Customer> getCustomer(Id<Customer, UUID> id) {
        String query = "SELECT id, name FROM Customer WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? mapCustomer(resultSet)
                        : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Customer customer) {
        String query = """
                INSERT INTO Customer (id, name)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE
                    name = VALUES(name)
                """;

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, customer.getId().getValue().toString());
            statement.setString(2, customer.getName().getValue());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Optional<Customer> mapCustomer(ResultSet resultSet) throws SQLException {
        Id<Customer, UUID> id;
        try {
            id = new Id<>(UUID.fromString(resultSet.getString("id")));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        Result<Name, Name.Error> nameResult = Name.of(resultSet.getString("name"));

        if (nameResult.isFailure()) {
            return Optional.empty();
        }

        return Optional.of(new Customer(id, nameResult.getValue()));
    }
}
