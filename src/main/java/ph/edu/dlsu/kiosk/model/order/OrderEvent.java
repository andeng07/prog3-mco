package ph.edu.dlsu.kiosk.model.order;

import lombok.Value;

import java.time.Instant;

@Value
public class OrderEvent {
    OrderStage stage;
    Instant occurredAt;
}
