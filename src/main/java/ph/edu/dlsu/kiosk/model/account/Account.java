package ph.edu.dlsu.kiosk.model.account;

import lombok.*;
import ph.edu.dlsu.kiosk.model.account.permission.Permission;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.common.Id;

@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter
@Setter
public class Account<T extends Enum<T> & Permission> {
    @EqualsAndHashCode.Include
    @Setter(value = AccessLevel.NONE)
    private final Id<Account<T>, Integer> id;
    private @NonNull AccountName name;
    private @NonNull Email email;
    private @NonNull Password password;
    private @NonNull PermissionSet<T> permissions;

    public Account(Account<T> other) {
        this.id = other.id;
        this.name = other.name;
        this.email = other.email;
        this.password = other.password;
        this.permissions = other.permissions;
    }
}
