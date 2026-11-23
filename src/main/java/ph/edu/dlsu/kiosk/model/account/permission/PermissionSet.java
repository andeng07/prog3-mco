package ph.edu.dlsu.kiosk.model.account.permission;

import lombok.Value;;

@Value
public class PermissionSet<T extends Enum<T> & Permission> {
    int mask;

    public PermissionSet<T> addPermission(T permission) {
        return new PermissionSet<>(mask | permission.getMask());
    }

    public PermissionSet<T> removePermission(T permission) {
        return new PermissionSet<>(mask & ~permission.getMask());
    }

    public boolean hasPermission(T permission) {
        return (mask & permission.getMask()) == permission.getMask();
    }

    public boolean hasAnyPermission(PermissionSet<T> other) {
        return (mask & other.mask) != 0;
    }

    public boolean hasAllPermissions(PermissionSet<T> other) {
        return (mask & other.mask) == other.mask;
    }

    public static <T extends Enum<T> & Permission> PermissionSet<T> empty() {
        return new PermissionSet<>(0);
    }

    public static <T extends Enum<T> & Permission> PermissionSet<T> of(T... permissions) {
        int mask = 0;

        for (T permission : permissions) {
            mask |= permission.getMask();
        }

        return new PermissionSet<>(mask);
    }
}