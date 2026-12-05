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

public class EateryAccount extends Account {
    @Getter
    @Setter
    private @NonNull PermissionSet<EateryPermission> permissions;

    public EateryAccount(Id<Account, Integer> id, @NonNull AccountName name, @NonNull Email email, @NonNull Password password) {
        super(id, name, email, password);
    }

    public EateryAccount(EateryAccount other) {
        super(other.getId(), other.getName(), other.getEmail(), other.getPassword());
        this.permissions = other.getPermissions();
    }
}
