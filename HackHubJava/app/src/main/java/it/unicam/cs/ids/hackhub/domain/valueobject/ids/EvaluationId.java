package it.unicam.cs.ids.hackhub.domain.valueobject.ids;

import java.util.Objects;
import java.util.UUID;

public record EvaluationId(UUID value) {
    public EvaluationId {
        Objects.requireNonNull(value, "value cannot be null");
    }

    /** Generates a new identifier using a random UUID. */
    public static EvaluationId generate() {
        return new EvaluationId(UUID.randomUUID());
    }
}
