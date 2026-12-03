package com.courseregistration.domain.model;

public final class Registration {
    private final String registrationId, learnerId, courseId;
    private final Long waitlistSequence;
    private RegistrationStatus status;
    public Registration(String registrationId, String learnerId, String courseId,
                        RegistrationStatus status, Long waitlistSequence) {
        if (registrationId == null || registrationId.isBlank() || learnerId == null || learnerId.isBlank()
                || courseId == null || courseId.isBlank() || status == null || status == RegistrationStatus.NOT_REGISTERED
                || (waitlistSequence != null && waitlistSequence <= 0)
                || (status == RegistrationStatus.WAITLISTED && waitlistSequence == null))
            throw new IllegalArgumentException("Invalid active registration");
        this.registrationId = registrationId; this.learnerId = learnerId; this.courseId = courseId;
        this.status = status; this.waitlistSequence = waitlistSequence;
    }
    public void promote() {
        if (status != RegistrationStatus.WAITLISTED) throw new IllegalStateException("Only waitlisted learners may be promoted");
        status = RegistrationStatus.ENROLLED;
    }
    public Registration copy() { return new Registration(registrationId, learnerId, courseId, status, waitlistSequence); }
    public String getRegistrationId() { return registrationId; }
    public String getLearnerId() { return learnerId; }
    public String getCourseId() { return courseId; }
    public RegistrationStatus getStatus() { return status; }
    public Long getWaitlistSequence() { return waitlistSequence; }
}
