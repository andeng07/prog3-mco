package ph.edu.dlsu.kiosk.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

public interface Result<T, E extends Exception> {
    boolean isFailure();
    boolean isSuccess();

    static <T, E extends Exception> Result<T, E> success(T value) {
        return new Success<>(value);
    }

    static <T, E extends Exception> Result<T, E> failure(E error) {
        return new Failure<>(error);
    }

    @RequiredArgsConstructor
    @ToString
    @EqualsAndHashCode
    @Getter
    final class Success<T, E extends Exception> implements Result<T, E> {
        private final T value;

        @Override
        public boolean isFailure() {
            return false;
        }

        @Override
        public boolean isSuccess() {
            return true;
        }
    }

    @RequiredArgsConstructor
    @ToString
    @EqualsAndHashCode
    @Getter
    final class Failure<T, E extends Exception> implements Result<T, E> {
        private final E error;

        @Override
        public boolean isFailure() {
            return true;
        }

        @Override
        public boolean isSuccess() {
            return false;
        }
    }
}
