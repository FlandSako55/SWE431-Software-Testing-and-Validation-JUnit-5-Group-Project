# JUnit Run Results

Results of running the complete JUnit 5 suite with Maven (`mvn test`) on 2026-11-29, Java 25.0.2.
The source code of that run is identical to `main` after PR #8 (later PRs changed only `docs/`).

**86 tests, 0 failures, 0 errors, 0 skipped — BUILD SUCCESS.**

| Test class | Owner | Tests | Failures | Errors | Skipped | Time (s) |
|---|---|---:|---:|---:|---:|---:|
| `ValidationServiceTest` | Member 1 | 35 | 0 | 0 | 0 | 0.077 |
| `EligibilityServiceTest` | Member 2 | 8 | 0 | 0 | 0 | 0.233 |
| `EnrollmentServiceTest` | Member 3 | 10 | 0 | 0 | 0 | 0.031 |
| `WithdrawalServiceTest` | Member 4 | 8 | 0 | 0 | 0 | 0.014 |
| `WaitlistServiceTest` | Member 5 | 13 | 0 | 0 | 0 | 0.022 |
| `RegistrationSystemTest` | Member 5 (integration) | 8 | 0 | 0 | 0 | 0.028 |
| `CourseTest` | Shared model | 4 | 0 | 0 | 0 | 0.007 |
| **Total** | | **86** | **0** | **0** | **0** | **0.412** |

The `*.txt` files in this folder are the original Surefire summaries from `target/surefire-reports/`.
To reproduce: run `mvn clean test` in the project root; reports are written to `target/surefire-reports/`
and the coverage report to `target/site/jacoco/` (copy in [`../coverage/`](../coverage/README.md)).

## Test cases

### `ValidationServiceTest`

| Test case | Result |
|---|---|
| `rejectsMissingCourseCodes(String)[1]` | PASS |
| `rejectsMissingCourseCodes(String)[2]` | PASS |
| `checksStudentIdLengthAndLeadingZeros(String, boolean)[1]` | PASS |
| `checksStudentIdLengthAndLeadingZeros(String, boolean)[2]` | PASS |
| `checksStudentIdLengthAndLeadingZeros(String, boolean)[3]` | PASS |
| `checksStudentIdLengthAndLeadingZeros(String, boolean)[4]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[1]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[2]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[3]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[4]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[5]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[6]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[7]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[8]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[9]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[10]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[11]` | PASS |
| `rejectsCourseCodesWithInvalidCharacters(String, boolean)[12]` | PASS |
| `rejectsMissingStudentIds(String)[1]` | PASS |
| `rejectsMissingStudentIds(String)[2]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[1]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[2]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[3]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[4]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[5]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[6]` | PASS |
| `checksCourseCodeLengthBoundaries(String, boolean)[7]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[1]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[2]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[3]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[4]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[5]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[6]` | PASS |
| `rejectsStudentIdsWithInvalidCharacters(String, boolean)[7]` | PASS |
| `facadeProvidesService` | PASS |

### `EligibilityServiceTest`

| Test case | Result |
|---|---|
| `inactiveStudentIsIneligible` | PASS |
| `missingPrerequisiteIsIneligible` | PASS |
| `throwsForNullOrNegativeInputs` | PASS |
| `checksCreditLimitBoundaries(int, boolean)[1]` | PASS |
| `checksCreditLimitBoundaries(int, boolean)[2]` | PASS |
| `checksCreditLimitBoundaries(int, boolean)[3]` | PASS |
| `eligibleWhenAllConditionsHold` | PASS |
| `facadeProvidesService` | PASS |

### `EnrollmentServiceTest`

| Test case | Result |
|---|---|
| `zeroCapacityCourseHasNoCapacity` | PASS |
| `checksCapacityAtBoundaryCounts(int, boolean)[1]` | PASS |
| `checksCapacityAtBoundaryCounts(int, boolean)[2]` | PASS |
| `checksCapacityAtBoundaryCounts(int, boolean)[3]` | PASS |
| `rejectsStudentAlreadyWaitlistedByIdWithoutChanges` | PASS |
| `rejectsStudentAlreadyEnrolledByIdWithoutChanges` | PASS |
| `throwsForNullArguments` | PASS |
| `enrollsStudentAndUpdatesCourseAndStudent` | PASS |
| `facadeProvidesService` | PASS |
| `rejectsEnrollmentWhenCourseIsFullWithoutChanges` | PASS |

### `WithdrawalServiceTest`

| Test case | Result |
|---|---|
| `withdrawDoesNotPromoteFromWaitlist` | PASS |
| `withdrawLeavesOtherStudentsEnrolled` | PASS |
| `withdrawFindsStudentByIdNotByObject` | PASS |
| `notEnrolledStudentReturnsFalseWithoutChanges` | PASS |
| `withdrawRemovesStudentFromCourse` | PASS |
| `throwsForNullArguments` | PASS |
| `withdrawRemovesCourseFromStudent` | PASS |
| `facadeProvidesService` | PASS |

### `WaitlistServiceTest`

| Test case | Result |
|---|---|
| `promoteSkipsIneligibleCandidateAndPromotesNext` | PASS |
| `promoteEnrollsFirstEligibleCandidateAndUpdatesBothRecords` | PASS |
| `promoteReturnsNullWhenWaitlistIsEmpty` | PASS |
| `rejectsAddToWaitlistWhenCourseHasCapacity` | PASS |
| `preservesFifoOrderWhenAddingMultipleStudents` | PASS |
| `addsStudentToWaitlistWhenCourseIsFull` | PASS |
| `rejectsAddToWaitlistWhenStudentAlreadyWaitlistedById` | PASS |
| `promoteReturnsNullWithoutTouchingQueueWhenNoCapacity` | PASS |
| `throwsForNullArguments` | PASS |
| `promoteSkipsAlreadyEnrolledCandidateById` | PASS |
| `promoteReturnsNullAndEmptiesQueueWhenNoEligibleCandidate` | PASS |
| `facadeProvidesService` | PASS |
| `rejectsAddToWaitlistWhenStudentAlreadyEnrolledById` | PASS |

### `RegistrationSystemTest`

| Test case | Result |
|---|---|
| `registersEligibleStudentWhenCourseHasCapacity` | PASS |
| `rejectsInactiveMissingPrerequisiteAndOverCreditLimit` | PASS |
| `fullFlowRegisterWaitlistWithdrawAndPromote` | PASS |
| `rejectsDuplicateRegistrationForSameStudent` | PASS |
| `throwsForNullOrNegativeArguments` | PASS |
| `promoteNextStudentUsesCreditLookupToSkipIneligibleCandidate` | PASS |
| `waitlistsSecondStudentWhenCourseIsFull` | PASS |
| `rejectsInvalidStudentIdAndInvalidCourseCode` | PASS |

### `CourseTest`

| Test case | Result |
|---|---|
| `isEnrolledMatchesByStudentIdNotByObject` | PASS |
| `nullOrUnknownStudentIdIsNeverFound` | PASS |
| `isWaitlistedMatchesByStudentIdNotByObject` | PASS |
| `studentIsNoLongerFoundAfterLeavingList` | PASS |
