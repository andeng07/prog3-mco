package ph.edu.dlsu.kiosk.persistence;

import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class EateryRepository {

    private Connection connection;

    public EateryRepository(Connection connection){
        this.connection = connection;
    }
    private final List<Eatery> eateries = new ArrayList<>();

    {
        eateries.add(
                new Eatery(
                        new Id<>(1),
                        Name.of("Kitchen City").getValue(),
                        Email.of("kitchen_city@dlsu.edu.ph").getValue(),
                        Eatery.Status.OPEN,
                        PhoneNumber.of("09273380601").getValue(),
                        Name.of("University Hall - Laguna Campus").getValue()
                )
        );
    }

    public List<Eatery> getEateries() {
        return eateries.stream().map(Eatery::new).toList();
    }

    public Optional<Eatery> getEatery(Id<Eatery, Integer> id) {
        return eateries.stream()
                .filter(it -> it.getId().equals(id))
                .map(Eatery::new)
                .findFirst();
    }

    public boolean save(Eatery eatery) {
        IntStream.range(0, eateries.size())
                .filter(it -> eateries.get(it).equals(eatery))
                .findFirst()
                .ifPresentOrElse(it -> eateries.set(it, eatery), () -> eateries.add(eatery));

        return true;
    }

    public boolean delete(Id<Eatery, Integer> id) {
        return eateries.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(Eatery eatery) {
        return eateries.stream().anyMatch(it -> it.equals(eatery));
    }
}
