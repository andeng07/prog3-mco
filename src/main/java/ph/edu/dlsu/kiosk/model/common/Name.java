package ph.edu.dlsu.kiosk.model.common;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

@Value
public class Name {
    public static final int MIN_LEN = 3;
    public static final int MAX_LEN = 127;

    @NonNull String value;

    private Name(@NonNull String value) {
        this.value = value;
    }

    public static @NonNull Result<Name, Error> of(@NonNull String value) {
        if (value.isBlank())
            return Result.failure(new Error.NameBlank());

        if (value.length() < MIN_LEN)
            return Result.failure(new Error.NameTooShort(MIN_LEN));

        if (value.length() > MAX_LEN)
            return Result.failure(new Error.NameTooLong(MAX_LEN));

        return Result.success(new Name(value));
    }

    public interface Error {
        @Value
        class NameBlank implements Error {
        }

        @Value
        class NameTooLong implements Error {
            int maximumLength;
        }

        @Value
        class NameTooShort implements Error {
            int minimumLength;
        }
    }
}