package ph.edu.dlsu.kiosk.model.order;

import lombok.Value;
import ph.edu.dlsu.kiosk.common.Result;

@Value
public class Quantity {
    long value;

    private Quantity(long value) {
        this.value = value;
    }

    public static Result<Quantity, Error> of(int value) {
        if (value <= 0)
            return Result.failure(new Error.InvalidQuantityException());

        return Result.success(new Quantity(value));
    }

    public interface Error {
        class InvalidQuantityException implements Error {
        }
    }
}
