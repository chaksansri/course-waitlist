package com.courseregistration.application.service;

import com.courseregistration.application.port.*;
import com.courseregistration.application.result.*;
import com.courseregistration.domain.model.*;
import com.courseregistration.domain.policy.EligibilityPolicy;
import java.time.Clock;
import java.util.*;
import static com.courseregistration.domain.model.RegistrationStatus.*;
import static com.courseregistration.domain.model.TransitionReasons.*;

public final class RegistrationService {
    private final Course course;
    private final LearnerDataSource learners;
    private final EligibilityPolicy policy;
    private final RegistrationStore store;
    private final Clock clock;
    public RegistrationService(Course course, LearnerDataSource learners, EligibilityPolicy policy, RegistrationStore store, Clock clock) {
        this.course=Objects.requireNonNull(course); this.learners=Objects.requireNonNull(learners);
        this.policy=Objects.requireNonNull(policy); this.store=Objects.requireNonNull(store); this.clock=Objects.requireNonNull(clock);
    }
    public EnrollmentResult enroll(String learnerId, String courseId) {
        String error = validateRequest(learnerId, courseId);
        if (error != null) return rejectedEnrollment(error, learnerId, courseId);
        return store.executeTransaction(data -> {
            var learner = learners.findById(learnerId);
            if (learner.isEmpty()) return rejectedEnrollment(OutcomeCode.LEARNER_NOT_FOUND, learnerId, courseId);
            var existing = data.findByLearnerId(learnerId);
            if (existing.isPresent()) {
                var r = existing.get();
                Integer position = r.getStatus() == WAITLISTED ? Math.toIntExact(data.countWaitlistedBefore(r.getWaitlistSequence())+1) : null;
                return new EnrollmentResult(r.getStatus().name(), r.getRegistrationId(), learnerId, courseId, position, false);
            }
            if (!policy.isEligible(learner.get(), course)) return rejectedEnrollment(OutcomeCode.INELIGIBLE, learnerId, courseId);
            boolean available = data.countEnrolled() < course.capacity();
            var status = available ? ENROLLED : WAITLISTED;
            String id = data.nextRegistrationId();
            Long sequence = available ? null : data.nextWaitlistSequence();
            applyTransitions(data, List.of(new PlannedTransition(id, learnerId, courseId, NOT_REGISTERED, status,
                    sequence, available ? SEAT_AVAILABLE : COURSE_FULL)));
            Integer position = available ? null : Math.toIntExact(data.countWaitlisted());
            return new EnrollmentResult(status.name(), id, learnerId, courseId, position, true);
        });
    }
    public DropResult drop(String learnerId, String courseId) {
        String error = validateRequest(learnerId, courseId);
        if (error != null) return rejectedDrop(error, learnerId, courseId);
        return store.executeTransaction(data -> {
            if (learners.findById(learnerId).isEmpty()) return rejectedDrop(OutcomeCode.LEARNER_NOT_FOUND, learnerId, courseId);
            var existing = data.findByLearnerId(learnerId);
            if (existing.isEmpty()) return rejectedDrop(OutcomeCode.NOT_REGISTERED, learnerId, courseId);
            var registration = existing.get();
            boolean enrolled = registration.getStatus() == ENROLLED;
            var plan = new ArrayList<PlannedTransition>();
            plan.add(transition(registration, NOT_REGISTERED, enrolled ? VOLUNTARY_DROP : WAITLIST_WITHDRAWAL));
            if (enrolled) planPromotion(data, plan);
            String operationId = applyTransitions(data, plan);
            String promoted = plan.stream().filter(t -> t.reasonId() == FIFO_PROMOTION).map(PlannedTransition::learnerId).findFirst().orElse(null);
            var removed = plan.stream().filter(t -> t.reasonId() == PREREQUISITE_FAILURE).map(PlannedTransition::learnerId).toList();
            return new DropResult(enrolled ? OutcomeCode.DROPPED : OutcomeCode.WITHDRAWN, learnerId, courseId, promoted, removed, operationId, true);
        });
    }
    private void planPromotion(RegistrationData data, List<PlannedTransition> plan) {
        for (var candidate : data.getOrderedWaitlist()) {
            var learner = learners.findById(candidate.getLearnerId()).orElseThrow(() ->
                new IllegalStateException("Missing waitlisted learner: " + candidate.getLearnerId()));
            if (!policy.isEligible(learner, course)) {
                plan.add(transition(candidate, NOT_REGISTERED, PREREQUISITE_FAILURE));
                continue;
            }
            plan.add(transition(candidate, ENROLLED, FIFO_PROMOTION));
            break;
        }
    }
    private PlannedTransition transition(Registration r, RegistrationStatus next, int reason) {
        return new PlannedTransition(r.getRegistrationId(), r.getLearnerId(), r.getCourseId(), r.getStatus(), next, r.getWaitlistSequence(), reason);
    }
    private String applyTransitions(RegistrationData data, List<PlannedTransition> plan) {
        String operation = data.nextOperationId();
        var timestamp = clock.instant();
        for (var t : plan) {
            if (t.previousState() == NOT_REGISTERED) {
                data.addRegistration(new Registration(t.registrationId(), t.learnerId(), t.courseId(), t.newState(), t.waitlistSequence()));
            } else {
                var current = data.findByLearnerId(t.learnerId()).orElseThrow();
                if (current.getStatus() != t.previousState() || !current.getRegistrationId().equals(t.registrationId()))
                    throw new IllegalStateException("Stale transition");
                if (t.newState() == NOT_REGISTERED) data.removeRegistration(t.learnerId());
                else if (t.previousState() == WAITLISTED && t.newState() == ENROLLED) current.promote();
                else throw new IllegalStateException("Unsupported transition");
            }
            data.appendChangelog(new RegistrationChangelog(data.nextTransitionId(), operation, t.registrationId(), t.learnerId(), t.courseId(), t.previousState(), t.newState(), t.reasonId(), timestamp));
        }
        long enrolled = data.countEnrolled();
        if (enrolled > course.capacity() || (enrolled < course.capacity() && data.countWaitlisted() > 0))
            throw new IllegalStateException("Capacity or queue invariant violated");
        return operation;
    }
    /** Read API rejects malformed or unknown IDs; inactive known learners return NOT_REGISTERED. */
    public RegistrationSnapshot getRegistrationStatus(String learnerId, String courseId) {
        String error = validateRequest(learnerId, courseId);
        if (error != null) throw new IllegalArgumentException(error);
        return store.executeRead(view -> {
            if (learners.findById(learnerId).isEmpty()) throw new IllegalArgumentException(OutcomeCode.LEARNER_NOT_FOUND);
            var found = view.findByLearnerId(learnerId);
            if (found.isEmpty()) return new RegistrationSnapshot(null, learnerId, courseId, NOT_REGISTERED, null);
            var r = found.get();
            Integer position = r.getStatus() == WAITLISTED ? Math.toIntExact(view.getOrderedWaitlist().stream()
                    .filter(w -> w.getWaitlistSequence() < r.getWaitlistSequence()).count()+1) : null;
            return snapshot(r, position);
        });
    }
    public CourseSnapshot getCourseSnapshot() {
        return store.executeRead(view -> {
            var enrolled = view.getRegistrations().stream().filter(r -> r.getStatus() == ENROLLED)
                    .sorted(Comparator.comparing(Registration::getLearnerId)).map(r -> snapshot(r, null)).toList();
            var waiting = new ArrayList<RegistrationSnapshot>();
            for (var r : view.getOrderedWaitlist()) waiting.add(snapshot(r, waiting.size()+1));
            return new CourseSnapshot(course.courseId(), course.courseName(), course.capacity(), enrolled.size(), course.capacity()-enrolled.size(), enrolled, waiting);
        });
    }
    public List<RegistrationChangelog> getChangelog() { return store.executeRead(RegistrationReadView::getChangelog); }
    private RegistrationSnapshot snapshot(Registration r, Integer position) { return new RegistrationSnapshot(r.getRegistrationId(), r.getLearnerId(), r.getCourseId(), r.getStatus(), position); }
    private String validateRequest(String learnerId, String courseId) {
        if (learnerId == null || learnerId.isBlank() || courseId == null || courseId.isBlank()) return OutcomeCode.INVALID_REQUEST;
        return course.courseId().equals(courseId) ? null : OutcomeCode.COURSE_NOT_FOUND;
    }
    private EnrollmentResult rejectedEnrollment(String error, String learnerId, String courseId) { return new EnrollmentResult(error, null, learnerId, courseId, null, false); }
    private DropResult rejectedDrop(String error, String learnerId, String courseId) { return new DropResult(error, learnerId, courseId, null, List.of(), null, false); }
}
