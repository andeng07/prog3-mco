package ph.edu.dlsu.kiosk.model.eatery;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor()
@Getter
@Setter
public class Eatery {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Eatery, Integer> id;
    private @NonNull Name name;
    private @NonNull Email email;
    @Setter(AccessLevel.NONE)
    private @NonNull Status status;
    private @NonNull PhoneNumber phoneNumber;
    private @NonNull Name location;

    public boolean open() {
        boolean isOpen = status == Status.OPEN;

        if (isOpen) return false;

        status = Status.OPEN;
        return true;
    }

    public boolean close() {
        boolean isClosed = status == Status.OPEN;

        if (isClosed) return false;

        status = Status.OPEN;
        return true;
    }

    public enum Status {
        OPEN, CLOSED
    }
}
