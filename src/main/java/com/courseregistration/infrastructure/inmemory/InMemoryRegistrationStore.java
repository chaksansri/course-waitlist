package com.courseregistration.infrastructure.inmemory;

import com.courseregistration.application.port.*;
import com.courseregistration.domain.model.*;
import java.util.*;
import java.util.function.Function;
public final class InMemoryRegistrationStore implements RegistrationStore {
    private final ConsistencyBoundary boundary;
    private RegistrationData committedState = new RegistrationData();
    public InMemoryRegistrationStore(ConsistencyBoundary boundary) { this.boundary=Objects.requireNonNull(boundary); }
    public <T> T executeTransaction(Function<RegistrationData,T> operation) {
        if (boundary.isHeldByCurrentThread()) throw new IllegalStateException("Nested transaction not supported");
        return boundary.execute(() -> {
            var working = committedState.copy();
            T result = operation.apply(working);
            // Defensive copy prevents retained working references from changing committed state.
            committedState = working.copy();
            return result;
        });
    }
    public <T> T executeRead(Function<RegistrationReadView,T> operation) {
        return boundary.execute(() -> operation.apply(readView(committedState)));
    }
    private RegistrationReadView readView(RegistrationData state) {
        return new RegistrationReadView() {
            public Optional<Registration> findByLearnerId(String id) { return state.findByLearnerId(id).map(Registration::copy); }
            public long countEnrolled() { return state.countEnrolled(); }
            public List<Registration> getOrderedWaitlist() { return state.getOrderedWaitlist().stream().map(Registration::copy).toList(); }
            public List<Registration> getRegistrations() { return state.getRegistrations(); }
            public List<RegistrationChangelog> getChangelog() { return state.getChangelog(); }
        };
    }
}
