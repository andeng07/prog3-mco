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
    @Getter(AccessLevel.NONE) @Setter(AccessLevel.NONE)
    private @NonNull Status status;
    private @NonNull PhoneNumber phoneNumber;
    private @NonNull Name location;

    public Eatery(Eatery other) {
        this(other.id, other.name, other.email, other.status, other.phoneNumber, other.location);
    }

    public boolean isOpen() {
        return status == Status.OPEN;
    }

    public boolean open() {
        if (isOpen()) return false;

        status = Status.OPEN;
        return true;
    }

    public boolean isClosed() {
        return status == Status.CLOSED;
    }

    public boolean close() {
        if (isClosed()) return false;

        status = Status.CLOSED;
        return true;
    }

    public enum Status {
        OPEN, CLOSED
    }
}
