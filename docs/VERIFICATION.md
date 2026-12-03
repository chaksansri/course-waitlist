# Verification and remaining risks

## Executed in the assembly environment

OpenJDK 21.0.12.1; `javac --release 21 -Xlint:all` compiled all production sources and dependency-free scenario methods. `./scripts/verify.sh` passed 11 grouped scenarios, then five additional invocations of the complete compiled suite exited 0. Both CLI modes ran; concurrent result: 10 enrolled, 90 waiting. Output in verification-output.txt and demo-output.txt.

An isolated temporary source copy disabled `policy.isEligible` in promotion planning only. The compiled mutated program failed the prerequisite/audit test (expected removed [B], got []). Exit 1; see mutation-output.txt. Original source was not changed, and the final suite passed after the mutation experiment.

| Criterion                  | Executed scenario(s)                                              |
| -------------------------- | ----------------------------------------------------------------- |
| AC1 available seats        | capacityAndDuplicates                                             |
| AC2 full and duplicate     | capacityAndDuplicates, concurrentDuplicatesAndDrops               |
| AC3 FIFO promotion         | fifo, concurrentFifoAndNewEnrollment                              |
| AC4 prerequisites          | prerequisitesAndAudit, allIneligibleAndEmpty, rollback            |
| AC5 invalid/repeated drops | invalidWithdrawalAndReenroll, concurrentDuplicatesAndDrops        |
| AC6 focused tests          | all above, concurrentCapacity, storeIsolation, retrievalAndDomain |
| AC7 AI use                 | AI-USAGE.md; local Maven verification reported by candidate                 |

## Not executed in the assistant environment / not claimed

Maven and JUnit jars are absent in the assembly environment. The JUnit adapter delegates to the same scenario methods but has not been compiled with the JUnit dependency or executed via Maven. The candidate subsequently reported satisfactory local Maven verification (see below). These 11 grouped scenarios are not the full 34-case exploratory test matrix. A dedicated simultaneous withdrawal/promotion case and a dedicated racing learner-update test were not implemented; the shared lock and withdrawal behavior are covered separately. No exhaustive concurrency proof, performance benchmark, distributed or production verification. Detailed candidate review and raw local test evidence are not supplied.

## Limitations

In-memory and single-process only; no persistence, recovery, distributed coordination, external eligibility snapshot guarantees, or authentication. Capacity and registration window fixed. History and waitlist can grow without bound; full-state copying on every transaction costs memory and time. A delayed duplicate drop after fresh registration can affect that new registration; no request-id framework. No proactive eligibility revocation. The read-only service API uses exceptions for invalid lookup arguments. The raw store is trusted internal infrastructure and can bypass domain workflow invariants if misused. One shared boundary must be wired correctly. No starter or rubric file was available in the supplied materials. No claim of zero defects or readiness for deployment.

## Additional verification — 2026-12-03

The assistant extracted the latest Markdown-corrected archive and ran `bash scripts/verify.sh` using OpenJDK 21.0.12.1. Compilation and all 11 scenario groups passed. Ten additional complete invocations of the compiled runner passed (121 scenario-group executions total, zero observed failures). Both CLI demonstrations passed; concurrent result was 10 enrolled and 90 waitlisted. The functional demo removed ineligible B and promoted C, with six changelog entries. See [reverification-output.txt](reverification-output.txt).

Maven was unavailable and an attempt to reach Maven Central failed with DNS resolution error. Maven/JUnit execution was not possible in the assistant environment. This paragraph describes assistant-side verification only; the later candidate report is recorded below. No source or test code was modified in this pass.

## Candidate local verification — 2026-12-03

The candidate reported having verified the project locally using Maven and that everything looked fine. No issues were reported. This is a candidate-reported result, documented with AI assistance at the candidate's request. The exact command, raw console output, exit code and observed test counts were not supplied, and separate manual review or CLI execution was not explicitly confirmed. The assistant-generated logs remain distinct from candidate evidence. See AI-23 in [AI-USAGE.md](AI-USAGE.md).
