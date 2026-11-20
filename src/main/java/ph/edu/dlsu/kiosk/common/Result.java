package ph.edu.dlsu.kiosk.common;

import lombok.*;

@Value
public class Result<T, E> {
    T value;
    E error;

    private Result(T value, E error) {
        this.value = value;
        this.error = error;
    }

    public boolean isSuccess() {
        return value != null;
    }

    public boolean isFailure() {
        return error != null;
    }

    public static @NonNull <T, E> Result<T, E> success(@NonNull T value) {
        return new Result<>(value, null);
    }

    public static @NonNull <T, E> Result<T, E> failure(@NonNull E error) {
        return new Result<>(null, error);
    }
}