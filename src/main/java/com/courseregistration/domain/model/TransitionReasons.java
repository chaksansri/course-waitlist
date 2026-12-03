package com.courseregistration.domain.model;

import java.util.Map;
public final class TransitionReasons {
    public static final int SEAT_AVAILABLE=1, COURSE_FULL=2, VOLUNTARY_DROP=3,
            WAITLIST_WITHDRAWAL=4, FIFO_PROMOTION=5, PREREQUISITE_FAILURE=6;
    private static final Map<Integer, TransitionReason> REASONS = Map.of(
        1,new TransitionReason(1,"SEAT_AVAILABLE","Direct enrollment"),
        2,new TransitionReason(2,"COURSE_FULL","Waitlisted"),
        3,new TransitionReason(3,"VOLUNTARY_DROP","Enrolled learner dropped"),
        4,new TransitionReason(4,"WAITLIST_WITHDRAWAL","Waitlisted learner withdrew"),
        5,new TransitionReason(5,"FIFO_PROMOTION","Promoted from waitlist"),
        6,new TransitionReason(6,"PREREQUISITE_FAILURE","Confirmed ineligible"));
    private TransitionReasons() {}
    public static TransitionReason getById(int id) {
        var reason = REASONS.get(id);
        if (reason == null) throw new IllegalArgumentException("Unknown reason: " + id);
        return reason;
    }
    public static Map<Integer, TransitionReason> getAll() { return REASONS; }
}
