package ph.edu.dlsu.kiosk.model.category;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.util.UUID;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@Setter
public class Category {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Category, UUID> id;

    private final @NonNull Id<Eatery, UUID> eateryId;
    private @NonNull Name name;
}
