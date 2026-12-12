package ph.edu.dlsu.kiosk.model.customer;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;

import java.util.UUID;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
public class Customer {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Customer, UUID> id;

    private final @NonNull Name name;
}
