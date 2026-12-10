package ph.edu.dlsu.kiosk.persistence;

import lombok.NonNull;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Copyable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import java.sql.Connection; //Makes the connection to the database
import java.sql.DriverManager; //uyses the getconnection function to pick specifically which connection
import java.sql.SQLException; //mandatory exception because java
import java.sql.Statement; //where the queries and commands come from
import java.sql.ResultSet; //returns the rows

public class AccountRepository {

    private Connection connection;

    public AccountRepository(Connection connection){
        this.connection = connection;
    }

    private final List<Account> accounts = new ArrayList<>();

    {
        accounts.add(
                new AdminAccount(
                        new Id<>(1),
                        AccountName.of("Andrei John", null, "Sumilang").getValue(),
                        Email.of("andrei_sumilang@dlsu.edu.ph").getValue(),
                        Password.ofRaw("09273380601").getValue(),
                        PermissionSet.empty()
                )
        );
    }

    public List<Account> getAccounts() {
        return accounts.stream().map(Copyable.class::cast).map(Copyable::copy).map(Account.class::cast).toList();
    }

    public Optional<Account> getAccount(Email email) {
        return accounts.stream()
                .filter(it -> it.getEmail().equals(email))
                .findFirst();
    }

    public <T extends Account & Copyable<T>> Optional<@NonNull T> getAccount(
            Class<T> typeClass,
            Id<T, Integer> accountId
    ) {
        return accounts.stream()
                .filter(it -> it.getClass().equals(typeClass))
                .filter(it -> it.getId().equals(accountId))
                .map(typeClass::cast)
                .map(Copyable::copy)
                .findFirst();
    }

    public boolean save(Account account) {
        IntStream.range(0, accounts.size())
                .filter(it -> accounts.get(it).getId().equals(account.getId()))
                .findFirst()
                .ifPresentOrElse(it -> accounts.set(it, account), () -> accounts.add(account));

        return true;
    }

    public boolean delete(Id<Account, Integer> id) {
        return accounts.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(Account account) {
        return exists(account.getId());
    }

    public boolean exists(Id<Account, Integer> id) {
        return accounts.stream()
                .anyMatch(account -> account.getId().equals(id));
    }









}
