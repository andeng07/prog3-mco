package ph.edu.dlsu.kiosk.model.location;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;

import java.util.UUID;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter @Setter
public class Location {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Location, UUID> id;
    private @NonNull Name name;
}
