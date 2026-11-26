package it.unicam.cs.ids.hackhub.domain.valueobject.ids;

import java.util.Objects;
import java.util.UUID;

public record SubmissionId(UUID value) {
    public SubmissionId {
        Objects.requireNonNull(value, "value cannot be null");
    }

    /** Generates a new identifier using a random UUID. */
    public static SubmissionId generate() {
        return new SubmissionId(UUID.randomUUID());
    }
}
