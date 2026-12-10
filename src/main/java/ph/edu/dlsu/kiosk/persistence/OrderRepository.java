package ph.edu.dlsu.kiosk.persistence;

import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.order.Order;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class OrderRepository {

    private Connection connection;

    public OrderRepository(Connection connection){
        this.connection = connection;
    }

    private final List<Order> orders = new ArrayList<>();

    public List<Order> getOrders() {
        return orders.stream()
                .map(Order::new)
                .toList();
    }

    public Optional<Order> getOrders(Id<Order, Integer> id) {
        return orders.stream()
                .filter(it -> it.getId().equals(id))
                .map(Order::new)
                .findFirst();
    }

    public boolean save(Order order) {
        IntStream.range(0, orders.size())
                .filter(it -> orders.get(it).equals(order))
                .findFirst()
                .ifPresentOrElse(it -> orders.set(it, order), () -> orders.add(order));

        return true;
    }

    public boolean delete(Id<Order, Integer> id) {
        return orders.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(Order order) {
        return exists(order.getId());
    }

    public boolean exists(Id<Order, Integer> id) {
        return orders.stream()
                .anyMatch(it -> it.getId().equals(id));
    }
}
