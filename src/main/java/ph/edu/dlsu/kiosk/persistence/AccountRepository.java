package ph.edu.dlsu.kiosk.persistence;

import lombok.Getter;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.permission.Permission;
import ph.edu.dlsu.kiosk.model.common.Id;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class AccountRepository {
    @Getter
    private final List<Account<?>> accounts = new ArrayList<>();

    public <T extends Enum<T> & Permission> Optional<Account<?>> getAccount(
            Id<Account<T>, Integer> accountId
    ) {
        return accounts.stream()
                .filter(it -> it.getId().equals(accountId))
                .<Account<?>>map(Account::new)
                .findFirst();
    }

    public boolean save(Account<?> account) {
        IntStream.range(0, accounts.size())
                .filter(it -> accounts.get(it).getId().equals(account.getId()))
                .findFirst()
                .ifPresentOrElse(it -> accounts.set(it, account), () -> accounts.add(account));

        return true;
    }

    public boolean delete(Id<Account<?>, Integer> id) {
        return accounts.removeIf(it -> it.getId().equals(id));
    }

    public <T extends Enum<T> & Permission> boolean exists(Account<T> account) {
        return exists(account.getId());
    }

    public <T extends Enum<T> & Permission> boolean exists(Id<Account<T>, Integer> id) {
        return accounts.stream()
                .anyMatch(account -> account.getId().equals(id));
    }
}
