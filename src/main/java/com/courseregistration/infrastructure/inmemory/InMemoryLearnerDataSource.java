package com.courseregistration.infrastructure.inmemory;

import com.courseregistration.application.port.LearnerDataSource;
import com.courseregistration.domain.model.Learner;
import java.util.*;
public final class InMemoryLearnerDataSource implements LearnerDataSource {
    private final Map<String,Learner> learners = new HashMap<>();
    private final ConsistencyBoundary boundary;
    public InMemoryLearnerDataSource(ConsistencyBoundary boundary) { this.boundary=Objects.requireNonNull(boundary); }
    public Optional<Learner> findById(String id) { return boundary.execute(() -> Optional.ofNullable(learners.get(id))); }
    public void save(Learner learner) {
        Objects.requireNonNull(learner);
        if (boundary.isHeldByCurrentThread()) throw new IllegalStateException("Cannot update learner inside transaction");
        boundary.execute(() -> learners.put(learner.learnerId(), learner));
    }
}
