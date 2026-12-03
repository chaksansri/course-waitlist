package com.courseregistration;

import com.courseregistration.application.service.RegistrationService;
import com.courseregistration.domain.model.*;
import com.courseregistration.domain.policy.*;
import com.courseregistration.infrastructure.inmemory.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.IntConsumer;
import static com.courseregistration.application.result.OutcomeCode.*;

/** Dependency-free checks also invoked by the JUnit adapter. */
public final class VerificationSuite {
    static final String COURSE = "ADV_JAVA";
    static final Clock CLOCK = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
    static final class Fixture {
        final ConsistencyBoundary boundary = new ConsistencyBoundary();
        final InMemoryLearnerDataSource learners = new InMemoryLearnerDataSource(boundary);
        final InMemoryRegistrationStore store = new InMemoryRegistrationStore(boundary);
        final RegistrationService service;
        Fixture(int capacity) { this(capacity, new CourseCompletionPolicy("CORE_JAVA")); }
        Fixture(int capacity, EligibilityPolicy policy) {
            service = new RegistrationService(new Course(COURSE,"Advanced Java",capacity), learners, policy, store,CLOCK);
        }
        void seed(String... ids) { for(var id:ids) eligibility(id,true); }
        void eligibility(String id, boolean eligible) { learners.save(new Learner(id,eligible?Set.of("CORE_JAVA"):Set.of())); }
        void enroll(String... ids) { for(var id:ids) service.enroll(id,COURSE); }
        List<String> waiting() { return service.getCourseSnapshot().waitlisted().stream().map(r->r.learnerId()).toList(); }
    }
    static void eq(Object expected,Object actual) { if(!Objects.equals(expected,actual)) throw new AssertionError("Expected "+expected+", got "+actual); }
    static void check(boolean value) { if(!value) throw new AssertionError("Condition failed"); }
    static void throwsType(Class<? extends Throwable> type,Runnable action) {
        try { action.run(); } catch(Throwable e) { if(type.isInstance(e)) return; throw new AssertionError("Unexpected exception",e); }
        throw new AssertionError("Expected "+type.getName());
    }
    static void capacityAndDuplicates() {
        var f=new Fixture(1); f.seed("A","B","C");
        var a=f.service.enroll("A",COURSE); eq(ENROLLED,a.outcome()); check(a.stateChanged());
        var b=f.service.enroll("B",COURSE); eq(WAITLISTED,b.outcome()); eq(1,b.waitlistPosition());
        f.enroll("C"); var before=f.service.getChangelog();
        var dup=f.service.enroll("B",COURSE); eq(b.registrationId(),dup.registrationId()); eq(1,dup.waitlistPosition()); check(!dup.stateChanged());
        check(!f.service.enroll("A",COURSE).stateChanged()); eq(before,f.service.getChangelog()); eq(List.of("B","C"),f.waiting()); eq(0,f.service.getCourseSnapshot().availableSeats());
    }
    static void fifo() {
        var f=new Fixture(1); f.seed("A","B","C","D"); f.enroll("A","C","B","D");
        eq("C",f.service.drop("A",COURSE).promotedLearnerId()); eq(List.of("B","D"),f.waiting());
        eq("B",f.service.drop("C",COURSE).promotedLearnerId()); eq(List.of("D"),f.waiting());
    }
    static void prerequisitesAndAudit() {
        var f=new Fixture(1); f.seed("A","B","C","D"); f.eligibility("X",false);
        eq(INELIGIBLE,f.service.enroll("X",COURSE).outcome()); f.enroll("A","B","C","D");
        f.eligibility("B",false); f.eligibility("A",false);
        var result=f.service.drop("A",COURSE); eq(List.of("B"),result.removedIneligibleLearnerIds()); eq("C",result.promotedLearnerId()); eq(List.of("D"),f.waiting());
        var entries=f.service.getChangelog().stream().filter(e->e.operationId().equals(result.operationId())).toList();
        eq(List.of(3,6,5),entries.stream().map(RegistrationChangelog::reasonId).toList());
        eq(List.of("A","B","C"),entries.stream().map(RegistrationChangelog::learnerId).toList());
        check(entries.stream().allMatch(e->e.occurredAt().equals(Instant.EPOCH)));
        eq(NOT_REGISTERED,f.service.getRegistrationStatus("B",COURSE).status().name());
        f.eligibility("B",true); eq(2,f.service.enroll("B",COURSE).waitlistPosition());
    }
    static void allIneligibleAndEmpty() {
        var f=new Fixture(1); f.seed("A","B","C"); f.enroll("A","B","C"); f.eligibility("B",false); f.eligibility("C",false);
        var result=f.service.drop("A",COURSE); eq(null,result.promotedLearnerId()); eq(List.of("B","C"),result.removedIneligibleLearnerIds()); eq(1,f.service.getCourseSnapshot().availableSeats()); eq(List.of(),f.waiting());
        f.enroll("A"); eq(null,f.service.drop("A",COURSE).promotedLearnerId()); eq(1,f.service.getCourseSnapshot().availableSeats());
    }
    static void invalidWithdrawalAndReenroll() {
        var f=new Fixture(1); f.seed("A","B","C"); f.enroll("A","B","C");
        var snapshot=f.service.getCourseSnapshot(); var history=f.service.getChangelog();
        for(String invalid:new String[]{null,""," "}) { eq(INVALID_REQUEST,f.service.enroll(invalid,COURSE).outcome()); eq(INVALID_REQUEST,f.service.drop("A",invalid).outcome()); }
        eq(COURSE_NOT_FOUND,f.service.drop("A","OTHER").outcome()); eq(LEARNER_NOT_FOUND,f.service.enroll("X",COURSE).outcome()); eq(LEARNER_NOT_FOUND,f.service.drop("X",COURSE).outcome()); eq(snapshot,f.service.getCourseSnapshot()); eq(history,f.service.getChangelog());
        String old=f.service.getRegistrationStatus("B",COURSE).registrationId();
        eq(WITHDRAWN,f.service.drop("B",COURSE).outcome()); eq(List.of("C"),f.waiting());
        var after=f.service.getChangelog(); eq(NOT_REGISTERED,f.service.drop("B",COURSE).outcome()); eq(after,f.service.getChangelog());
        var renewed=f.service.enroll("B",COURSE); check(!old.equals(renewed.registrationId())); eq(List.of("C","B"),f.waiting());
        throwsType(UnsupportedOperationException.class,()->f.service.getCourseSnapshot().waitlisted().clear());
        throwsType(UnsupportedOperationException.class,()->f.service.getChangelog().clear());
    }
    static void rollback() throws Exception {
        var fail=new AtomicBoolean(false); var evaluated=new ArrayList<String>();
        var f=new Fixture(1,(learner,course)->{ evaluated.add(learner.learnerId()); if(fail.get()&&learner.learnerId().equals("C")) throw new IllegalStateException("Injected failure"); return learner.completedCourseIds().contains("CORE_JAVA"); });
        f.seed("A","B","C","D"); f.enroll("A","B","C","D"); f.eligibility("B",false);
        var before=f.service.getCourseSnapshot(); var history=f.service.getChangelog(); fail.set(true); evaluated.clear();
        throwsType(IllegalStateException.class,()->f.service.drop("A",COURSE)); eq(before,f.service.getCourseSnapshot()); eq(history,f.service.getChangelog()); eq(List.of("B","C"),evaluated);
        fail.set(false); evaluated.clear();
        try(var executor=Executors.newVirtualThreadPerTaskExecutor()) { var result=executor.submit(()->f.service.drop("A",COURSE)).get(5,TimeUnit.SECONDS); eq("OP-5",result.operationId()); eq("C",result.promotedLearnerId()); }
        eq(List.of("B","C"),evaluated); eq(5L,f.service.getChangelog().get(4).transitionId());
    }
    static void storeIsolation() {
        var store=new InMemoryRegistrationStore(new ConsistencyBoundary());
        var retained=store.executeTransaction(data->{var r=new Registration(data.nextRegistrationId(),"A",COURSE,RegistrationStatus.WAITLISTED,data.nextWaitlistSequence());data.addRegistration(r);return r;});
        retained.promote(); eq(0L,store.executeRead(v->v.countEnrolled()));
        throwsType(IllegalStateException.class,()->store.executeTransaction(data->{ data.findByLearnerId("A").orElseThrow().promote(); data.nextRegistrationId(); data.nextOperationId(); data.nextTransitionId(); data.nextWaitlistSequence(); data.appendChangelog(new RegistrationChangelog(1,"OP-1","REG-1","A",COURSE,RegistrationStatus.WAITLISTED,RegistrationStatus.ENROLLED,5,Instant.EPOCH)); throw new IllegalStateException("Injected application failure"); }));
        eq(0L,store.executeRead(v->v.countEnrolled())); eq(List.of(),store.executeRead(v->v.getChangelog()));
        store.executeTransaction(data->{eq("REG-2",data.nextRegistrationId());eq(2L,data.nextWaitlistSequence());eq("OP-1",data.nextOperationId());eq(1L,data.nextTransitionId());return null;});
        store.executeRead(v->{v.findByLearnerId("A").orElseThrow().promote();return null;}); eq(0L,store.executeRead(v->v.countEnrolled()));
        throwsType(IllegalStateException.class,()->store.executeTransaction(d->store.executeTransaction(x->null)));
    }
    static void concurrent(int count,IntConsumer action) throws Exception {
        var start=new CountDownLatch(1); var tasks=new ArrayList<Future<?>>();
        // Daemon virtual threads; bounded waits and shutdown without an unbounded close on failure.
        var executor=Executors.newVirtualThreadPerTaskExecutor();
        try { for(int i=0;i<count;i++){int n=i;tasks.add(executor.submit(()->{start.await();action.accept(n);return null;}));} start.countDown(); long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(10); for(var task:tasks) task.get(Math.max(1,deadline-System.nanoTime()),TimeUnit.NANOSECONDS); }
        finally { executor.shutdownNow(); }
    }
    static void concurrentCapacity() throws Exception {
        var f=new Fixture(10); for(int i=0;i<100;i++)f.seed("L"+i);
        concurrent(100,i->f.service.enroll("L"+i,COURSE)); var s=f.service.getCourseSnapshot(); eq(10,s.enrolledCount()); eq(90,s.waitlisted().size());
        var ids=new HashSet<String>(); s.enrolled().forEach(r->check(ids.add(r.learnerId()))); s.waitlisted().forEach(r->check(ids.add(r.learnerId()))); eq(100,ids.size());
        var inserted=f.service.getChangelog().stream().filter(e->e.reasonId()==2).map(RegistrationChangelog::learnerId).toList(); eq(inserted,f.waiting());
    }
    static void concurrentDuplicatesAndDrops() throws Exception {
        var f=new Fixture(1);f.seed("A","B","C"); concurrent(30,i->f.service.enroll("A",COURSE)); eq(1,f.service.getChangelog().size());
        concurrent(30,i->f.service.enroll("B",COURSE));f.enroll("C");eq(List.of("B","C"),f.waiting());
        var successes=new AtomicInteger(); concurrent(30,i->{if(f.service.drop("A",COURSE).stateChanged())successes.incrementAndGet();});eq(1,successes.get());eq(List.of("C"),f.waiting());eq(ENROLLED,f.service.getRegistrationStatus("B",COURSE).status().name());eq(5,f.service.getChangelog().size());
    }
    static void concurrentFifoAndNewEnrollment() throws Exception {
        var f=new Fixture(2);f.seed("A","B","C","D","E");f.enroll("A","B","C","D");
        concurrent(3,i->{if(i==0)f.service.drop("A",COURSE);else if(i==1)f.service.drop("B",COURSE);else f.service.enroll("E",COURSE);});
        eq(List.of("C","D"),f.service.getCourseSnapshot().enrolled().stream().map(r->r.learnerId()).toList());eq(List.of("E"),f.waiting());
        eq(List.of("C","D"),f.service.getChangelog().stream().filter(e->e.reasonId()==5).map(RegistrationChangelog::learnerId).toList());
    }
    static void retrievalAndDomain() {
        var calls=new ArrayList<String>();var f=new Fixture(1,(learner,c)->{calls.add(learner.learnerId());return learner.completedCourseIds().contains("CORE_JAVA");});f.seed("A","B","C");
        var reads=new ArrayList<String>();var service=new RegistrationService(new Course(COURSE,"Advanced Java",1),id->{reads.add(id);return f.learners.findById(id);},(l,c)->{calls.add(l.learnerId());return l.completedCourseIds().contains("CORE_JAVA");},f.store,CLOCK);
        service.enroll("A",COURSE);eq(List.of("A"),reads);eq(List.of("A"),calls);service.enroll("B",COURSE);service.enroll("C",COURSE);calls.clear();reads.clear();service.enroll("B",COURSE);eq(List.of("B"),reads);eq(List.of(),calls);reads.clear();service.drop("A",COURSE);eq(List.of("A","B"),reads);eq(List.of("B"),calls);
        var courses=new HashSet<>(Set.of("CORE_JAVA"));var learner=new Learner("X",courses);courses.clear();eq(Set.of("CORE_JAVA"),learner.completedCourseIds());throwsType(UnsupportedOperationException.class,()->learner.completedCourseIds().clear());throwsType(IllegalArgumentException.class,()->new Course(COURSE,"Advanced Java",0));
    }
    @FunctionalInterface interface Check {void run() throws Exception;}
    public static void main(String[] args) throws Exception {
        var tests=new LinkedHashMap<String,Check>();
        tests.put("capacity and duplicates",VerificationSuite::capacityAndDuplicates);tests.put("FIFO",VerificationSuite::fifo);tests.put("prerequisites and audit",VerificationSuite::prerequisitesAndAudit);tests.put("all ineligible and empty queue",VerificationSuite::allIneligibleAndEmpty);tests.put("invalid requests, withdrawal, re-enrollment",VerificationSuite::invalidWithdrawalAndReenroll);tests.put("promotion failure rollback and lock release",VerificationSuite::rollback);tests.put("store isolation and sequence rollback",VerificationSuite::storeIsolation);tests.put("concurrent capacity",VerificationSuite::concurrentCapacity);tests.put("concurrent duplicates and drops",VerificationSuite::concurrentDuplicatesAndDrops);tests.put("concurrent FIFO and new enrollment",VerificationSuite::concurrentFifoAndNewEnrollment);tests.put("retrieval and domain invariants",VerificationSuite::retrievalAndDomain);
        for(var test:tests.entrySet()){test.getValue().run();System.out.println("PASS: "+test.getKey());}System.out.println("PASS: "+tests.size()+" scenarios");
    }
}
