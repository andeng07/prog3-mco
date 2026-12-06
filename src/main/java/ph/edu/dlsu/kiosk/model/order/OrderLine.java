package ph.edu.dlsu.kiosk.model.order;

import lombok.Value;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;

@Value
public class OrderLine {
    Id<Ingredient, Integer> ingredientId;
    Quantity quantity;
}
