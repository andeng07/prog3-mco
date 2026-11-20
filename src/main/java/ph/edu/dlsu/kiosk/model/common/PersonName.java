package ph.edu.dlsu.kiosk.model.common;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

@Value
public class PersonName {
    @NonNull Name firstName;
    Name middleName;
    @NonNull Name lastName;

    private PersonName(@NonNull Name firstName, Name middleName, @NonNull Name lastName) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
    }

    public @NonNull String format(String format) {
        return format
                .replace("{first}", firstName.getValue())
                .replace("{middle}", (middleName != null) ? middleName.getValue() : "")
                .replace("{last}", lastName.getValue());
    }

    public static @NonNull Result<PersonName, Name.Error> of(
            String firstName,
            String middleName,
            String lastName
    ) {
        Result<Name, Name.Error> first = Name.of(firstName);

        if (first.isFailure())
            return Result.failure(first.getError());

        Result<Name, Name.Error> last = Name.of(lastName);

        if (last.isFailure())
            return Result.failure(last.getError());

        Name middle = null;

        if (middleName != null) {
            Result<Name, Name.Error> parsedMiddle = Name.of(middleName);

            if (parsedMiddle.isFailure())
                return Result.failure(parsedMiddle.getError());

            middle = parsedMiddle.getValue();
        }

        return Result.success(
                new PersonName(first.getValue(), middle, last.getValue())
        );
    }
}
