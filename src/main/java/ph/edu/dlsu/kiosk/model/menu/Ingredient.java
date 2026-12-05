package ph.edu.dlsu.kiosk.model.menu;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
@Setter
public class Ingredient {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Ingredient, Integer> ingredientId;

    private final @NonNull Id<Eatery, Integer> eateryId;
    private @NonNull Name name;
    private @NonNull Price price;
}
