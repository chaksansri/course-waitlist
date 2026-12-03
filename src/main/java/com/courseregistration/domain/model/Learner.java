package com.courseregistration.domain.model;

import java.util.Set;
public record Learner(String learnerId, Set<String> completedCourseIds) {
    public Learner {
        if (learnerId == null || learnerId.isBlank() || completedCourseIds == null)
            throw new IllegalArgumentException("Invalid learner");
        completedCourseIds = Set.copyOf(completedCourseIds);
    }
}
