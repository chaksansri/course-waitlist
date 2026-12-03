package com.courseregistration.infrastructure.inmemory;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
public final class ConsistencyBoundary {
    private final ReentrantLock lock = new ReentrantLock();
    public <T> T execute(Supplier<T> operation) {
        lock.lock();
        try { return operation.get(); } finally { lock.unlock(); }
    }
    boolean isHeldByCurrentThread() { return lock.isHeldByCurrentThread(); }
}
