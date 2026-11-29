# Test Design Document — Course Registration System

## 1. Testing Strategy Overview

Each service in our Course Registration System solves a different type of problem, so we selected the testing technique that best catches bugs in each module:

| Member | Service | Testing Techniques Used | Why We Chose Them |
|---|---|---|---|
| **1** | `ValidationService` | Equivalence Partitioning (EP), Boundary Value Analysis (BVA), Parameterized Testing | ID and course code rules have strict length and character limits (e.g., 8, 9, 10 digits), which fit data-driven `@ParameterizedTest` tables cleanly. |
| **2** | `EligibilityService` | Decision Table Testing, Boundary Value Analysis (BVA), Equivalence Partitioning (EP), Exception Testing | Eligibility combines three boolean rules (`active`, `prerequisites`, `credit limit`) and a numerical limit (`<= maxCredits`) where off-by-one (`<` vs `<=`) bugs often happen. |
| **3** | `EnrollmentService` | Boundary Value Analysis (BVA), Exception Assertions, Duplicate & State Checks, JaCoCo Coverage | Enrollment depends on seat limits (`0`, `max - 1`, `max`, `max + 1`) and must never modify lists when a request is `REJECTED`. |
| **4** | `WithdrawalService` | Equivalence Partitioning (EP), ID-based Matching, Regression Testing | Dropping a course updates both `Course` and `Student` by `studentId`, making it ideal for demonstrating how a regression test catches a missing state update. |
| **5** | `WaitlistService` & `RegistrationSystem` | White-Box Control-Flow Graph (CFG) & Basis Path Testing, Integration Testing | `promoteNextStudent` uses a loop with multiple `if` checks (seat check, queue order, eligibility), so basis path testing guarantees every independent path is covered. |

---

## 2. Test Design by Module

### 2.1 Member 1 — `ValidationService` (`ValidationServiceTest`)

* **Techniques:** Equivalence Partitioning, Boundary Value Analysis, `@ParameterizedTest` (`@CsvSource`, `@NullAndEmptySource`).
* **Target Inputs:** Valid 9-digit ASCII student IDs vs. 8/10 digits, letters, spaces, `null`, and empty strings; valid course codes (`2–4` uppercase ASCII letters + `3` digits) vs. wrong lengths, lowercase/non-ASCII characters, `null`, and empty strings.

#### Test Case List (6 Parameterized Test Methods — 34 Invocations + `facadeProvidesService`)

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **VA-01** | `checksStudentIdLengthAndLeadingZeros` | BVA (`8, 9, 10`) & EP — `@ParameterizedTest` (4 runs) | `"20241234"` (`8` digits), `"202412345"` (`9` digits), `"2024123456"` (`10` digits), `"000000001"` (leading zeros) | `false, true, false, true` | Verifies exact 9-digit boundaries (`8` and `10` rejected) and confirms leading zeros are valid ASCII digits. |
| **VA-02** | `rejectsStudentIdsWithInvalidCharacters` | EP — Invalid Characters (`@ParameterizedTest`, 7 runs) | `"20241234a"`, `"20241234٣"` (Unicode digit), leading/trailing/internal spaces, blanks, newline | `false` for all 7 | Ensures `[0-9]{9}` rejects letters, non-ASCII digits (`٣` matched by `\d`), and untrimmed whitespace. |
| **VA-03** | `rejectsMissingStudentIds` | EP — Null & Empty (`@NullAndEmptySource`, 2 runs) | `null`, `""` | `false` for both | Confirms missing student IDs safely return `false` without throwing `NullPointerException`. |
| **VA-04** | `checksCourseCodeLengthBoundaries` | BVA (`1/2/4/5` letters, `2/3/4` digits) — `@ParameterizedTest` (7 runs) | `"S431"`, `"CS101"`, `"SWE431"`, `"MATH201"`, `"SWEXY431"`, `"SWE43"`, `"SWE4310"` | `true` for 2–4 letters + 3 digits; `false` outside | Tests exact prefix (`2–4` letters) and suffix (`3` digits) boundaries to catch off-by-one quantifier bugs. |
| **VA-05** | `rejectsCourseCodesWithInvalidCharacters` | EP — Invalid Format & Characters (`@ParameterizedTest`, 12 runs) | `"swe431"`, `"SwE431"`, `"ŞWE431"`, `"SWE43٣"`, `"SW1431"`, `"xSWE431"`, `"SWE431x"`, spaces, blanks, newline | `false` for all 12 | Confirms full-string ASCII matching rejects lowercase, Turkish/Unicode characters, and extra prefixes/suffixes. |
| **VA-06** | `rejectsMissingCourseCodes` | EP — Null & Empty (`@NullAndEmptySource`, 2 runs) | `null`, `""` | `false` for both | Ensures `null` and empty course codes safely return `false`. |

---

### 2.2 Member 2 — `EligibilityService` (`EligibilityServiceTest`)

* **Techniques:** Decision Table Testing (see [decision-table.md](decision-table.md)), Boundary Value Analysis (`-1`, `0`, `maxCredits`, `maxCredits + 1`), Equivalence Partitioning, and `assertThrows` exception checks.

#### Test Case List (5 Core Test Methods — 7 Invocations)

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **EL-01** | `eligibleWhenAllConditionsHold` | Decision Table (E1) & EP — Valid | Active student (`max = 30`), completed `{SWE201, SWE301}` (`15` cr) + course with `0` prerequisites | `true` | Verifies normal approval when all three conditions hold, both with and without prerequisites. |
| **EL-02** | `inactiveStudentIsIneligible` | Decision Table (E2) — Invalid | Inactive student (`active = false`), prereqs met, `currentCredits = 12` | `false`; lists unchanged | Isolates `isActive()`: even with valid credits and prerequisites, an inactive student must be rejected. |
| **EL-03** | `missingPrerequisiteIsIneligible` | Decision Table (E3) & EP — Invalid | Completed `{SWE201}`, currently enrolled in `{SWE301}` (not finished) | `false` | Proves that taking a prerequisite right now (`enrolledCourses`) does not count as completing it (`completedCourses`). |
| **EL-04** | `checksCreditLimitBoundaries` | Decision Table (E1/E4), BVA & `@ParameterizedTest` | `currentCredits` = `0` (`3 <= 30`), `27` (`30 == 30`), `28` (`31 > 30`) | `true, true, false`; lists unchanged | Catches off-by-one bugs (`<` written instead of `<=`) right at `maxCredits = 30` and rejects `max + 1`. |
| **EL-05** | `throwsForNullOrNegativeInputs` | Exception & BVA (`-1`) — Invalid | `null` student, `null` course, `currentCredits = -1` | `IllegalArgumentException` | Protects both service methods from `null` references and negative credit values (`-1` just below `0`). |

---

### 2.3 Member 3 — `EnrollmentService` (`EnrollmentServiceTest`)

* **Techniques:** Boundary Value Analysis (`0`, `max - 1`, `max`, `max + 1`), Duplicate Check by `studentId`, Exception Assertions, State Check on `REJECTED`.

#### Test Case List (7 Behavior Tests — 9 Invocations + `facadeProvidesService`)

Fixture: course `SWE431` (`credits = 3`, `cap = 2`); active student `ali` (`202412345`, `max = 30`).

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **EN-01** | `checksCapacityAtBoundaryCounts` | BVA (`max - 1, max, max + 1`) — `@ParameterizedTest` (3 runs) | Course (`cap = 2`) with `1`, `2`, and `3` enrolled students | `true, false, false` | Verifies `hasCapacity` across `max - 1`, `max`, and `max + 1` boundaries to catch `<` vs. `<=` bugs. |
| **EN-02** | `zeroCapacityCourseHasNoCapacity` | BVA (`capacity = 0`) — Invalid | Empty course with `capacity = 0` | `false` | Confirms a zero-seat course never reports free capacity even when no students are enrolled. |
| **EN-03** | `enrollsStudentAndUpdatesCourseAndStudent` | EP — Valid & Dual State Check (`max - 1`) | Course (`cap = 2`) with `ayse` enrolled; enroll `ali` | `ENROLLED`; `ali` added to both course roster (`size = 2`) and `ali.enrolledCourses` | Verifies successful enrollment updates both `Course` and `Student` records when taking the last free seat. |
| **EN-04** | `rejectsEnrollmentWhenCourseIsFullWithoutChanges` | BVA (`max`) & State Check — Invalid | Full course (`2 / 2` enrolled); enroll `ali` | `REJECTED`; roster stays `2`, `ali.enrolledCourses` stays empty | Ensures full-course enrollment returns `REJECTED` (without throwing) and leaves state untouched. |
| **EN-05** | `rejectsStudentAlreadyEnrolledByIdWithoutChanges` | ID-based Duplicate & State Check | Separate `Student` with `ali`'s ID already enrolled; `ali` (enrolled in `CS101`) calls `enroll` | `REJECTED`; roster stays `1`, `ali` keeps only `CS101` | Verifies duplicate check matches by `studentId` rather than object reference, with zero side effects. |
| **EN-06** | `rejectsStudentAlreadyWaitlistedByIdWithoutChanges` | ID-based Duplicate & State Check | Separate `Student` with `ali`'s ID already waitlisted; `ali` (enrolled in `CS101`) calls `enroll` | `REJECTED`; enrolled list empty, waitlist stays `1`, `ali` keeps only `CS101` | Prevents waitlisted students from bypassing the queue via direct `enroll`, leaving all lists unchanged. |
| **EN-07** | `throwsForNullArguments` | Exception Assertion | `hasCapacity(null)`, `enroll(null, course)`, `enroll(ali, null)` | `IllegalArgumentException` in all 3 cases | Enforces null-safety contract across both public methods of `EnrollmentService`. |

---

### 2.4 Member 4 — `WithdrawalService` (`WithdrawalServiceTest`)

* **Techniques:** Equivalence Partitioning, Removal by `studentId` (different object instance), Exception Assertions, Regression Testing (`docs/regression.md`).

#### Test Case List (7 Behavior Tests + `facadeProvidesService`)

Fixture: course `SWE431` (`cap = 2`); `ali` (`202412345`) is enrolled, on both the course list and his own `enrolledCourses`.

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **WD-01** | `withdrawRemovesStudentFromCourse` | EP — Valid | Withdraw enrolled `ali` | `true`; `ali` is no longer in the course list, list is empty | Checks the course side of the withdrawal. |
| **WD-02** | `withdrawRemovesCourseFromStudent` | EP — Valid & Regression | Withdraw enrolled `ali` | `true`; `SWE431` removed from `ali`'s `enrolledCourses` | Checks the student side, so the two records stay in sync. Caught Regression 1. |
| **WD-03** | `withdrawFindsStudentByIdNotByObject` | ID-based Matching & Regression | A new `Student` object with `ali`'s ID `202412345` | `true`; the ID is no longer enrolled, the new object's `enrolledCourses` is empty | `Student` has no `equals`, so the listed student must be found by ID, not by object. Caught Regression 1 and Regression 2. |
| **WD-04** | `notEnrolledStudentReturnsFalseWithoutChanges` | EP — Invalid & State Check | `ayse` (`202400001`, enrolled only in `CS101`); a student with a `null` ID | `false` for both; course list still has `ali`, `ayse` still has only `CS101` | A failed withdrawal must not change the course or the student. |
| **WD-05** | `withdrawLeavesOtherStudentsEnrolled` | EP — Valid & State Check | `ali` and `ayse` enrolled, withdraw `ali` | `true`; `ayse` stays enrolled on both sides, list size `1` | Only the requested student may be removed. |
| **WD-06** | `withdrawDoesNotPromoteFromWaitlist` | Responsibility Separation | `mehmet` waitlisted; withdraw `mehmet`, then `ali` | `false` for `mehmet`, `true` for `ali`; `mehmet` still waitlisted and not enrolled | A waitlisted student is not enrolled, and withdrawal does not promote anyone (`promoteNextStudent` does that). |
| **WD-07** | `throwsForNullArguments` | Exception Assertion | `null` student, `null` course | `IllegalArgumentException`; `ali` still enrolled | Protects `withdraw` from `null` arguments without changing state. |

JaCoCo reports 100% line and 100% branch coverage for `WithdrawalService`. The two regression cycles that these tests caught are described in [regression.md](regression.md).

---

### 2.5 Member 5 — `WaitlistService` & `RegistrationSystem` (`WaitlistServiceTest`, `RegistrationSystemTest`)

* **Techniques:** Control-Flow Graph (CFG) & McCabe Basis Path Testing (`docs/cfg-basis-paths.md`), FIFO Queue & Duplicate Checks, End-to-End Integration Testing.

#### Test Case List (`WaitlistServiceTest` — 12 Behavior Tests + `facadeProvidesService`)

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **WL-01** | `addsStudentToWaitlistWhenCourseIsFull` | EP — Valid Waitlist | Full course (`cap = 1`), new student `ali` | `WAITLISTED`; `ali` in waitlist, `enrolledCourses` unchanged | Verifies waitlisting succeeds when full without enrolling the student. |
| **WL-02** | `rejectsAddToWaitlistWhenCourseHasCapacity` | EP — Invalid Waitlist | Open course (`cap = 2`), `ali` | `REJECTED`; waitlist remains empty | Ensures students cannot be waitlisted when seats are available. |
| **WL-03** | `rejectsAddToWaitlistWhenStudentAlreadyEnrolledById` | ID-based Duplicate Check | Full course with `enrolledStudent`, new `Student` with same ID | `REJECTED`; waitlist unchanged | Verifies duplicate check uses `studentId` rather than object reference. |
| **WL-04** | `rejectsAddToWaitlistWhenStudentAlreadyWaitlistedById` | ID-based Duplicate Check | Full course with `ali` waitlisted, new `Student` with `ali`'s ID | `REJECTED`; waitlist size stays `1` | Prevents the same student from occupying multiple waitlist slots. |
| **WL-05** | `preservesFifoOrderWhenAddingMultipleStudents` | FIFO Queue Order | `ali`, `ayse`, `mehmet` added sequentially | `WAITLISTED` for all 3; `pollWaitlist` returns `ali`, `ayse`, `mehmet` | Confirms first-in, first-out ordering of the waitlist. |
| **WL-06** | `promoteReturnsNullWithoutTouchingQueueWhenNoCapacity` | Basis Path P2 | Full course (`cap = 1`), `ali` in waitlist | `null`; `ali` remains in waitlist | Verifies promotion does not consume the queue when no seat is free. |
| **WL-07** | `promoteReturnsNullWhenWaitlistIsEmpty` | Basis Path P3 | Open course (`cap = 2`), empty waitlist | `null`; enrolled list empty | Covers the empty-queue exit path of the `while` loop. |
| **WL-08** | `promoteEnrollsFirstEligibleCandidateAndUpdatesBothRecords` | Basis Path P6 | Open course, `[ali, ayse]` waitlisted, `s -> true` | Returns `ali`; `ali` enrolled on both sides, `ayse` stays waitlisted | Verifies happy-path promotion updates both `Course` and `Student`. |
| **WL-09** | `promoteSkipsIneligibleCandidateAndPromotesNext` | Basis Path P5 | Open course, `[ali, ayse]` waitlisted, `s -> s == ayse` | Returns `ayse`; `ali` removed & not enrolled, `ayse` enrolled | Verifies ineligible candidates are discarded and the next eligible one is promoted. |
| **WL-10** | `promoteSkipsAlreadyEnrolledCandidateById` | Basis Path P4 | Open course with `enrolledStudent`, `[duplicateEnrolled, ali]` waitlisted | Returns `ali`; `duplicateEnrolled` skipped | Ensures already-enrolled IDs in the queue are skipped without error. |
| **WL-11** | `promoteReturnsNullAndEmptiesQueueWhenNoEligibleCandidate` | Loop Exhaustion | Open course, `[ali, ayse]` waitlisted, `s -> false` | `null`; waitlist is empty | Confirms all ineligible candidates are drained before returning `null`. |
| **WL-12** | `throwsForNullArguments` | Basis Path P1 & Exception | `null` student/course in `addToWaitlist`; `null` course/predicate in `promoteNextStudent` | `IllegalArgumentException` | Protects both methods from `null` arguments. |

#### Integration Test Case List (`RegistrationSystemTest` — 8 End-to-End Tests)

| ID | Test Method | Technique & Type | Inputs | Expected Result | Why We Chose This Test (Justification) |
|---|---|---|---|---|---|
| **INT-01** | `registersEligibleStudentWhenCourseHasCapacity` | Integration — Happy Path | Valid active student, open course, `12` credits | `ENROLLED`; both records updated | Verifies `Validation`, `Eligibility`, and `Enrollment` work together. |
| **INT-02** | `waitlistsSecondStudentWhenCourseIsFull` | Integration — Waitlist (R8) | Course (`cap = 1`), `ali` then `ayse` | `ENROLLED` then `WAITLISTED`; `ayse` in waitlist only | Verifies `RegistrationSystem.register` delegates to `WaitlistService` when full. |
| **INT-03** | `rejectsInvalidStudentIdAndInvalidCourseCode` | Integration — Decision Table (R1, R2) | Invalid student ID `"12345"`, invalid course code `"swe431"` | `REJECTED`; no state changes | Confirms format validation blocks registration before eligibility/enrollment. |
| **INT-04** | `rejectsInactiveMissingPrerequisiteAndOverCreditLimit` | Integration — Eligibility (R3–R5) | Inactive student, missing prereq, `28 + 3 > 30` credits | `REJECTED`; no state changes | Confirms `EligibilityService` rejections propagate through `RegistrationSystem`. |
| **INT-05** | `rejectsDuplicateRegistrationForSameStudent` | Integration — Duplicate (R6) | `ali` registers twice for same course | `ENROLLED` then `REJECTED`; no duplicate entry | Confirms duplicate registration is rejected end-to-end. |
| **INT-06** | `fullFlowRegisterWaitlistWithdrawAndPromote` | Integration — Full Lifecycle | `register(ali)` → `register(ayse)` → `withdraw(ali)` → `promoteNextStudent` | `ayse` promoted; `ali` removed, `ayse` enrolled | Tests the complete registration, waitlist, withdrawal, and promotion lifecycle. |
| **INT-07** | `promoteNextStudentUsesCreditLookupToSkipIneligibleCandidate` | Integration — Credit Lookup | `ayse` (`29` cr) then `mehmet` (`15` cr) waitlisted | `ayse` skipped, `mehmet` promoted | Verifies `ToIntFunction` credit lookup integrates with `EligibilityService`. |
| **INT-08** | `throwsForNullOrNegativeArguments` | Integration — Exception | `null` args or `-1` credits in `register` / `promoteNextStudent` | `IllegalArgumentException` | Verifies facade-level argument guards. |

---

## 3. Suite-Wide Summary

Running `mvn clean test` executes **86 distinct JUnit 5 test invocations** across 7 test classes (`0` failures, `0` errors) and achieves **100% line coverage and 100% branch coverage** across all five services and `RegistrationSystem`:

| Test Suite | Owner | Behavior / Model Methods | Facade Check | Total JUnit Runs | Target Class Coverage (Line / Branch) |
|---|---|---:|---:|---:|---|
| `ValidationServiceTest` | Member 1 | 6 (`@ParameterizedTest`) | 1 | **35** | `ValidationService`: 100% / 100% (`8/8`) |
| `EligibilityServiceTest` | Member 2 | 5 (incl. 1 `@ParameterizedTest`) | 1 | **8** | `EligibilityService`: 100% / 100% (`16/16`) |
| `EnrollmentServiceTest` | Member 3 | 7 (incl. 1 `@ParameterizedTest`) | 1 | **10** | `EnrollmentService`: 100% / 100% (`14/14`) |
| `WithdrawalServiceTest` | Member 4 | 7 | 1 | **8** | `WithdrawalService`: 100% / 100% (`12/12`) |
| `WaitlistServiceTest` | Member 5 | 12 | 1 | **13** | `WaitlistService`: 100% / 100% (`22/22`) |
| `RegistrationSystemTest` | Member 5 | 8 (End-to-End Integration) | — | **8** | `RegistrationSystem`: 100% / 100% (`18/18`) |
| `CourseTest` | Shared Model | 4 | — | **4** | `Course` & `Student`: 100% branch (`6/6`) |
| **Total** | **All 5 Members** | **49** | **5** | **86** | **All Services & Facade: 100% Line / 100% Branch** |
