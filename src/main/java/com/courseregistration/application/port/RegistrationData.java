package com.courseregistration.application.port;

import com.courseregistration.domain.model.*;
import java.util.*;
import static com.courseregistration.domain.model.RegistrationStatus.*;
/** Transaction-local mutable state. Never share it between threads. */
public final class RegistrationData {
    private final Map<String, Registration> registrations = new HashMap<>();
    private final List<RegistrationChangelog> changelog = new ArrayList<>();
    private long registrationSequence, waitlistSequence, transitionSequence, operationSequence;
    public Optional<Registration> findByLearnerId(String id) { return Optional.ofNullable(registrations.get(id)); }
    public void addRegistration(Registration registration) {
        if (registrations.putIfAbsent(registration.getLearnerId(), registration) != null)
            throw new IllegalStateException("Duplicate active registration");
    }
    public void removeRegistration(String id) {
        if (registrations.remove(id) == null) throw new IllegalStateException("Registration absent");
    }
    public long countEnrolled() { return registrations.values().stream().filter(r -> r.getStatus() == ENROLLED).count(); }
    public long countWaitlisted() { return registrations.values().stream().filter(r -> r.getStatus() == WAITLISTED).count(); }
    public long countWaitlistedBefore(long seq) { return registrations.values().stream().filter(r -> r.getStatus() == WAITLISTED && r.getWaitlistSequence() < seq).count(); }
    public List<Registration> getOrderedWaitlist() { return registrations.values().stream().filter(r -> r.getStatus() == WAITLISTED).sorted(Comparator.comparing(Registration::getWaitlistSequence)).toList(); }
    public List<Registration> getRegistrations() { return registrations.values().stream().map(Registration::copy).toList(); }
    public void appendChangelog(RegistrationChangelog entry) { changelog.add(Objects.requireNonNull(entry)); }
    public List<RegistrationChangelog> getChangelog() { return List.copyOf(changelog); }
    public String nextRegistrationId() { return "REG-" + (registrationSequence = Math.incrementExact(registrationSequence)); }
    public long nextWaitlistSequence() { return waitlistSequence = Math.incrementExact(waitlistSequence); }
    public long nextTransitionId() { return transitionSequence = Math.incrementExact(transitionSequence); }
    public String nextOperationId() { return "OP-" + (operationSequence = Math.incrementExact(operationSequence)); }
    public RegistrationData copy() {
        var copy = new RegistrationData();
        registrations.forEach((id, registration) -> copy.registrations.put(id, registration.copy()));
        copy.changelog.addAll(changelog);
        copy.registrationSequence=registrationSequence; copy.waitlistSequence=waitlistSequence;
        copy.transitionSequence=transitionSequence; copy.operationSequence=operationSequence;
        return copy;
    }
}
