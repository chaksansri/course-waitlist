package com.courseregistration.application.result;

public record EnrollmentResult(String outcome, String registrationId, String learnerId, String courseId,
    Integer waitlistPosition, boolean stateChanged) {}
