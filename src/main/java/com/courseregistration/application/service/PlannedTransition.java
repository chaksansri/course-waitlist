package com.courseregistration.application.service;

import com.courseregistration.domain.model.RegistrationStatus;
record PlannedTransition(String registrationId, String learnerId, String courseId, RegistrationStatus previousState,
    RegistrationStatus newState, Long waitlistSequence, int reasonId) {}
