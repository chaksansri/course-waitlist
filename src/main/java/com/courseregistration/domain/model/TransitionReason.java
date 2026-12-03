package com.courseregistration.domain.model;

public record TransitionReason(int reasonId, String reasonCode, String description) {
    public TransitionReason {
        if (reasonId <= 0 || reasonCode == null || reasonCode.isBlank() || description == null || description.isBlank())
            throw new IllegalArgumentException("Invalid reason");
    }
}
