package ph.edu.dlsu.kiosk.model.account.variant;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Copyable;

public class AdminAccount extends Account implements Copyable<AdminAccount> {
    @Getter
    @Setter
    private @NonNull PermissionSet<AdminPermission> permissions;

    public AdminAccount(
            @NonNull Id<Account, Integer> id,
            @NonNull AccountName name,
            @NonNull Email email,
            @NonNull Password password,
            @NonNull PermissionSet<AdminPermission> permissions
    ) {
        super(id, name, email, password);
        this.permissions = permissions;
    }

    public AdminAccount(@NonNull AdminAccount other) {
        super(other.getId(), other.getName(), other.getEmail(), other.getPassword());
        this.permissions = getPermissions();
    }

    @Override
    public @NonNull AdminAccount copy() {
        return new AdminAccount(this);
    }
}
