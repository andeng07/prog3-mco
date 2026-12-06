package ph.edu.dlsu.kiosk.model.account.variant;

import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.model.account.permission.Permission;

@RequiredArgsConstructor
public enum EateryPermission implements Permission {
    MANAGE_ORDERS,
    MANAGE_ACCOUNTS;

    @Override
    public int getMask() {
        return 1 << ordinal();
    }
}
