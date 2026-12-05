package ph.edu.dlsu.kiosk.model.menu;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;

import java.util.List;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@Setter
public class MenuItem {
    private final @NonNull Id<MenuItem, Integer> id;
    private @NonNull Name name;
    private @NonNull Price price;
    private @NonNull List<Id<Ingredient, Integer>> ingredients;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private @NonNull Status status;

    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    public boolean makeAvailable() {
        if (isAvailable()) return false;

        status = Status.AVAILABLE;
        return true;
    }

    public boolean isUnavailable() {
        return status == Status.UNAVAILABLE;
    }

    public boolean makeUnavailable() {
        if (isUnavailable()) return false;

        status = Status.UNAVAILABLE;
        return true;
    }

    public enum Status {
        AVAILABLE, UNAVAILABLE
    }
}
