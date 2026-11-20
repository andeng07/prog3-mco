package ph.edu.dlsu.kiosk.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.function.Function;

public interface Result<T, E extends Exception> {
    boolean isFailure();
    boolean isSuccess();

    <R> R fold(
            Function<T, R> onSuccess,
            Function<E, R> onFailure
    );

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

        @Override
        public <R> R fold(Function<T, R> onSuccess, Function<E, R> onFailure) {
            return onSuccess.apply(value);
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

        @Override
        public <R> R fold(Function<T, R> onSuccess, Function<E, R> onFailure) {
            return onFailure.apply(error);
        }
    }
}
