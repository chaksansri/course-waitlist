# Design specification

## Boundary and business policy
One Advanced Java offering (`ADV_JAVA`), with a fixed positive capacity. The example prerequisite is `CORE_JAVA`. IDs are nonblank, case-sensitive strings. Registration is assumed open. No catalog, frontend, lifecycle administration, remote integrations or database. The learner source can replace immutable records for demonstrations and tests; this is not an administrative feature.

## Data and API

| Object | Representation |
|---|---|
| Course | Immutable record: ID, name, capacity |
| Learner | Immutable record: ID, defensive copy of completed course IDs |
| Registration | Active-only mutable entity, unique registration ID, learner/course IDs, status and optional original waitlist sequence; only WAITLISTED → ENROLLED mutation |
| RegistrationChangelog | Immutable transition ID, operation ID, registration/learner/course IDs, previous/new states, reason ID, timestamp |
| TransitionReason | Immutable reference data, six fixed reasons |

A single HashMap keyed by learner ID enforces active uniqueness. A course ID remains part of each record. Historical registration IDs refer to historical identities, not a live foreign key. Changelog is an ArrayList, not event sourcing. FIFO uses monotonically increasing insertion sequences, not timestamps. No additional mutable seat counter.

`RegistrationService` exposes:
- `enroll(learnerId, courseId)` → EnrollmentResult, with outcome, registration ID, position and stateChanged.
- `drop(learnerId, courseId)` → DropResult, with outcome, promoted learner, removed learner IDs, correlated operation ID and stateChanged.
- `getRegistrationStatus(learnerId, courseId)` → immutable snapshot, NOT_REGISTERED for known inactive learner; throws IllegalArgumentException with outcome code for malformed/unknown IDs.
- `getCourseSnapshot()` → immutable capacity and registration lists.
- `getChangelog()` → immutable history list.

Mutation outcomes: ENROLLED, WAITLISTED, DROPPED, WITHDRAWN, NOT_REGISTERED, INVALID_REQUEST, COURSE_NOT_FOUND, LEARNER_NOT_FOUND, INELIGIBLE. Duplicate enrollment returns existing status and current position without changes. Technical exceptions propagate; no retry. IDs and positions are null when not applicable.

## Workflow and invariants

Enroll: validate input and course outside lock; inside lock resolve learner once, check existing registration before eligibility, evaluate prerequisite, then allocate a seat or FIFO sequence. Apply transition and append history together.

Drop: validate input and learner existence; inactive returns NOT_REGISTERED. A waiting learner can withdraw without releasing a seat. For an enrolled learner, plan removal, traverse waiters by ascending sequence, fetch fresh authoritative data for each considered candidate, remove confirmed ineligible candidates, promote first eligible candidate and stop. If none qualifies leave a vacant seat. Missing candidate data or technical failure aborts all changes. No eligibility gate for the dropping learner. Reapplication gets fresh identity and priority.

Apply planned transitions centrally; check current identity/status for existing records and assert capacity and queue invariants before publication. At most one active record per learner, no overcapacity, no vacant seat alongside a nonempty waitlist in a valid committed state. All successful transitions produce history; duplicate and rejected mutations produce none. Correlated entries share one operation ID and timestamp. Timestamps do not determine priority.

## Architecture and concurrency

Lightweight single-module ports-and-adapters: domain models and policy; application service, results and ports; in-memory adapters; CLI. Constructor injection, one concrete eligibility rule, one service. No framework. A single shared ReentrantLock coordinates registration transactions and learner updates. Reentrant learner reads execute under the transaction lock. Nested write transactions and learner updates from a transaction callback are rejected. Callbacks are trusted synchronous internal code, not external extension points; do not spawn tasks or retain mutable state for concurrent modification.

RegistrationStore acquires the lock, deep-copies mutable registrations, copies the history list (immutable entries shared) and counters, executes the callback, then publishes a second defensive copy. Exceptions discard the working state. Reads use a read-only facade with defensive registration copies, and snapshots are immutable. The second copy prevents a retained working reference from modifying published state. No external data-source writes are included in registration transactions; eligibility updates independently share the same boundary. Wiring must use the same boundary instance and one store for one offering.

FIFO is successful atomic insertion order, not thread arrival or lock fairness. Counts are O(n); ordering is O(n log n); map lookup is average O(1). Each write copies O(n + history size), including duplicate/rejected requests that reach the transaction. This is deliberately simple and acceptable for a bounded prototype, not a high-throughput architecture.

## Decision register (technical)

DM-01 single active map/status; DM-02 controlled mutable entity; DM-03 append-only historical changelog; DM-04 new ID per lifecycle, Course represents offering; DM-05 insertion sequence; DM-06 operation correlation and fixed reason reference table.

HLD-01 lightweight hexagonal; HLD-02 scripted and concurrent CLI; HLD-03 one registration service; HLD-04 IDs and structured mutation results, single learner retrieval; HLD-05 enrollment validation order; HLD-06 plan/apply drop; HLD-07 shared lock, working copy; HLD-08 rollback and propagation.

LLD-01 Java 21/Maven/JUnit 5, sequential streams and virtual threads for demos/tests; LLD-02 records plus mutable Registration, single status enum; LLD-03 HashMap indexed by learner ID; LLD-04 minimal ports; LLD-05 store-owned transactions; LLD-06 common transition record; LLD-07 immutable result records and outcome constants; LLD-08 focused functional, concurrency, rollback and interaction checks.

See BUSINESS-DECISIONS.md for BD-01–12. See VERIFICATION.md for actual checks and limitations.
