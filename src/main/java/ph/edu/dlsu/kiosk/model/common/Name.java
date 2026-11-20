package ph.edu.dlsu.kiosk.model.common;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

@Getter
@EqualsAndHashCode
@ToString
public final class Name {
    public static final int MIN_LEN = 3;
    public static final int MAX_LEN = 127;

    @NonNull
    private final String value;

    private Name(@NonNull String value) {
        this.value = value;
    }

    @NonNull
    public static Result<Name, Error> of(@NonNull String value) {
        if (value.isBlank())
            return Result.failure(new Error.NameBlank());

        if (value.length() < MIN_LEN)
            return Result.failure(new Error.NameTooShort(MIN_LEN));

        if (value.length() > MAX_LEN)
            return Result.failure(new Error.NameTooLong(MAX_LEN));

        return Result.success(new Name(value));
    }

    public static class Error extends Exception {
        @EqualsAndHashCode(callSuper = false)
        @RequiredArgsConstructor
        public static class NameBlank extends Error {
        }

        @EqualsAndHashCode(callSuper = false)
        @RequiredArgsConstructor
        public static class NameTooLong extends Error {
            public final int maximumLength;
        }

        @EqualsAndHashCode(callSuper = false)
        @RequiredArgsConstructor
        public static class NameTooShort extends Error {
            public final int minimumLength;
        }
    }
}