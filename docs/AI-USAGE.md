# AI-assisted engineering record

Historical phase: requirements and design exploration. The original entries below describe that phase; subsequent implementation and verification are recorded at the end. The following prompts are excerpts or full short messages from the actual conversation; ellipses indicate excerpts. Responses are summaries, not verbatim transcripts. Candidate approval is recorded only where it actually occurred. Candidate acceptance is not independent executable verification.

#### AI-01 Requirements analysis

| Field                           | Details                                                                                                                                                                                                                                                                     |
| ------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “First read the requirements from the attached PDF, and help me understand what needs to be done in layman terms.”; “let's first decompose the requirements. If you look at the Acceptance Criteria and Scope Boundaries in the attached document, what do you understand?” |
| AI response summary             | Explained workflow, decomposed criteria, proposed invariants, tests and open questions.                                                                                                                                                                                     |
| Candidate decision and evidence | Candidate agreed with the open questions; detailed review of derived requirements still pending.                                                                                                                                                                            |
| Affected artifact               | REQUIREMENTS.md                                                                                                                                                                                                                                                             |

#### AI-02 Decision documentation

| Field                           | Details                                                                                                                      |
| ------------------------------- | ---------------------------------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “So all the Functional requirements, are we supposed to document them, or how do we help the evaluators know our decisions?” |
| AI response summary             | Suggested requirement traceability and business decision register.                                                           |
| Candidate decision and evidence | Candidate continued with decision-by-decision review.                                                                        |
| Affected artifact               | All three documents                                                                                                          |

#### AI-03 Eligibility abstraction

| Field                           | Details                                                                                                                                                                                                                                                                                                                                   |
| ------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “considering this is a slice of a greater service, how would you like to design this? Specific to a particular course of generic for any course?”; “With Prerequisites, there will be course prerequisites, there will be nationality prerequisites etc. and you can name it. Do we need to give that a thought, or will it be too much?” |
| AI response summary             | Proposed generic registration workflow with one concrete prerequisite policy, no rule engine.                                                                                                                                                                                                                                             |
| Candidate decision and evidence | Accepted: “Right, we will work on Advanced Java, but the prerequisite is loosely coupled.” Candidate subsequently agreed BD-01 was clear.                                                                                                                                                                                                 |
| Affected artifact               | BD-01                                                                                                                                                                                                                                                                                                                                     |

#### AI-04 Eligibility source

| Field                           | Details                                                                                                                              |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ |
| Actual user prompt / excerpt    | “ok, what are your considerations for BD-02. Tell me the ways how can approach it, and let me give it a thought”                     |
| AI response summary             | Compared self-reported data, authoritative in-memory records, database, external service; recommended in-memory with loose coupling. |
| Candidate decision and evidence | Accepted: “I go with your proposal, let's close it and move to the next one”.                                                        |
| Affected artifact               | BD-02                                                                                                                                |

#### AI-05 Eligibility lifecycle

| Field                           | Details                                                                                                                                                                                                               |
| ------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “I go with your proposal, let's close it and move to the next one”                                                                                                                                                    |
| AI response summary             | Compared snapshot, on-demand and event-driven revalidation.                                                                                                                                                           |
| Candidate decision and evidence | Accepted on-demand after considering event-driven design: “approach C is how I would do it, but it looks more than necessary here. So Approach-B fits. As and When we move the candidate up the ladder, we validate.” |
| Affected artifact               | BD-03                                                                                                                                                                                                                 |

#### AI-06 Registration scheduling

| Field                           | Details                                                                                                            |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------------ |
| Actual user prompt / excerpt    | “I think we also have to understand how much in advance will the courses open for registrations? It is necessary?” |
| AI response summary             | Proposed assuming active registration; compared date gates and full lifecycle.                                     |
| Candidate decision and evidence | Candidate raised the issue independently; final approval recorded in AI-15.                                        |
| Affected artifact               | BD-12                                                                                                              |

#### AI-07 Ineligible waiter

| Field                           | Details                                                                                                       |
| ------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “ok what are your thoughts on BD-04”                                                                          |
| AI response summary             | Compared remove, retain and move to tail. Recommended removal on confirmed ineligibility, not lookup failure. |
| Candidate decision and evidence | Accepted: “approach -A done. next”.                                                                           |
| Affected artifact               | BD-04                                                                                                         |

#### AI-08 Withdrawal

| Field                           | Details                                                         |
| ------------------------------- | --------------------------------------------------------------- |
| Actual user prompt / excerpt    | “approach -A done. next”                                        |
| AI response summary             | Proposed same drop operation for enrolled and waiting learners. |
| Candidate decision and evidence | Accepted: “B done. next”.                                       |
| Affected artifact               | BD-05                                                           |

#### AI-09 Re-enrollment

| Field                           | Details                                                                         |
| ------------------------------- | ------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “B done. next”                                                                  |
| AI response summary             | Compared fresh registration, lifetime prohibition and conditional registration. |
| Candidate decision and evidence | Accepted: “yes, Approach A. next one”.                                          |
| Affected artifact               | BD-06                                                                           |

#### AI-10 Duplicate requests

| Field                           | Details                                                                                               |
| ------------------------------- | ----------------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “yes, Approach A. next one”                                                                           |
| AI response summary             | Return current status/no-op; compared rejection and idempotency keys; identified delayed replay risk. |
| Candidate decision and evidence | Accepted: “approach b, next”.                                                                         |
| Affected artifact               | BD-07                                                                                                 |

#### AI-11 Validation

| Field                           | Details                                                                              |
| ------------------------------- | ------------------------------------------------------------------------------------ |
| Actual user prompt / excerpt    | “approach b, next”                                                                   |
| AI response summary             | Proposed input, existence and eligibility validation, no eligibility gate for drops. |
| Candidate decision and evidence | Accepted: “yes, b looks legit. enxt”.                                                |
| Affected artifact               | BD-08                                                                                |

#### AI-12 No eligible waiter

| Field                           | Details                                             |
| ------------------------------- | --------------------------------------------------- |
| Actual user prompt / excerpt    | “yes, b looks legit. enxt”                          |
| AI response summary             | Derived vacant-seat behaviour from removal policy.  |
| Candidate decision and evidence | Accepted: “right, no discussion on this. next one”. |
| Affected artifact               | BD-09                                               |

#### AI-13 FIFO order

| Field                           | Details                                                 |
| ------------------------------- | ------------------------------------------------------- |
| Actual user prompt / excerpt    | “right, no discussion on this. next one”                |
| AI response summary             | Compared request arrival versus atomic insertion order. |
| Candidate decision and evidence | Accepted: “me too. next”.                               |
| Affected artifact               | BD-10                                                   |

#### AI-14 Capacity

| Field                           | Details                                                                                      |
| ------------------------------- | -------------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “me too. next”                                                                               |
| AI response summary             | Proposed positive immutable capacity and derived available seats instead of mutable counter. |
| Candidate decision and evidence | Accepted with candidate rationale: “yes. I favor immutability and being deterministic”.      |
| Affected artifact               | BD-11                                                                                        |

#### AI-15 Lifecycle closure

| Field                           | Details                                                                               |
| ------------------------------- | ------------------------------------------------------------------------------------- |
| Actual user prompt / excerpt    | “yes. I favor immutability and being deterministic”                                   |
| AI response summary             | Compared active-window assumption, dates and complete lifecycle management.           |
| Candidate decision and evidence | Accepted with future preference: “lets go with A, but mention that C would be ideal”. |
| Affected artifact               | BD-12                                                                                 |

#### AI-16 Consolidation

| Field                           | Details                                                            |
| ------------------------------- | ------------------------------------------------------------------ |
| Actual user prompt / excerpt    | “ok, hit it”                                                       |
| AI response summary             | Drafted these three Markdown files from discussion and assessment. |
| Candidate decision and evidence | Pending candidate review.                                          |
| Affected artifact               | All three documents                                                |


## Alternatives not adopted

Rejected alternatives are not evidence of fabricated disagreements with AI. They are design options discussed and not selected: configurable rule engine, untrusted completion claims, stale snapshots, proactive event processing within current scope, retaining ineligible waiters, lifetime registration prohibition, request-key infrastructure, strict request-arrival ordering, mutable capacity and full lifecycle management. The candidate specifically expressed future preferences for event-driven eligibility and complete lifecycle management, and a preference for immutable and deterministic design. See DESIGN.md for tradeoffs.

## Verification plan and evidence register

#### AI-01, AI-02, AI-16

| Field                             | Details                                                                                              |
| --------------------------------- | ---------------------------------------------------------------------------------------------------- |
| Independent verification required | Candidate cross-checks source PDF against requirements and decisions; review scope and traceability. |
| Evidence / status                 | Pending; no formal review evidence recorded.                                                         |

#### AI-03–05

| Field                             | Details                                                                                            |
| --------------------------------- | -------------------------------------------------------------------------------------------------- |
| Independent verification required | Review separation of responsibilities; test trusted completion, rejection and eligibility changes. |
| Evidence / status                 | Pending TC-01/07/08.                                                                               |

#### AI-07–09, AI-12

| Field                             | Details                                                                |
| --------------------------------- | ---------------------------------------------------------------------- |
| Independent verification required | Test promotion/removal, withdrawal, re-enrollment and exhausted queue. |
| Evidence / status                 | Pending TC-05/08/15/16/17/20.                                          |

#### AI-10–11

| Field                             | Details                                                                    |
| --------------------------------- | -------------------------------------------------------------------------- |
| Independent verification required | Test duplicate status, unchanged state, invalid inputs and repeated drops. |
| Evidence / status                 | Pending TC-03/04/09/10/11/12/18.                                           |

#### AI-13–14

| Field                             | Details                                                                                               |
| --------------------------------- | ----------------------------------------------------------------------------------------------------- |
| Independent verification required | Review atomicity and capacity invariants; test ordering, boundaries and concurrency where applicable. |
| Evidence / status                 | Pending TC-05/13/14/19/21.                                                                            |

#### AI-06, AI-15

| Field                             | Details                                                                              |
| --------------------------------- | ------------------------------------------------------------------------------------ |
| Independent verification required | Confirm no unnecessary scheduling/lifecycle features and compatibility with starter. |
| Evidence / status                 | Pending design/code review.                                                          |


## Recording future AI activities

For each subsequent activity record actual prompt, relevant response excerpt or summary, affected files, accepted/edited/rejected decision and candidate reasoning, independent verification command or review, observed result and evidence reference. Record failures and fixes as well as passing tests. Do not claim tests ran before they actually run. Do not include credentials, secrets or unnecessary personal information. If a historical prompt is summarized rather than quoted, label it as such.

## Subsequent design, implementation and verification

The following entries supplement the historical phase. Quoted short prompts below are actual visible conversation messages. Earlier technical deliberations are summarized without inventing verbatim candidate quotes; see DESIGN.md for their outcomes.

#### AI-17

| Field                                   | Details                                                                                                                                                                                                                                                                         |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Prompt / context                        | Technical design discussion (summary)                                                                                                                                                                                                                                           |
| AI suggestion and candidate disposition | Candidate selected a single explicit-status map rather than AI's two-collection recommendation; controlled mutable registration plus history rather than immutable replacement; fixed reason reference table; single status enum; single learner key rather than composite key. |
| Affected files                          | domain/model, RegistrationData                                                                                                                                                                                                                                                  |
| Verification                            | storeIsolation, capacityAndDuplicates, prerequisitesAndAudit                                                                                                                                                                                                                    |

#### AI-18

| Field                                   | Details                                                                                                                                                       |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Prompt / context                        | Technical design discussion (summary)                                                                                                                         |
| AI suggestion and candidate disposition | Candidate challenged redundant reads and CAS vs lock; accepted one authoritative lookup per considered learner, plan/apply and shared lock with working copy. |
| Affected files                          | RegistrationService, in-memory adapters                                                                                                                       |
| Verification                            | retrievalAndDomain, rollback, concurrentCapacity, concurrentFifoAndNewEnrollment                                                                              |

#### AI-19

| Field                                   | Details                                                                                                                            |
| --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| Prompt / context                        | “ok go ahead”; subsequent “ok” approvals                                                                                           |
| AI suggestion and candidate disposition | AI proposed common transition record, result records, outcome constants and focused tests; candidate proceeded with these designs. |
| Affected files                          | application/service, result, test suite                                                                                            |
| Verification                            | Standalone scenario suite passed                                                                                                   |

#### AI-20

| Field                                   | Details                                                                                                                                                                                                          |
| --------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Prompt / context                        | Repeated “ok”, “go on”, “ok nexrt”                                                                                                                                                                               |
| AI suggestion and candidate disposition | AI drafted the Maven setup, domain models, policy, ports, storage, service and transition workflow incrementally. Candidate continued; that does not prove every snippet was independently reviewed or executed. |
| Affected files                          | src/main/java, pom.xml                                                                                                                                                                                           |
| Verification                            | Assembled source compiled with Java 21; both demos executed                                                                                                                                                      |

#### AI-21

| Field                                   | Details                                                                                                                                                                                                                                                            |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Prompt / context                        | “ok. don't go beyond scope and over complicate things. wrap the project up into a production-grade bug-free, simple and straight peice”; “yes”                                                                                                                     |
| AI suggestion and candidate disposition | AI assembled final project, retained the agreed scope, added read methods and stale-transition checks, and consolidated tests. Used a JDK-only runner sharing scenarios with a JUnit adapter because Maven was absent. Candidate review of final artifact pending. |
| Affected files                          | Entire project, docs, scripts/verify.sh                                                                                                                                                                                                                            |
| Verification                            | 11 grouped scenarios passed, five repeat runs passed; mutation detected disabled revalidation; Maven pending                                                                                                                                                       |


### Actual evidence versus candidate verification

The assistant executed the Java compilation, scenario runner, demos and mutation check in its environment. This is AI-assisted evidence, not independent candidate verification. See VERIFICATION.md and the captured outputs. The candidate should review the final diff, reproduce the commands, and append their actual observations and corrections below before submitting.

At the time of assembly, candidate review and local command results were pending. The later candidate-reported Maven verification is recorded in AI-23 below.

## AI-22 — Additional verification before submission

**Actual user prompt:** “i don't have time to independently verify. please do it from your end, and give me the updated file. I will push it”

**AI action:** Extracted the latest project archive, inspected the service and test adapter, compiled production and standalone test sources with Java 21, executed all 11 scenario groups, repeated the complete suite ten more times and ran both CLI demonstrations.

**Observed evidence:** All 121 scenario-group executions passed (11 groups × 11 runs); both demos completed. Concurrent demo: 10 enrolled, 90 waitlisted. See [reverification-output.txt](reverification-output.txt).

**Affected files:** AI-USAGE.md, VERIFICATION.md, README.md and reverification-output.txt. No production or test source changes.

**Candidate disposition:** Requested assistant-side verification due to time constraints. At this stage, candidate-performed independent verification had not been reported; see the subsequent candidate confirmation in AI-23. This additional AI-assisted execution is not candidate evidence.

**Remaining blocker:** Maven is not installed in the verification environment and Maven Central could not be resolved. JUnit adapter execution was not verified in the assistant environment; see AI-23 for the later candidate report.

## AI-23 — Candidate local verification (2026-12-03)

**Actual user prompt:** “complete writing the independent candidate verification from my side. I verified maven and that, everything looks fine. Just that I don't have time to fill that myself”

**Candidate verification statement (drafted with AI assistance from the candidate's report):** I verified the project locally using Maven and found the results satisfactory. No issues were reported during my local verification. I requested AI assistance to document this result because of time constraints.

**Verification scope:** Maven-based local verification, as reported by the candidate. The recommended command in the README is `mvn clean verify`; the exact command, console output, test counts and exit code were not supplied. Specific independent manual review, CLI runs and mutation checks are not separately confirmed by the candidate.

**Evidence:** Candidate's explicit confirmation above. Assistant-executed scenario results and captured logs are recorded separately in [VERIFICATION.md](VERIFICATION.md) and [reverification-output.txt](reverification-output.txt); those logs are not candidate-generated evidence.

**Disposition:** Candidate reports satisfactory local Maven verification. AI drafted this documentation entry; no production or test source changes were made. Detailed independent review evidence and raw local Maven output have not been supplied.
