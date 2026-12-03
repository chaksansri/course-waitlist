package com.courseregistration.cli;

import com.courseregistration.application.service.RegistrationService;
import com.courseregistration.domain.model.*;
import com.courseregistration.domain.policy.CourseCompletionPolicy;
import com.courseregistration.infrastructure.inmemory.*;
import java.time.Clock;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.IntStream;
public final class Demo {
    public static void main(String[] args) throws Exception {
        boolean concurrent = args.length == 1 && args[0].equals("concurrent");
        var boundary = new ConsistencyBoundary();
        var learners = new InMemoryLearnerDataSource(boundary);
        var service = new RegistrationService(new Course("ADV_JAVA","Advanced Java", concurrent ? 10 : 1), learners,
                new CourseCompletionPolicy("CORE_JAVA"), new InMemoryRegistrationStore(boundary), Clock.systemUTC());
        if (concurrent) {
            for (int i=0;i<100;i++) learners.save(new Learner("L"+i, Set.of("CORE_JAVA")));
            var start = new CountDownLatch(1);
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var tasks = IntStream.range(0,100).mapToObj(i -> executor.submit(() -> { start.await(); return service.enroll("L"+i,"ADV_JAVA"); })).toList();
                start.countDown();
                for (var task : tasks) task.get(10, TimeUnit.SECONDS);
            }
            var snapshot = service.getCourseSnapshot();
            if (snapshot.enrolledCount()!=10 || snapshot.waitlisted().size()!=90) throw new IllegalStateException("Unexpected concurrent result");
            System.out.printf("Concurrent registration: enrolled=%d, waitlisted=%d%n", snapshot.enrolledCount(), snapshot.waitlisted().size());
        } else {
            for (String id : new String[]{"A","B","C"}) learners.save(new Learner(id,Set.of("CORE_JAVA")));
            for (String id : new String[]{"A","B","C","B"}) System.out.println(service.enroll(id,"ADV_JAVA"));
            learners.save(new Learner("B",Set.of()));
            System.out.println(service.drop("A","ADV_JAVA"));
            System.out.println(service.getCourseSnapshot());
            service.getChangelog().forEach(System.out::println);
        }
    }
}
