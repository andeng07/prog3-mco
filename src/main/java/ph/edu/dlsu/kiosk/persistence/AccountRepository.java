package ph.edu.dlsu.kiosk.persistence;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.account.variant.AdminPermission;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.account.variant.EateryPermission;
import ph.edu.dlsu.kiosk.model.common.Copyable;
import ph.edu.dlsu.kiosk.model.common.Email;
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
public class AccountRepository {
    private final Connection connection;

    public List<Account> getAccounts() {
        String query = "SELECT * FROM Account";
        List<Account> accounts = new ArrayList<>();

        try (
                PreparedStatement statement = connection.prepareStatement(query);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                mapAccount(resultSet).ifPresent(accounts::add);
            }

            return accounts;
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Optional<Account> getAccount(Email email) {
        String query = "SELECT * FROM Account WHERE email = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email.getValue());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? mapAccount(resultSet)
                        : Optional.empty();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public <T extends Account & Copyable<T>> Optional<@NonNull T> getAccount(
            Class<T> typeClass,
            Id<T, UUID> accountId
    ) {
        String query = "SELECT * FROM Account WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, accountId.getValue().toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return mapAccount(resultSet)
                        .filter(typeClass::isInstance)
                        .map(typeClass::cast)
                        .map(Copyable::copy);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public boolean save(Account account) {
        String query = """
                INSERT INTO Account (
                    id,
                    eatery_id,
                    first_name,
                    middle_name,
                    last_name,
                    email,
                    password,
                    permission
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    eatery_id = VALUES(eatery_id),
                    first_name = VALUES(first_name),
                    middle_name = VALUES(middle_name),
                    last_name = VALUES(last_name),
                    email = VALUES(email),
                    password = VALUES(password),
                    permission = VALUES(permission)
                """;

        String middleName = account.getName().getMiddleName() == null
                ? null
                : account.getName().getMiddleName().getValue();

        UUID eateryId = account instanceof EateryAccount eateryAccount
                ? eateryAccount.getEateryId().getValue()
                : null;

        int permissionMask = switch (account) {
            case AdminAccount admin -> admin.getPermissions().getMask();
            case EateryAccount eatery -> eatery.getPermissions().getMask();
            default -> 0;
        };

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, account.getId().getValue().toString());
            statement.setString(2, eateryId != null ? eateryId.toString() : null);
            statement.setString(3, account.getName().getFirstName().getValue());
            statement.setString(4, middleName);
            statement.setString(5, account.getName().getLastName().getValue());
            statement.setString(6, account.getEmail().getValue());
            statement.setString(7, account.getPassword().getValue());
            statement.setInt(8, permissionMask);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Id<Account, UUID> id) {
        String query = "DELETE FROM Account WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, id.getValue().toString());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean exists(Id<Account, UUID> id) {
        String query = "SELECT 1 FROM Account WHERE id = ?";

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

    private Optional<Account> mapAccount(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString("id");
        String eateryIdStr = resultSet.getString("eatery_id");
        String firstName = resultSet.getString("first_name");
        String middleName = resultSet.getString("middle_name");
        String lastName = resultSet.getString("last_name");
        String email = resultSet.getString("email");
        String password = resultSet.getString("password");
        int permissionMask = resultSet.getInt("permission");

        Result<AccountName, Name.Error> nameResult =
                AccountName.of(firstName, middleName, lastName);

        Result<Email, Email.Error> emailResult = Email.of(email);

        if (nameResult.isFailure() || emailResult.isFailure()) {
            return Optional.empty();
        }

        Id<Account, UUID> accountId = new Id<>(UUID.fromString(id));
        Optional<Id<Eatery, UUID>> eateryId = eateryIdStr != null
                ? Optional.of(new Id<>(UUID.fromString(eateryIdStr)))
                : Optional.empty();
        AccountName accountName = nameResult.getValue();
        Email accountEmail = emailResult.getValue();
        Password accountPassword = Password.ofHashed(password);

        if (eateryId.isEmpty()) {
            return Optional.of(new AdminAccount(
                    accountId,
                    accountName,
                    accountEmail,
                    accountPassword,
                    new PermissionSet<AdminPermission>(permissionMask)
            ));
        } else {
            return Optional.of(
                    new EateryAccount(
                            accountId,
                            eateryId.get(),
                            accountName,
                            accountEmail,
                            accountPassword,
                            new PermissionSet<EateryPermission>(permissionMask)
                    )
            );
        }
    }
}