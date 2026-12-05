package ph.edu.dlsu.kiosk.model.common;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

import java.util.Arrays;

@Value
public class Email {
    public static final int MAX_LEN = 254;
    public static final int MAX_LOCAL_LEN = 64;
    public static final int MAX_DOMAIN_LEN = 255;
    public static final int MAX_LABEL_LEN = 63;

    @NonNull
    String value;

    private Email(@NonNull String value) {
        this.value = value;
    }

    public static @NonNull Result<Email, Error> of(@NonNull String value) {
        if (value.isBlank())
            return Result.failure(new Error.EmailBlank());

        if (value.length() > MAX_LEN)
            return Result.failure(new Error.EmailTooLong(MAX_LEN));

        int atIndex = value.indexOf('@');

        if (atIndex <= 0 || atIndex != value.lastIndexOf('@') || atIndex == value.length() - 1)
            return Result.failure(new Error.InvalidEmail());

        String local = value.substring(0, atIndex);
        String domain = value.substring(atIndex + 1);

        if (!isValidLocal(local) || !isValidDomain(domain))
            return Result.failure(new Error.InvalidEmail());

        return Result.success(new Email(value));
    }

    private static boolean isValidLocal(String value) {
        return value.length() <= MAX_LOCAL_LEN
                && !value.startsWith(".")
                && !value.endsWith(".")
                && !value.contains("..")
                && value.chars().allMatch(c ->
                Character.isLetterOrDigit(c) || "!#$%&'*+/=?^_`{|}~.-".indexOf(c) >= 0
        );
    }

    private static boolean isValidDomain(String value) {
        String[] labels = value.split("\\.", -1);

        return value.length() <= MAX_DOMAIN_LEN &&
                labels.length >= 2 &&
                Arrays.stream(labels).allMatch(label ->
                        !label.isEmpty()
                                && label.length() <= MAX_LABEL_LEN
                                && Character.isLetterOrDigit(label.charAt(0))
                                && Character.isLetterOrDigit(label.charAt(label.length() - 1))
                                && label.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == '-')
                );
    }

    public interface Error {
        @Value
        class EmailBlank implements Error {
        }

        @Value
        class EmailTooLong implements Error {
            int maximumLength;
        }

        @Value
        class InvalidEmail implements Error {
        }
    }
}