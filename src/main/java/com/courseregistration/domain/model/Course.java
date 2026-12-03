package com.courseregistration.domain.model;

public record Course(String courseId, String courseName, int capacity) {
    public Course {
        if (courseId == null || courseId.isBlank() || courseName == null || courseName.isBlank() || capacity <= 0)
            throw new IllegalArgumentException("Course requires ID, name and positive capacity");
    }
}
