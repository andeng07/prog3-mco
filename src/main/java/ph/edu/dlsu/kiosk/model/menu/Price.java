package ph.edu.dlsu.kiosk.model.menu;

import lombok.Getter;
import lombok.Value;
import ph.edu.dlsu.kiosk.common.Result;

@Value
public class Price {
    public static final Price ZERO = new Price(0);

    @Getter
    long centavos;

    private Price(long centavos) {
        this.centavos = centavos;
    }

    public static Result<Price, Error> ofCentavos(long value) {
        boolean isNegative = value < 0;

        if (isNegative)
            return Result.failure(new Error.NegativePrice());

        return Result.success(new Price(value));
    }

    public static Result<Price, Error> ofPeso(long value) {
        return ofCentavos(value * 100);
    }

    public interface Error {
        @Value
        class NegativePrice implements Error {

        }
    }
}
