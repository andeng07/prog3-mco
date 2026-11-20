package ph.edu.dlsu.kiosk.common;

import lombok.*;

@RequiredArgsConstructor
@ToString
@EqualsAndHashCode
@Getter
public final class Result<T, E extends Exception> {
    private final T value;
    private final E error;

    public boolean isSuccess() {
        return value != null;
    }

    public boolean isFailure() {
        return error != null;
    }

    private Result(@NonNull T value) {
        this.value = value;
        this.error = null;
    }

    private Result(@NonNull E error) {
        this.value = null;
        this.error = error;
    }

    public static <T, E extends Exception> Result<T, E> success(T value) {
        return new Result<>(value);
    }

    public static <T, E extends Exception> Result<T, E> failure(E error) {
        return new Result<>(error);
    }
}
