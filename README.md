# Course Waitlist

A bounded Java 21 service for one Advanced Java offering. Eligible learners enroll or join a FIFO waitlist; dropping an enrolled learner promotes the earliest currently eligible waiter. No runtime dependencies, database, HTTP service or frontend.

## Getting started

Prerequisites: JDK 21 and Maven 3.9+ (for the JUnit runner). No database, server, credentials or environment variables are required.

Clone the repository (or extract the supplied ZIP) and open a terminal in the project root, where `pom.xml` is located. If using IntelliJ IDEA, open that folder as a Maven project and select JDK 21 as the project SDK.

Check the environment:

```sh
java -version
mvn -version
```

Ensure both commands report Java 21 as their runtime.

### 1. Build and run automated tests

```sh
mvn clean verify
```

Expected Maven summary: 11 tests, 0 failures, 0 errors, 0 skipped, and `BUILD SUCCESS`. The tests cover capacity, duplicate requests, FIFO promotion, prerequisites, withdrawal, invalid requests, rollback, concurrent operations and state isolation. In IntelliJ, you can also run `RegistrationTest` under `src/test/java/com/courseregistration`.

### 2. Run the functional demonstration

After building, execute:

```sh
java -cp target/classes com.courseregistration.cli.Demo
```

The demo runs a scripted scenario with one seat and three learners:

| Action                           | Expected result                                    |
| -------------------------------- | -------------------------------------------------- |
| A enrolls                        | ENROLLED                                           |
| B enrolls                        | WAITLISTED, position 1                             |
| C enrolls                        | WAITLISTED, position 2                             |
| B enrolls again                  | WAITLISTED, position 1, stateChanged=false         |
| B loses prerequisite eligibility | Updated learner snapshot                           |
| A drops                          | DROPPED; B removed, C promoted                     |
| Final snapshot                   | C enrolled, no waitlisted learners                 |
| Changelog                        | Six transitions; final three share an operation ID |

Repeated drops and invalid requests are covered by automated tests rather than this scripted demo. The demo requires no interactive input.

### 3. Run the concurrent demonstration

```sh
java -cp target/classes com.courseregistration.cli.Demo concurrent
```

Expected output:

```text
Concurrent registration: enrolled=10, waitlisted=90
```

100 eligible learners compete for 10 seats using virtual threads. Individual learner ordering depends on successful transaction order and can differ between runs; the final counts must remain the same.

In IntelliJ, run the `main` method of `Demo.java` without arguments for the functional demo, or set the program argument to `concurrent` for the concurrent demo.

### 4. Optional: repeat the automated tests

On macOS/Linux, run ten iterations to exercise concurrency repeatedly:

```sh
for i in $(seq 1 10); do
    echo "Test iteration $i"
    mvn -q test || exit 1
done
```

Repeated passing tests increase confidence but do not prove the absence of concurrency defects.

### 5. Alternative: verify without Maven

On macOS/Linux with JDK 21 only, run:

```sh
bash scripts/verify.sh
java -cp target/standalone/main com.courseregistration.cli.Demo
java -cp target/standalone/main com.courseregistration.cli.Demo concurrent
```

The script compiles the production code and runs the same 11 scenario methods as the JUnit adapter, using explicit assertions that are always enabled. This is not a Maven/JUnit execution. Use the standalone classpath shown above rather than `target/classes` when building with this script.

For troubleshooting, confirm that `java`, `javac` and Maven use JDK 21, that dependencies can be downloaded on the first Maven build, and that commands are executed from the project root.

## Policy

Core Java completion is required at enrollment and promotion. An authoritative in-memory learner record is consulted, never a client-supplied eligibility flag. Confirmed ineligible waiters encountered during promotion are removed; a technical verification failure aborts the complete drop. Existing registrations are not proactively revoked. Duplicate enrollment returns the current registration, and duplicate drops return NOT_REGISTERED. A learner may reapply after removal with a new registration ID and queue priority. Registration is assumed open.

## Documentation and evidence

- [Design specification](docs/DESIGN.md)
- [Requirements](docs/REQUIREMENTS.md) and [business decision history](docs/BUSINESS-DECISIONS.md)
- [AI usage record](docs/AI-USAGE.md)
- [Verification and limitations](docs/VERIFICATION.md)

Observed in the assembly environment: Java 21 compilation, 11 grouped verification scenarios, five additional complete runs, two CLI modes, and a mutation check detecting disabled promotion eligibility. Maven was unavailable in the assembly environment. The candidate subsequently reported satisfactory local Maven verification; raw local output and detailed independent review evidence were not supplied.

No starter project was supplied in the available conversation materials; this uses the assessment's in-memory fallback. No production deployment or durability is claimed.

## Additional verification evidence

On 2026-12-03, the assistant recompiled the packaged source and passed all 11 standalone scenario groups, ten additional full suite runs, and both CLI demos. See [the latest execution log](docs/reverification-output.txt). The candidate subsequently confirmed satisfactory local Maven verification on 2026-12-03. See [AI-USAGE.md](docs/AI-USAGE.md) and [VERIFICATION.md](docs/VERIFICATION.md) for the distinction between candidate-reported results and assistant-executed evidence.
