package ph.edu.dlsu.kiosk.model.order;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;

import java.time.Instant;
import java.util.*;

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@AllArgsConstructor
@Getter
public class Order {
    private static final Map<OrderStage, Set<OrderStage>> TRANSITIONS = Map.of(
            OrderStage.PENDING, Set.of(
                    OrderStage.CONFIRMED,
                    OrderStage.REJECTED,
                    OrderStage.CANCELLED
            ),
            OrderStage.CONFIRMED, Set.of(
                    OrderStage.PREPARING,
                    OrderStage.CANCELLED
            ),
            OrderStage.PREPARING, Set.of(
                    OrderStage.READY,
                    OrderStage.CANCELLED
            ),
            OrderStage.READY, Set.of(
                    OrderStage.COMPLETED
            )
    );

    @EqualsAndHashCode.Include
    private final @NonNull Id<Order, Integer> id;

    private final @NonNull Fulfillment fulfillment;
    private final @NonNull List<OrderLine> orderLines;
    private final @NonNull List<OrderEvent> history;

    public OrderStage getCurrentStage() {
        return history.getLast().getStage();
    }

    public boolean transitionTo(OrderStage nextStage) {
        if (nextStage == null) return false;

        OrderStage currentStage = getCurrentStage();

        if (!TRANSITIONS.getOrDefault(currentStage, Set.of()).contains(nextStage)) {
            return false;
        }

        history.add(new OrderEvent(nextStage, Instant.now()));
        return true;
    }
}