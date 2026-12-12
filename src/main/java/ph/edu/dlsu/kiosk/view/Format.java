package ph.edu.dlsu.kiosk.view;

import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.menu.Price;
import ph.edu.dlsu.kiosk.model.order.DeliveryFulfillment;
import ph.edu.dlsu.kiosk.model.order.Fulfillment;
import ph.edu.dlsu.kiosk.model.order.OrderStage;

import java.util.UUID;

public final class Format {
    private Format() {
    }

    public static String shortId(Id<?, UUID> id) {
        return id.getValue().toString().substring(0, 8).toUpperCase();
    }

    public static String peso(long centavos) {
        return String.format("₱%.2f", centavos / 100.0);
    }

    public static String peso(Price price) {
        return peso(price.getCentavos());
    }

    public static String fulfillment(Fulfillment fulfillment) {
        return fulfillment instanceof DeliveryFulfillment ? "Delivery" : "Pickup";
    }

    public static String stage(OrderStage stage) {
        String name = stage.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}
