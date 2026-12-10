package ph.edu.dlsu.kiosk.persistence;

import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class MenuItemRepository {

    private Connection connection;

    public MenuItemRepository(Connection connection){
        this.connection = connection;
    }

    private final List<MenuItem> menuItems = new ArrayList<>();

    public List<MenuItem> getMenuItems() {
        return menuItems.stream().map(MenuItem::new).toList();
    }

    public Optional<MenuItem> getMenuItems(Id<MenuItem, Integer> id) {
        return menuItems.stream()
                .filter(it -> it.getId().equals(id))
                .map(MenuItem::new)
                .findFirst();
    }

    public boolean save(MenuItem menuItem) {
        IntStream.range(0, menuItems.size())
                .filter(it -> menuItems.get(it).equals(menuItem))
                .findFirst()
                .ifPresentOrElse(it -> menuItems.set(it, menuItem), () -> menuItems.add(menuItem));

        return true;
    }

    public boolean delete(Id<MenuItem, Integer> id) {
        return menuItems.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(MenuItem menuItem) {
        return menuItems.stream().anyMatch(it -> it.equals(menuItem));
    }
}
