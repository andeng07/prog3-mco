package ph.edu.dlsu.kiosk.model.common;

import lombok.NonNull;

public interface Copyable<T> {
    @NonNull T copy();
}
