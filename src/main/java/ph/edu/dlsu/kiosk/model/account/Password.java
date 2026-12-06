package ph.edu.dlsu.kiosk.model.account;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Value
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Password {
    private static final int MIN_LEN = 8;
    private static final int MAX_LEN = 255;

    private static final Set<Character> VALID_CHARACTERS =
            IntStream.rangeClosed('!', '~')
                    .mapToObj(c -> (char) c)
                    .collect(Collectors.toUnmodifiableSet());

    String value;

    public static @NonNull Result<Password, Error> ofRaw(String raw) {
        boolean isValid = raw.chars().allMatch(it -> VALID_CHARACTERS.contains((char) it));

        if (raw.length() < MIN_LEN)
            return Result.failure(new Error.PasswordTooShort(MIN_LEN));

        if (raw.length() > MAX_LEN)
            return Result.failure(new Error.PasswordTooLong(MAX_LEN));

        if (!isValid)
            return Result.failure(new Error.InvalidPassword());

        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        byte[] hashed = digest.digest(raw.getBytes());
        String hashedAsHex = HexFormat.of().formatHex(hashed);

        return Result.success(new Password(hashedAsHex));
    }

    public static @NonNull Password ofHashed(String hashed) {
        return new Password(hashed);
    }

    public interface Error {
        @Value
        class PasswordTooShort implements Error {
            int minLength;
        }

        @Value
        class PasswordTooLong implements Error {
            int maxLength;
        }

        @Value
        class InvalidPassword implements Error {

        }
    }
}
