# Course Waitlist — Design Specification (initial)

Status: business decisions accepted; technical design and implementation pending. This is a living specification, not a claim of completed engineering. See REQUIREMENTS.md for acceptance criteria and invariants.

## Service boundary

One Advanced Java offering. The service owns enrollment, cancellation, waitlist order and promotion. It does not own learner identity administration, prerequisite record administration, course catalog or course lifecycle. An eligibility policy determines whether a learner qualifies using trusted records; the registration workflow does not depend on specific course names or prerequisite types. In the absence of a starter, use a minimal in-memory service. Exact interfaces, storage and locking remain to be designed after starter inspection.

## Business decision records

### BD-01 — Prerequisite rule (AC-1, AC-4)
**Decision:** Core Java completion is required for Advanced Java. Keep the registration workflow course-independent and eligibility loosely coupled; implement one concrete policy.

**Alternatives and rationale:** Hardcoded course-specific logic couples unrelated responsibilities; a boolean flag is simple but less expressive than a trusted course-completion record; a configurable rule engine is explicitly excluded. A lightweight eligibility contract can accommodate different future rules (academic, assessment, professional or other lawful criteria) without implementing them today.

**Tradeoff:** A small abstraction adds indirection. No composite rules or policy engine. Verify eligible and ineligible registration and promotion (TC-01/07/08).

### BD-02 — Eligibility data source (AC-1, AC-4)
**Decision:** Use authoritative in-memory learner records if no starter provides persistence. Requests provide learner identity, not self-declared prerequisite data. Waitlist holds identities rather than eligibility snapshots. Keep retrieval loosely coupled to policy.

**Alternatives and rationale:** Learner-supplied completion claims lack trust and become stale; existing database is suitable only when provided by starter; a remote eligibility service would add network failure and consistency concerns. Use the separation of an external service without implementing its infrastructure.

**Tradeoff:** In-memory data is not durable; production ownership and integration remain future work. Verify unknown learner, prerequisite failure and changed records (TC-07/08/09).

### BD-03 — Eligibility lifecycle (AC-3, AC-4)
**Decision:** Evaluate on initial registration and again when each candidate is considered for promotion. No continuous monitoring or automatic revocation of existing enrollment. Simulate changes in tests.

**Alternatives and rationale:** Snapshot eligibility can become stale. Event-driven revalidation is the candidate's preferred approach for a larger platform requiring proactive monitoring, but introduces event delivery, ordering and failure handling. On-demand validation meets the current scope.

**Tradeoff:** A waiter may become ineligible without immediate detection. Future event-driven processing would supplement, not replace, promotion-time validation. Verify revocation after waitlisting (TC-08/15).

### BD-04 — Ineligible waitlisted learner (AC-3, AC-4)
**Decision:** Remove confirmed ineligible candidates encountered during promotion; continue FIFO scanning until an eligible learner is found or the queue is exhausted. Fresh application permitted after eligibility recovery; previous priority not restored.

**Alternatives and rationale:** Skip and retain preserves priority but can leave vacancies with waiters and require new triggers; moving to queue tail arbitrarily changes priority. Removal keeps the queue and on-demand workflow predictable.

**Tradeoff:** Temporary or incorrectly recorded ineligibility can cost queue priority. Verification failure is not confirmed ineligibility and must not cause removal. Exact rollback strategy pending. Verify ineligible head, all ineligible, failure handling (TC-08/15/20).

### BD-05 — Voluntary waitlist withdrawal (AC-3, AC-5)
**Decision:** One drop operation cancels enrollment or waitlist membership. Only enrolled drops release a seat and trigger promotion. Withdrawal preserves remaining relative order.

**Alternatives and rationale:** Enrolled-only cancellation is strictly minimal but traps pending learners; separate withdrawal operation expands interface. Combined cancellation is a small, explicitly agreed extension.

**Tradeoff:** Additional branch and tests. Verify middle-waiter withdrawal and unchanged capacity (TC-16).

### BD-06 — Re-enrollment (AC-2)
**Decision:** At most one active registration per learner. After drop, withdrawal or ineligibility removal, fresh registration is allowed if eligible, without restoring priority.

**Alternatives and rationale:** Lifetime prohibition or conditional re-enrollment require historical tracking and additional rules. Fresh registration is simpler and consistent with BD-04/05.

**Tradeoff:** No abuse throttling or lifetime history. Verify fresh enrollment and fresh queue position (TC-17).

### BD-07 — Duplicate requests (AC-2, AC-5)
**Decision:** Duplicate enroll returns existing ENROLLED or WAITLISTED status (current queue position when waiting); repeated drop against no active registration returns NOT_REGISTERED. No mutation.

**Alternatives and rationale:** Rejecting duplicates is explicit but less retry-friendly; request idempotency keys require history and retention policy. Business-level idempotency suffices.

**Tradeoff:** A delayed drop replay after fresh re-enrollment can cancel the new registration; stronger request identity/versioning is future work. Verify retries and position preservation (TC-03/04/10/18).

### BD-08 — Request validation (AC-4, AC-5)
**Decision:** Null/blank learner ID is INVALID_REQUEST; unknown learner is LEARNER_NOT_FOUND; known learner failing prerequisite is INELIGIBLE for fresh registration. No arbitrary ID format. Existing registration status returned on duplicate enrollment; eligibility not required for cancellation.

**Alternatives and rationale:** Input-only validation misses unknown identities; comprehensive profile/identity validation is beyond scope. Validate input, existence and relevant business rule.

**Tradeoff:** Exact identifier normalization, error contract and handling missing records for an existing registration remain technical design questions. Verify invalid input, unknown learner and cancellation after prerequisite revocation (TC-07/09/11/12).

### BD-09 — No eligible waiter (AC-3, AC-4)
**Decision:** If the scan exhausts all waiters after removing confirmed ineligible learners, leave the seat available. No background retries or seat reservation.

**Rationale:** Direct consequence of BD-04; no additional policy needed. Verify empty queue and all-ineligible queue (TC-06/15).

### BD-10 — FIFO semantics (AC-2, AC-3, AC-6)
**Decision:** Order by successful atomic waitlist insertion, not original arrival timestamps. Preserve order on duplicate and withdrawal; fresh enrollment appends if full.

**Alternatives and rationale:** Strict external arrival ordering needs a sequencing mechanism; lock fairness alone does not guarantee it. Insertion order is sufficient and verifiable.

**Tradeoff:** Overlapping requests can be ordered differently from arrival. Verify FIFO and concurrency invariants (TC-05/13/14/16).

### BD-11 — Capacity (AC-1, AC-3, AC-5)
**Decision:** Positive capacity configured at initialization, immutable thereafter. Derive available seats from enrollment count; no separate mutable seat counter in fallback design. No artificial waitlist limit.

**Alternatives and rationale:** Dynamic capacity introduces promotion on increases and policy for decreases below occupancy. Candidate explicitly favors immutability and determinism.

**Tradeoff:** No capacity administration. An existing starter counter must be handled consistently rather than replaced without review. Verify boundaries and concurrency (TC-01/02/13/19).

### BD-12 — Registration window and lifecycle (scope)
**Decision:** Assume active registration window throughout execution. No date-dependent gates or scheduling.

**Alternatives and rationale:** Timestamp validation introduces additional rules and clock dependencies. Candidate prefers complete course lifecycle management in a larger platform (scheduled, open, closed, in progress, completed), but deliberately excludes it here. This is a future architectural preference, not a requirement for this slice.

**Tradeoff:** Broader platform must enforce lifecycle restrictions; service does not independently enforce them. Verify no unnecessary scheduling dependency in review.


Implementation and technical decisions are consolidated in DESIGN.md.
