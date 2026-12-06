package ph.edu.dlsu.kiosk.model.menu;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Available;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;

import java.util.List;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@Setter
public class MenuItem implements Available {
    private final @NonNull Id<MenuItem, Integer> id;
    private @NonNull Name name;
    private @NonNull Price price;
    private @NonNull List<Id<Ingredient, Integer>> ingredientIds;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private @NonNull Status status;

    public MenuItem(MenuItem other) {
        this(other.id, other.name, other.price, other.ingredientIds, other.status);
    }

    @Override
    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    @Override
    public boolean makeAvailable() {
        if (isAvailable()) return false;

        status = Status.AVAILABLE;
        return true;
    }

    @Override
    public boolean isUnavailable() {
        return status == Status.UNAVAILABLE;
    }

    @Override
    public boolean makeUnavailable() {
        if (isUnavailable()) return false;

        status = Status.UNAVAILABLE;
        return true;
    }

    public enum Status {
        AVAILABLE, UNAVAILABLE
    }
}
