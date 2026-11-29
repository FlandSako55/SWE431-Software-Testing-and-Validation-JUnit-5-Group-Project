# Control-Flow Graph and Basis Path Testing (`WaitlistService.promoteNextStudent`)

This document presents the white-box **Control-Flow Graph (CFG)** and **McCabe Basis Path Testing** analysis for `WaitlistService.promoteNextStudent`.

## 1. Why Basis Path Testing?

`promoteNextStudent` contains a `while` loop with multiple `if` guards (null-argument validation, capacity check, duplicate-enrollment check, and eligibility predicate check). Black-box testing alone cannot guarantee that every branch and loop-continuation path is exercised. Basis path testing uses the cyclomatic complexity $V(G)$ to determine the exact minimum number of linearly independent paths needed to achieve full statement and branch coverage.

---

## 2. Source Code with Line Numbers

From `src/main/java/com/registration/service/WaitlistService.java`:

```java
43: public Student promoteNextStudent(Course course, Predicate<Student> eligibility) {
44:     if (course == null || eligibility == null) {
45:         throw new IllegalArgumentException("Course and eligibility predicate are required");
46:     }
47:     if (course.getEnrolledStudents().size() >= course.getCapacity()) {
48:         return null;
49:     }
50:     Student candidate;
51:     while ((candidate = course.pollWaitlist()) != null) {
52:         if (course.isEnrolled(candidate.getStudentId())) {
53:             continue;
54:         }
55:         if (!eligibility.test(candidate)) {
56:             continue;
57:         }
58:         course.addEnrolledStudent(candidate);
59:         candidate.enrollInCourse(course.getCourseCode());
60:         return candidate;
61:     }
62:     return null;
63: }
```

---

## 3. Node-to-Line Mapping

| Node | Description | Source Lines |
|---|---|---|
| **N1** | Entry & null check: `if (course == null \|\| eligibility == null)` | L43–44 |
| **N2** | `throw new IllegalArgumentException(...)` | L45 |
| **N3** | Capacity check: `if (course.getEnrolledStudents().size() >= course.getCapacity())` | L47 |
| **N4** | `return null` (no capacity) | L48 |
| **N5** | Loop header: `while ((candidate = course.pollWaitlist()) != null)` | L50–51 |
| **N6** | Already-enrolled check: `if (course.isEnrolled(candidate.getStudentId()))` | L52 |
| **N7** | `continue` (skip already-enrolled candidate) | L53 |
| **N8** | Eligibility check: `if (!eligibility.test(candidate))` | L55 |
| **N9** | `continue` (skip ineligible candidate) | L56 |
| **N10** | Enroll candidate, update student, `return candidate` | L58–60 |
| **N11** | `return null` (waitlist exhausted) | L62 |
| **N12** | Method Exit | L63 |

---

## 4. Control-Flow Graph (CFG)

```mermaid
flowchart TD
    N1{"N1: course == null || eligibility == null (L44)"}
    N2["N2: throw IllegalArgumentException (L45)"]
    N3{"N3: enrolled.size >= capacity (L47)"}
    N4["N4: return null (L48)"]
    N5{"N5: (candidate = pollWaitlist()) != null (L51)"}
    N6{"N6: isEnrolled(candidateId) (L52)"}
    N7["N7: continue (L53)"]
    N8{"N8: !eligibility.test(candidate) (L55)"}
    N9["N9: continue (L56)"]
    N10["N10: enroll & return candidate (L58-60)"]
    N11["N11: return null (L62)"]
    N12(["N12: Exit (L63)"])

    N1 -->|true| N2
    N1 -->|false| N3
    N2 --> N12
    N3 -->|true| N4
    N3 -->|false| N5
    N4 --> N12
    N5 -->|true| N6
    N5 -->|false| N11
    N6 -->|true| N7
    N6 -->|false| N8
    N7 --> N5
    N8 -->|true| N9
    N8 -->|false| N10
    N9 --> N5
    N10 --> N12
    N11 --> N12
```

---

## 5. Cyclomatic Complexity $V(G)$

* **Nodes ($N$):** `12` (`N1` through `N12`)
* **Edges ($E$):** `16`
  1. `N1 -> N2`, 2. `N1 -> N3`, 3. `N2 -> N12`,
  4. `N3 -> N4`, 5. `N3 -> N5`, 6. `N4 -> N12`,
  7. `N5 -> N6`, 8. `N5 -> N11`,
  9. `N6 -> N7`, 10. `N6 -> N8`, 11. `N7 -> N5`,
  12. `N8 -> N9`, 13. `N8 -> N10`, 14. `N9 -> N5`,
  15. `N10 -> N12`, 16. `N11 -> N12`

$$V(G) = E - N + 2 = 16 - 12 + 2 = 6$$

**Cross-check with decision nodes ($P$):**
There are `5` decision nodes (`N1`, `N3`, `N5`, `N6`, `N8`), so:

$$V(G) = P + 1 = 5 + 1 = 6$$

Both formulas agree: there are **6** linearly independent basis paths.

---

## 6. Independent Basis Paths & Test Mapping

| Path | Node Sequence | Input Condition | Expected Result | Test Method (`WaitlistServiceTest`) |
|---|---|---|---|---|
| **P1** | `N1 -> N2 -> N12` | `course == null` or `eligibility == null` | Throws `IllegalArgumentException` | `throwsForNullArguments` |
| **P2** | `N1 -> N3 -> N4 -> N12` | Non-null args, `enrolled.size() >= capacity` | Returns `null`; waitlist untouched | `promoteReturnsNullWithoutTouchingQueueWhenNoCapacity` |
| **P3** | `N1 -> N3 -> N5 -> N11 -> N12` | Capacity available, waitlist is empty | Returns `null` | `promoteReturnsNullWhenWaitlistIsEmpty` |
| **P4** | `N1 -> N3 -> N5 -> N6 -> N7 -> N5 -> ... -> N12` | Capacity available, candidate already enrolled by `studentId` | Skips candidate (removed from queue), continues to next | `promoteSkipsAlreadyEnrolledCandidateById` |
| **P5** | `N1 -> N3 -> N5 -> N6 -> N8 -> N9 -> N5 -> ... -> N12` | Capacity available, candidate not enrolled, `eligibility.test(candidate) == false` | Skips ineligible candidate (removed from queue), continues to next | `promoteSkipsIneligibleCandidateAndPromotesNext` |
| **P6** | `N1 -> N3 -> N5 -> N6 -> N8 -> N10 -> N12` | Capacity available, candidate not enrolled, `eligibility.test(candidate) == true` | Enrolls candidate, updates both `Course` and `Student`, returns candidate | `promoteEnrollsFirstEligibleCandidateAndUpdatesBothRecords` |
