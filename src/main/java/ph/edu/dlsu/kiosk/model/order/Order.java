package ph.edu.dlsu.kiosk.model.order;

import lombok.*;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.customer.Customer;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.menu.Price;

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
    private final @NonNull Id<Order, UUID> id;

    private final @NonNull Id<Eatery, UUID> eateryId;
    private final @NonNull Id<Customer, UUID> customerId;
    private final @NonNull Fulfillment fulfillment;
    @Getter(AccessLevel.NONE)
    private final @NonNull List<OrderLine> orderLines;
    @Getter(AccessLevel.NONE)
    private final @NonNull List<OrderEvent> history;

    public Order(Order other) {
        this(other.getId(), other.getEateryId(), other.getCustomerId(), other.getFulfillment(), other.getOrderLines(), other.getHistory());
    }

    public Price getTotalPrice() {
        return Price.ofCentavos(
                orderLines.stream()
                        .mapToLong(it -> it.getUnitPrice().getCentavos() * it.getQuantity().getValue())
                        .sum() + fulfillment.getFulfillmentFee().getCentavos()
        ).getValue();
    }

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

    public @NonNull List<OrderLine> getOrderLines() {
        return List.copyOf(orderLines);
    }

    public @NonNull List<OrderEvent> getHistory() {
        return new ArrayList<>(history);
    }

    public Instant getCreatedAt() {
        return history.getFirst().getOccurredAt();
    }

    public Optional<Instant> getCompletedAt() {
        return history.stream()
                .filter(it -> it.getStage() == OrderStage.COMPLETED)
                .map(OrderEvent::getOccurredAt)
                .findFirst();
    }

    public boolean isActive() {
        return switch (getCurrentStage()) {
            case PENDING, CONFIRMED, PREPARING, READY -> true;
            case COMPLETED, REJECTED, CANCELLED -> false;
        };
    }

    public Set<OrderStage> getAvailableTransitions() {
        return Set.copyOf(
                TRANSITIONS.getOrDefault(getCurrentStage(), Set.of())
        );
    }
}