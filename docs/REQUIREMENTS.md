# Course Waitlist — Requirements

Status: agreed business baseline; implementation assembled and standalone verification executed. Source: Focused AI-Assisted Engineering Assessment: Course Waitlist, pp. 1–2. This document paraphrases the assessment and records our derived requirements separately. If a starter project is supplied, its interfaces, model and persistence conventions take precedence over fallback implementation choices.

## Scope

One Advanced Java offering; enrollment, cancellation and FIFO promotion only. Registration is assumed open. No frontend, course catalog, payments, identity integration, multi-term registration, deployment, new database (unless required by starter), configurable policy engine or separate implementation scenarios. No proactive eligibility monitoring, prerequisite administration, capacity modification or course lifecycle management.

## Functional requirements

| ID | Requirement | Basis |
|---|---|---|
| FR-01 | Support one Advanced Java offering. | Scope, BD-01 |
| FR-02 | Capacity is positive, configured initially and fixed. | BD-11 |
| FR-03 | Registration workflow is course-independent. | Agreed design |
| FR-04 | Eligibility policy is loosely coupled; Core Java completion required, obtained from trusted records. | BD-01/02 |
| FR-05 | Enroll eligible, unregistered learner when a seat is available. | AC-1 |
| FR-06 | Append eligible, unregistered learner to waitlist when full. | AC-2 |
| FR-07 | Prevent duplicate enrollment. | AC-2 |
| FR-08 | Prevent duplicate waitlist entries. | AC-2 |
| FR-09 | Duplicate enrollment returns current status and queue position where applicable; no reorder. | BD-07 |
| FR-10 | Drop an enrolled learner; also permit voluntary waitlist withdrawal. | AC-3, BD-05 |
| FR-11 | Enrolled drop releases exactly one seat; waitlist withdrawal releases none. | AC-3, BD-05 |
| FR-12 | Promote earliest eligible learner in successful insertion order. | AC-3, BD-10 |
| FR-13 | Revalidate current eligibility at promotion. | AC-4, BD-03 |
| FR-14 | Remove promoted learners and confirmed ineligible candidates encountered during promotion from waitlist. | BD-04 |
| FR-15 | Reject ineligible new registrations; never promote a confirmed ineligible learner. | AC-4 |
| FR-16 | Invalid and repeated requests leave state unchanged. | AC-5 |
| FR-17 | Return clear outcomes: invalid input, unknown learner, ineligible, enrolled, waitlisted, dropped/withdrawn or not registered. Exact API in DESIGN.md. | BD-07/08 |
| FR-18 | Permit fresh registration after cancellation or removal, subject to current eligibility; no restored priority. | BD-06 |
| FR-19 | If no eligible waitlisted learner remains after successful promotion scan, leave seat vacant. | BD-09 |
| FR-20 | Cancellation does not require prerequisite eligibility. | BD-08 |
| FR-21 | Assume active registration window; no time-based gates. | BD-12 |

## Invariants

- 0 <= enrolled count <= capacity; available seats = capacity minus enrolled count.
- Each learner has at most one active registration; enrollment and waitlist membership are disjoint and individually unique.
- Eligibility is required at admission and promotion, not continuously thereafter.
- FIFO is successful insertion order; duplicate requests and withdrawal preserve relative ordering.
- A successful enrolled drop coordinates seat release and promotion atomically; no new enrollment can bypass an eligible waiter during that operation.
- After a successful operation, a vacant seat must not coexist with a nonempty waitlist (assuming consistent initial state and successful eligibility reads).
- Invalid requests and repeated drops against inactive registrations do not mutate state.
- A verification failure is not confirmed ineligibility; failure handling must preserve consistent state.

## Acceptance criteria and planned verification

| AC | Assessment requirement (summary) | Planned evidence |
|---|---|---|
| 1 | Eligible learner enrolls with capacity | TC-01 eligible enrollment; TC-07 prerequisite failure |
| 2 | Full course waitlists eligible learner once; no duplicates | TC-02 full; TC-03 duplicate enrolled; TC-04 duplicate waiter |
| 3 | Drop promotes earliest eligible | TC-05 FIFO; TC-06 empty waitlist; TC-08 skip/remove ineligible head |
| 4 | No ineligible enrollment/promotion; consistent policy | TC-07; TC-08; TC-15 all waiters ineligible |
| 5 | Invalid and repeated drops have clear outcomes and preserve state | TC-09 unknown/nonregistered drop; TC-10 repeat; TC-11 invalid enrollment; TC-12 invalid drop |
| 6 | Focused automated tests; preserve starter locking/transactions and test concurrency where practical | Above tests; TC-13 concurrent last seat; TC-14 drop/enroll race (conditional on concurrency design) |
| 7 | AI usage record with decisions and verification | AI-USAGE.md and actual review/test evidence |

Additional planned tests: TC-16 withdraw middle waiter; TC-17 fresh re-enrollment; TC-18 current position on retry; TC-19 invalid capacity; TC-20 eligibility lookup failure without partial mutation; TC-21 concurrent duplicate enrollment and concurrent drops if supported. All are pending; actual test method names and results will replace these plans after implementation.

## Deliverables

Runnable code and focused tests, proportionate design specification, AI prompt/use record with verification evidence, setup/run/test commands, limitations and follow-up risks. Suggested assessment timebox: 7–8 hours. Starter project and referenced Course-Registration-Rubric-Score.md have not been supplied in this conversation; confirm their availability before implementation.
