package com.courseregistration.domain.policy;

import com.courseregistration.domain.model.*;
public final class CourseCompletionPolicy implements EligibilityPolicy {
    private final String prerequisiteCourseId;
    public CourseCompletionPolicy(String prerequisiteCourseId) {
        if (prerequisiteCourseId == null || prerequisiteCourseId.isBlank()) throw new IllegalArgumentException("Missing prerequisite ID");
        this.prerequisiteCourseId = prerequisiteCourseId;
    }
    public boolean isEligible(Learner learner, Course course) { return learner.completedCourseIds().contains(prerequisiteCourseId); }
}
