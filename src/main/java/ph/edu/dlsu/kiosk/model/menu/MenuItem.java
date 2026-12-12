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
public class MenuItem implements Available {
    @EqualsAndHashCode.Include
    private final @NonNull Id<MenuItem, UUID> id;

    private final @NonNull Id<Eatery, UUID> eateryId;
    private @NonNull Name name;
    private String description;
    private @NonNull Category category;
    private @NonNull Price price;
    private int discountPercent;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private @NonNull Status status;

    public MenuItem(MenuItem other) {
        this(other.id, other.eateryId, other.name, other.description, other.category,
                other.price, other.discountPercent, other.status);
    }

    public void setDiscountPercent(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        this.discountPercent = discountPercent;
    }

    public boolean hasDiscount() {
        return discountPercent > 0;
    }

    public Price getDiscountedPrice() {
        long discounted = Math.round(price.getCentavos() * (100 - discountPercent) / 100.0);
        return Price.ofCentavos(discounted).getValue();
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
