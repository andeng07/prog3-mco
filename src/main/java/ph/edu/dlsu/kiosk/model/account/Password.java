package ph.edu.dlsu.kiosk.model.account;

import lombok.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Value
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Password {
    String value;

    public static @NonNull Password ofRaw(String raw) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        byte[] hashed = digest.digest(raw.getBytes());
        String hashedAsHex = HexFormat.of().formatHex(hashed);

        return new Password(hashedAsHex);
    }

    public static @NonNull Password ofHashed(String hashed) {
        return new Password(hashed);
    }
}
