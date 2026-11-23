
package ph.edu.dlsu.kiosk.model.account;

import lombok.*;
import ph.edu.dlsu.kiosk.common.Result;

import java.nio.charset.StandardCharsets;

@Value
public class Email {
    public static final int MAX_LOCAL_PART_LENGTH = 64;
    public static final int MAX_DOMAIN_LENGTH = 255;
    public static final int MAX_EMAIL_LENGTH = 254;
    public static final int MAX_DOMAIN_LABEL_LENGTH = 63;

    String username;
    String domain;

    private Email(String username, String domain) {
        this.username = username;
        this.domain = domain;
    }

    public static @NonNull Result<Email, EmailError> of(String value) {
        if (value.isBlank())
            return Result.failure(new EmailError.EmailBlank());

        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_EMAIL_LENGTH)
            return Result.failure(new EmailError.EmailTooLong(MAX_EMAIL_LENGTH));

        int atIndex = value.indexOf('@');

        if (atIndex == -1)
            return Result.failure(new EmailError.MissingAtSeparator());

        if (atIndex != value.lastIndexOf('@'))
            return Result.failure(new EmailError.MultipleAtSeparators());

        String username = value.substring(0, atIndex);
        String domain = value.substring(atIndex + 1);

        Result<Void, EmailError> usernameValidationResult = validateUsername(username);
        Result<Void, EmailError> domainValidationResult = validateDomain(domain);

        if (usernameValidationResult.isFailure())
            return Result.failure(usernameValidationResult.getError());

        if (domainValidationResult.isFailure())
            return Result.failure(domainValidationResult.getError());

        return Result.success(new Email(username, domain));
    }

    private static @NonNull Result<Void, EmailError> validateUsername(String value) {
        if (value.isEmpty())
            return Result.failure(new EmailError.LocalPartEmpty());

        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_LOCAL_PART_LENGTH)
            return Result.failure(new EmailError.LocalPartTooLong(MAX_LOCAL_PART_LENGTH));

        if (!value.matches(
                "[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+(\\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+)*"
        ))
            return Result.failure(new EmailError.InvalidLocalPart());

        return Result.success(null);
    }

    private static @NonNull Result<Void, EmailError> validateDomain(String value) {
        if (value.isEmpty())
            return Result.failure(new EmailError.DomainEmpty());

        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_DOMAIN_LENGTH)
            return Result.failure(new EmailError.DomainTooLong(MAX_DOMAIN_LENGTH));

        String[] labels = value.split("\\.", -1);

        if (labels.length < 2)
            return Result.failure(new EmailError.InvalidDomain());

        for (String label : labels) {
            if (label.isEmpty())
                return Result.failure(new EmailError.DomainLabelEmpty());

            if (label.length() > MAX_DOMAIN_LABEL_LENGTH)
                return Result.failure(new EmailError.DomainLabelTooLong(MAX_DOMAIN_LABEL_LENGTH));

            if (!label.matches("[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?"))
                return Result.failure(new EmailError.InvalidDomainLabel(label));
        }

        return Result.success(null);
    }

    public interface EmailError {
        @Value
        class EmailBlank implements EmailError {
        }

        @Value
        class EmailTooLong implements EmailError {
            int maximumLength;
        }

        @Value
        class MissingAtSeparator implements EmailError {
        }

        @Value
        class MultipleAtSeparators implements EmailError {
        }

        @Value
        class LocalPartEmpty implements EmailError {
        }

        @Value
        class DomainEmpty implements EmailError {
        }

        @Value
        class LocalPartTooLong implements EmailError {
            int maximumLength;
        }

        @Value
        class InvalidLocalPart implements EmailError {
        }

        @Value
        class InvalidDomain implements EmailError {
        }

        @Value
        class DomainTooLong implements EmailError {
            int maximumLength;
        }

        @Value
        class DomainLabelEmpty implements EmailError {
        }

        @Value
        class DomainLabelTooLong implements EmailError {
            int maximumLength;
        }

        @Value
        class InvalidDomainLabel implements EmailError {
            String label;
        }
    }
}
