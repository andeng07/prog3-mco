package ph.edu.dlsu.kiosk.model.eatery;

import lombok.NonNull;
import lombok.Value;
import ph.edu.dlsu.kiosk.common.Result;

@Value
public class PhoneNumber {
    @NonNull String value;

    private PhoneNumber(@NonNull String value) {
        this.value = value;
    }

    public static @NonNull Result<PhoneNumber, Error> of(@NonNull String value) {
        if (value.isBlank())
            return Result.failure(new Error.PhoneNumberBlank());

        boolean isLocal = value.startsWith("09") && value.length() == 11;
        boolean isInternational = value.startsWith("+639") && value.length() == 13;

        String digits = isLocal ? value.substring(1) :
                isInternational ? value.substring(3) : "";

        if (digits.length() != 10 || !digits.chars().allMatch(c -> c >= '0' && c <= '9'))
            return Result.failure(new Error.InvalidPhoneNumber());

        String normalized = isLocal ? "+63" + value.substring(1) : value;

        return Result.success(new PhoneNumber(normalized));
    }

    public interface Error {
        @Value class PhoneNumberBlank implements Error {}
        @Value class InvalidPhoneNumber implements Error {}
    }
}