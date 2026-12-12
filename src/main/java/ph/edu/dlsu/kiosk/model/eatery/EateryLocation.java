package ph.edu.dlsu.kiosk.model.eatery;

import lombok.NonNull;
import lombok.Value;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.location.Location;
import ph.edu.dlsu.kiosk.model.common.Name;

import java.util.UUID;

@Value
public class EateryLocation {
    @NonNull Id<Location, UUID> locationId;
    @NonNull Name details;
}
