# Contribution Record

This record lists what each member did, with their pull requests and commits.
It is checked against GitHub **Insights → Contributors** and the pull request
list, and is updated whenever a member's PR is merged.

Last updated: 2026-11-29

## Members and roles

| Member | Name (GitHub) | Role | Branch | Status |
|---|---|---|---|---|
| 1 | Kağan Şahin (`KaganxSahin`) | Validation + Parameterized Test + README | `feat/validation` | Merged (#6) |
| 2 | Samed Tevin (`samedTevin`) | Eligibility & Prerequisites + Decision Table + Test Design | `feat/eligibility` | Merged (#4, #12) |
| 3 | Doğukan Süme (`CoderRoninn`) | Capacity & Duplicate + Exception Assertion + Coverage | `feat/enrollment` | Merged (#7, #10) |
| 4 | Deniz Eren Gençtürk (`erengc`) | Course Withdrawal + Regression Test + Contribution Record | `feat/withdrawal` | Merged (#5, #9) |
| 5 (leader) | Ali Yekta Dalkılıç (`FlandSako55`) | Waitlist & Promotion + CFG & Basis Paths + Integration | `feat/waitlist` | Merged (#8, #11) |

## Pull requests

| PR | Author | Title | Result |
|---|---|---|---|
| #1 | FlandSako55 | Add Java 17 course registration project skeleton | Closed without merge |
| #2 | FlandSako55 (Ali Yekta Dalkılıç) | Setup/skeleton | Merged 2026-11-24 |
| #3 | FlandSako55 (Ali Yekta Dalkılıç) | Readme biraz daha iyi oldu | Merged 2026-11-25 |
| #4 | samedTevin (Samed Tevin) | Implement EligibilityService, JUnit 5 tests, decision table, and test design | Merged 2026-11-26 |
| #5 | erengc (Deniz Eren Gençtürk) | Implement WithdrawalService, JUnit 5 tests, regression report, and contribution record | Merged 2026-11-28 (merge commit) |
| #6 | KaganxSahin (Kağan Şahin) | Implement registration input validation and parameterized tests | Merged 2026-11-29 (squash) |
| #7 | CoderRoninn (Doğukan Süme) | Implement enrollment service and tests | Merged 2026-11-29 (merge commit) |
| #8 | FlandSako55 (Ali Yekta Dalkılıç) | Feat/waitlist | Merged 2026-11-29 (merge commit) |
| #9 | erengc (Deniz Eren Gençtürk) | Update contribution record and add Member 4 test list | Merged 2026-11-29 (merge commit) |
| #10 | CoderRoninn (Doğukan Süme) | Add final JaCoCo coverage report | Merged 2026-11-29 (merge commit) |
| #11 | FlandSako55 (Ali Yekta Dalkılıç) | docs: add JUnit run results | Merged 2026-11-29 (squash) |
| #12 | samedTevin (Samed Tevin) | Complete Member 1 and Member 3 test lists and rule mappings | Merged 2026-11-29 (squash) |

## Work by member

### Project setup — Ali Yekta Dalkılıç (`FlandSako55`)

- Created the repository, the Maven project (`pom.xml`, JUnit 5, JaCoCo),
  the model classes (`Student`, `Course`, `EnrollmentStatus`),
  `RegistrationSystem`, the service skeletons and the example test
  `CourseTest` (PR #2, commit `37ff49e`).
- Wrote the README with the task split and the Git workflow
  (PR #3, commit `5f2ac16`).

### Member 1 — Kağan Şahin (`KaganxSahin`)

- Implemented `ValidationService` (`isValidStudentId`, `isValidCourseCode`).
- Wrote `ValidationServiceTest` (6 parameterized behavior tests +
  `facadeProvidesService`, 35 runs).
- Rewrote the README (setup, team responsibilities, shared rules).
- PR #6, squash-merged as commit `cf04b3d`.

### Member 2 — Samed Tevin (`samedTevin`)

- Implemented `EligibilityService` (`isEligible`, `hasMetPrerequisites`).
- Wrote `EligibilityServiceTest` (5 test methods, 7 runs with the
  parameterized test).
- Wrote `docs/decision-table.md` and `docs/test-design.md`.
- Completed the Member 1 and Member 3 test lists and the suite-wide summary
  in `docs/test-design.md`, and mapped every decision table rule to its
  test methods.
- PR #4, commit `063f558`.
- PR #12, squash-merged as commit `2d21d95`.

### Member 3 — Doğukan Süme (`CoderRoninn`)

- Implemented `EnrollmentService` (`hasCapacity`, `enroll`), with the
  duplicate check done by student ID.
- Wrote `EnrollmentServiceTest` (7 behavior tests + `facadeProvidesService`,
  10 runs with the parameterized test).
- Added the final JaCoCo coverage report in `docs/coverage/` (all 86 tests
  pass; 98.68% line and 100% branch coverage in total, 100% line and
  branch for every service and `RegistrationSystem`).
- PR #7, merge commit `11811cc`, commits:

| Commit | Message |
|---|---|
| `091b845` | Implement enrollment service |
| `4ebcdb8` | Add enrollment service tests |

- PR #10, merge commit `9352c66`, commit:

| Commit | Message |
|---|---|
| `17ff9ff` | docs: add JaCoCo coverage report |

### Member 4 — Deniz Eren Gençtürk (`erengc`)

- Implemented `WithdrawalService.withdraw`: finds the enrolled student by
  student ID, removes them from the course and removes the course from the
  student.
- Wrote `WithdrawalServiceTest` (7 behavior tests + `facadeProvidesService`).
  JaCoCo: 100% line and 100% branch coverage for `WithdrawalService`.
- Ran two regression cycles (defect → FAIL → fix → PASS) and documented
  them in `docs/regression.md`.
- Wrote this contribution record and the Member 4 test list in
  `docs/test-design.md` (updated in PR #9).
- PR #5, branch `feat/withdrawal`, merge commit `451afdb`, commits:

| Commit | Message |
|---|---|
| `2f147f9` | Implement WithdrawalService and JUnit 5 tests |
| `5fbf96f` | Regression 1: introduce defect (remove withdrawFromCourse call) |
| `ac01264` | Regression 1: fix defect (restore withdrawFromCourse call) |
| `4a43707` | Regression 2: introduce defect (remove parameter object instead of listed student) |
| `931841a` | Regression 2: fix defect (remove the student found by id) |
| `0909426` | Add regression report and contribution record |
| `48bd01b` | Add PR #5 to contribution record |

- PR #9, merge commit `e8debd3`, commits:

| Commit | Message |
|---|---|
| `a102efc` | Add Member 4 test list to test design |
| `5348eff` | Update contribution record with PRs #6, #7 and #8 |
| `9d80d5b` | Add PR #9 to contribution record |

### Member 5 (leader) — Ali Yekta Dalkılıç (`FlandSako55`)

- Implemented `WaitlistService` (`addToWaitlist`, `promoteNextStudent`).
- Wrote `WaitlistServiceTest` (12 behavior tests + `facadeProvidesService`)
  and the integration tests `RegistrationSystemTest` (8 tests).
- Wrote `docs/cfg-basis-paths.md` with the control-flow graph of
  `promoteNextStudent` (`V(G) = 6`, six basis paths, each with a test).
- Added the Member 5 test list to `docs/test-design.md` and test names to
  the decision table rule mapping.
- Ran the full suite and added the JUnit run results to
  `docs/test-results/` (86 tests, 0 failures, 0 errors, with the Surefire
  summaries).
- PR #8, merge commit `08fbbff`, commits:

| Commit | Message |
|---|---|
| `a832c7d` | feat(waitlist): implement WaitlistService and unit tests |
| `2ce6940` | docs(waitlist): add CFG and basis path analysis for promoteNextStudent |
| `dec7396` | test(integration): add RegistrationSystemTest end-to-end tests |
| `6a54cb2` | docs(test-design): update Member 5 test list and decision table mapping |
| `d9e942d` | docs(cfg): add CFG image and McCabe baseline paths |

- PR #11, squash-merged as commit `82033cb`.
