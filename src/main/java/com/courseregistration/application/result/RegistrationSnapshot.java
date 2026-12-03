package com.courseregistration.application.result;

import com.courseregistration.domain.model.RegistrationStatus;
public record RegistrationSnapshot(String registrationId, String learnerId, String courseId,
    RegistrationStatus status, Integer waitlistPosition) {}
