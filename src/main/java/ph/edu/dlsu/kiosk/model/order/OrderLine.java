package ph.edu.dlsu.kiosk.model.order;

import lombok.Value;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.menu.Price;

@Value
public class OrderLine {
    Id<MenuItem, Integer> menuItemId;
    Name menuItemName;
    Price unitPrice;
    Quantity quantity;
}
