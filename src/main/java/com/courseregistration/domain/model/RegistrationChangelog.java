package com.courseregistration.domain.model;

import java.time.Instant;
public record RegistrationChangelog(long transitionId, String operationId, String registrationId,
    String learnerId, String courseId, RegistrationStatus previousState, RegistrationStatus newState,
    int reasonId, Instant occurredAt) {
    public RegistrationChangelog {
        if (transitionId <= 0 || blank(operationId) || blank(registrationId) || blank(learnerId) || blank(courseId)
            || previousState == null || newState == null || previousState == newState || occurredAt == null)
            throw new IllegalArgumentException("Invalid changelog entry");
        TransitionReasons.getById(reasonId);
    }
    private static boolean blank(String s) { return s == null || s.isBlank(); }
}
