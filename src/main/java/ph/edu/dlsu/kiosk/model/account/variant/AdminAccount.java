package ph.edu.dlsu.kiosk.model.account.variant;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Email;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Copyable;

public class AdminAccount extends Account implements Copyable<AdminAccount> {
    @Getter
    @Setter
    private @NonNull PermissionSet<AdminPermission> permissions;

    public AdminAccount(Id<Account, Integer> id, @NonNull AccountName name, @NonNull Email email, @NonNull Password password) {
        super(id, name, email, password);
    }

    public AdminAccount(AdminAccount other) {
        super(other.getId(), other.getName(), other.getEmail(), other.getPassword());
        this.permissions = getPermissions();
    }

    @Override
    public AdminAccount copy() {
        return null;
    }
}
