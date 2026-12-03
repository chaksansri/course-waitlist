package com.courseregistration.application.result;

import java.util.List;
public record DropResult(String outcome, String learnerId, String courseId, String promotedLearnerId,
    List<String> removedIneligibleLearnerIds, String operationId, boolean stateChanged) {
    public DropResult { removedIneligibleLearnerIds = List.copyOf(removedIneligibleLearnerIds); }
}
