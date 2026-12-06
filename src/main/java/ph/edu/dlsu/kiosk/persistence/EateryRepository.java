package ph.edu.dlsu.kiosk.persistence;

import lombok.Getter;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class EateryRepository {
    @Getter
    private final List<Eatery> eateries = new ArrayList<>();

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
