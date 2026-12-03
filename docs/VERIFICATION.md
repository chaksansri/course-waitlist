# Verification and remaining risks

## Executed in the assembly environment

OpenJDK 21.0.12.1; `javac --release 21 -Xlint:all` compiled all production sources and dependency-free scenario methods. `./scripts/verify.sh` passed 11 grouped scenarios, then five additional invocations of the complete compiled suite exited 0. Both CLI modes ran; concurrent result: 10 enrolled, 90 waiting. Output in verification-output.txt and demo-output.txt.

An isolated temporary source copy disabled `policy.isEligible` in promotion planning only. The compiled mutated program failed the prerequisite/audit test (expected removed [B], got []). Exit 1; see mutation-output.txt. Original source was not changed, and the final suite passed after the mutation experiment.

| Criterion | Executed scenario(s) |
|---|---|
| AC1 available seats | capacityAndDuplicates |
| AC2 full and duplicate | capacityAndDuplicates, concurrentDuplicatesAndDrops |
| AC3 FIFO promotion | fifo, concurrentFifoAndNewEnrollment |
| AC4 prerequisites | prerequisitesAndAudit, allIneligibleAndEmpty, rollback |
| AC5 invalid/repeated drops | invalidWithdrawalAndReenroll, concurrentDuplicatesAndDrops |
| AC6 focused tests | all above, concurrentCapacity, storeIsolation, retrievalAndDomain |
| AC7 AI use | AI-USAGE.md; candidate independent review pending |

## Not executed / not claimed

Maven and JUnit jars are absent in the assembly environment. The JUnit adapter delegates to the same scenario methods but has not been compiled with the JUnit dependency or executed via Maven. Run `mvn clean verify` locally. These 11 grouped scenarios are not the full 34-case exploratory test matrix. A dedicated simultaneous withdrawal/promotion case and a dedicated racing learner-update test were not implemented; the shared lock and withdrawal behavior are covered separately. No exhaustive concurrency proof, performance benchmark, distributed or production verification. Candidate must independently inspect the implementation, run tests, and record observed results before submission.

## Limitations

In-memory and single-process only; no persistence, recovery, distributed coordination, external eligibility snapshot guarantees, or authentication. Capacity and registration window fixed. History and waitlist can grow without bound; full-state copying on every transaction costs memory and time. A delayed duplicate drop after fresh registration can affect that new registration; no request-id framework. No proactive eligibility revocation. The read-only service API uses exceptions for invalid lookup arguments. The raw store is trusted internal infrastructure and can bypass domain workflow invariants if misused. One shared boundary must be wired correctly. No starter or rubric file was available in the supplied materials. No claim of zero defects or readiness for deployment.
