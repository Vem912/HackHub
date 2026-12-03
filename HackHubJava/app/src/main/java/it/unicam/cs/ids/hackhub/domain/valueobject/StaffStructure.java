package it.unicam.cs.ids.hackhub.domain.valueobject;

import it.unicam.cs.ids.hackhub.domain.enums.StaffRole;
import it.unicam.cs.ids.hackhub.domain.valueobject.ids.UserId;

import java.util.*;

/**
 * Immutable staff assignments for one hackathon.
 * A user may appear only once and therefore hold at most one staff role.
 */
public record StaffStructure(List<StaffAssignment> assignments) {
    public StaffStructure {
        assignments = List.copyOf(assignments);

        Set<UserId> assignedUsers = new HashSet<>();
        for (StaffAssignment assignment : assignments) {
            if (!assignedUsers.add(assignment.userId())) {
                throw new IllegalArgumentException(
                        "A user cannot have more than one staff role in the same hackathon: " + assignment.userId());
            }
        }
    }

    /**
     * Checks if a user is assigned as a mentor in this staff structure.
     *
     * @param userId The user identifier to check.
     * @return Otional containing the staff role if the user is assigned, or empty if not assigned.
     * @throws NullPointerException if userId is null.
     */
    public Optional<StaffRole> roleOf(UserId userId) {
        Objects.requireNonNull(userId, "userId cannot be null");

        return assignments.stream()
                .filter(assignment -> assignment.userId().equals(userId))
                .map(StaffAssignment::role)
                .findFirst();
    }

    public boolean isStaff(UserId userId) {
        return false;
    }
}
