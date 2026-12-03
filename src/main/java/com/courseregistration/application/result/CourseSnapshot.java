package com.courseregistration.application.result;

import java.util.List;
public record CourseSnapshot(String courseId, String courseName, int capacity, int enrolledCount,
    int availableSeats, List<RegistrationSnapshot> enrolled, List<RegistrationSnapshot> waitlisted) {
    public CourseSnapshot { enrolled = List.copyOf(enrolled); waitlisted = List.copyOf(waitlisted); }
}
