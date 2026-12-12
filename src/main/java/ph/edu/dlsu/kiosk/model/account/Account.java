package ph.edu.dlsu.kiosk.model.account;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;

import java.util.UUID;

@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter @Setter
public abstract class Account {
    @EqualsAndHashCode.Include
    private final @NonNull Id<Account, UUID> id;
    private @NonNull AccountName name;
    private @NonNull Email email;
    private @NonNull Password password;
}
