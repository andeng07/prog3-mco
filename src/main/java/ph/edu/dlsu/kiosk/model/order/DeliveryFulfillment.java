package ph.edu.dlsu.kiosk.model.order;

import ph.edu.dlsu.kiosk.model.menu.Price;

public class DeliveryFulfillment implements Fulfillment {
    @Override
    public Price getFulfillmentFee() {
        return Price.ZERO;
    }
}
