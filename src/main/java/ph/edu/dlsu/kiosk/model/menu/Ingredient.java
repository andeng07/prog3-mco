package ph.edu.dlsu.kiosk.model.menu;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Available;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.util.UUID;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@Setter
public class Ingredient implements Available {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Ingredient, UUID> id;

    private final @NonNull Id<Eatery, UUID> eateryId;
    private @NonNull Name name;
    @Getter(AccessLevel.NONE) @Setter(AccessLevel.NONE)
    private Status status;

    public Ingredient(Ingredient other) {
        this(other.id, other.eateryId, other.name, other.status);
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
