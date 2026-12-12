package ph.edu.dlsu.kiosk.model.order;

import ph.edu.dlsu.kiosk.model.menu.Price;

public class DeliveryFulfillment implements Fulfillment {
    private static final Price FEE = Price.ofPeso(30).getValue();

    @Override
    public Price getFulfillmentFee() {
        return FEE;
    }
}
