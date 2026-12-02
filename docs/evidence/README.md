# Todo List — collected evidence

December 2, 2026. Base `202187074dfc351d127b2658246ddd3697acfef2`, dirty=true during collection. Added verification tools only; application logic and dependencies unchanged. Existing untracked backend Dockerfile/.dockerignore were preserved and excluded from the evidence commit. They were not audited as completed packaging work.

## Reproduce

From the repository root with JDK 26 and the Maven wrapper:

```powershell
./backend/mvnw.cmd -f backend/pom.xml test
./backend/mvnw.cmd -f backend/pom.xml -DskipTests package
powershell -NoProfile -ExecutionPolicy Bypass -File tools/check-restart.ps1 -JavaHome 'C:\path\to\jdk-26'
```

IntelliJ can run `TaskEvidenceTest` and the existing suite directly. Maven timing output is under **backend/measurement-results/todo-baseline-01.json**; an IDE may use a different working directory. The Windows restart runner writes **measurement-results/restart-evidence.json** at the repo root. The archive beside this README retains the reviewed outputs, JUnit XML and source hashes. Preserve old reports before rerunning.

## Verified behavior

**14 JUnit methods pass, zero failures/errors/skips:** seven pre-existing tests and seven newly added methods. Several methods assert multiple related cases; this is not 14 distinct end-to-end workflows or a coverage percentage.

- Existing create/list/full-update/delete flow, initial OPEN status, priority/status enums and missing-task rejection continue to pass.
- Persisted UUID, due date and lifecycle timestamps checked through independent repository reloads. Changed updates preserve created time and advance updated time; a no-op update leaves the persisted updated timestamp unchanged in this JPA configuration. Description can be cleared via a full update.
- Missing required fields, blank title, malformed date/priority/JSON and invalid UUID are rejected. Validation responses carry field errors; malformed input uses the existing error shape. Invalid full updates do not partially mutate stored fields/timestamps. Repeated deletion and missing-ID update/delete return 404. The suite does not certify every generic 404 body's shape or every invalid input.
- **200 successful CRUD timing samples validated** (50 each) with persisted-state checks after mutations and expected list count after reads.
- A real loopback HTTP run creates one task, confirms it is retrievable, stops only the harness-owned JVM, restarts a new JVM with the same named in-memory H2 URL and finds **zero tasks**. Initial count zero, create status 201, before restart one, after restart zero. This establishes the in-memory storage boundary, not durable persistence. Processes are abruptly stopped, not gracefully shut down.
- Backend jar packaging succeeds. This does not imply a Docker/Compose or browser result.

## Local CRUD baseline

| Operation | Samples | Median ms | p95 ms | Hibernate prepared statements/request |
| --- | --- | --- | --- | --- |
| Create | 50 | 3.00 | 4.08 | 1 |
| List | 50 | 4.55 | 5.84 | 1 |
| Update | 50 | 3.17 | 4.83 | 2 |
| Delete | 50 | 1.37 | 2.19 | 2 |

Rounded values; raw JSON is authoritative. Full Spring Boot test context, MockMvc, real JPA and isolated H2 2.4.240, JDK26.0.1 on Windows. Five excluded warmups per operation. Create starts with 25 tasks before warmups and ends with 80. List/update use 80 tasks. Delete starts with 135 after adding 55 separate deletion fixtures and ends with 80. Listing is unpaginated; this tiny fixture does not establish a capacity limit.

`System.nanoTime` measures MockMvc dispatch, validation, service/transaction/database work and response serialization. Context startup, fixture setup, later JSON parsing and independent repository verification are excluded. This is not network/deployed/browser timing. Hibernate statistics are enabled in the test context, with their possible overhead. Prepared-statement deltas are not network round trips or transaction counts; later fixture/assertion SQL is excluded. No before/after optimization percentage or production throughput claim.

The separate restart runner uses an actual jar/Tomcat HTTP server, but its result is a storage correctness observation, not a timing benchmark. The initial runner's PowerShell empty-array counting error was corrected before accepting restart results; the superseded failed harness output remains only in ignored local files, not as an app defect.

## Optional remaining evidence

- Frontend form/error retention, selected-task state, repeated clicks and refresh during mutations.
- Browser-timezone date behavior; backend LocalDate round-trip alone does not verify it.
- Full missing-task production error-body matrix and broader input lengths/constraints.
- Docker/Compose verification, including reviewing the user's pre-existing untracked packaging files separately.
- Larger task counts, repeat runs, network/deployed measurements or real persistence as separately scoped work.
- Reviewed live KB/context ingestion remains separate. No real users, durable saves, merge or deployment is claimed.
