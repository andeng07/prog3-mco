package ph.edu.dlsu.kiosk.model.order;

import lombok.Value;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;

@Value
public class OrderLine {
    Id<MenuItem, Integer> menuItemId;
    Quantity quantity;
}
