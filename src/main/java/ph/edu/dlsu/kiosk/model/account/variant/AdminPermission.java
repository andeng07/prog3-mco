package ph.edu.dlsu.kiosk.model.account.variant;

import ph.edu.dlsu.kiosk.model.account.permission.Permission;

public enum AdminPermission implements Permission {
    // Eateries
    VIEW_EATERIES,
    ADD_EATERY,
    EDIT_EATERY,
    DELETE_EATERY,

    // Staff accounts
    VIEW_STAFF_ACCOUNTS,
    CREATE_STAFF_ACCOUNT,
    EDIT_STAFF_ACCOUNT,
    DELETE_STAFF_ACCOUNT,
    RESET_STAFF_PASSWORD,

    // Sales and reports
    VIEW_SALES,
    VIEW_SALES_REPORTS,
    EXPORT_SALES_REPORTS;

    @Override
    public int getMask() {
        return 1 << ordinal();
    }
}