package ph.edu.dlsu.kiosk.model.account.variant;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.common.Copyable;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.util.UUID;

public class EateryAccount extends Account implements Copyable<EateryAccount> {
    @Getter
    private final @NonNull Id<Eatery, UUID> eateryId;

    @Getter
    @Setter
    private @NonNull PermissionSet<EateryPermission> permissions;

    public EateryAccount(
            @NonNull Id<Account, UUID> id,
            @NonNull Id<Eatery, UUID> eateryId,
            @NonNull AccountName name,
            @NonNull Email email,
            @NonNull Password password,
            @NonNull PermissionSet<EateryPermission> permissions
    ) {
        super(id, name, email, password);
        this.eateryId = eateryId;
        this.permissions = permissions;
    }

    public EateryAccount(@NonNull EateryAccount other) {
        this(other.getId(), other.getEateryId(), other.getName(), other.getEmail(), other.getPassword(), other.getPermissions());
    }

    @Override
    public @NonNull EateryAccount copy() {
        return new EateryAccount(this);
    }
}
