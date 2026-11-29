# Control-Flow Graph and Basis Path Testing (`WaitlistService.promoteNextStudent`)

This document presents the white-box **Control-Flow Graph (CFG)** and **McCabe Basis Path Testing** analysis for `WaitlistService.promoteNextStudent`.

## 1. Why Basis Path Testing?

`promoteNextStudent` contains a `while` loop with multiple `if` guards (null-argument validation, capacity check, duplicate-enrollment check, and eligibility predicate check). Black-box testing alone cannot guarantee that every branch and loop-continuation path is exercised. Basis path testing uses the cyclomatic complexity $V(G)$ to determine the exact minimum number of linearly independent paths needed to achieve full statement and branch coverage.

---

## 2. Source Code with Line Numbers

From `src/main/java/com/registration/service/WaitlistService.java`:

```java
45: public Student promoteNextStudent(Course course, Predicate<Student> eligibility) {
46:     if (course == null || eligibility == null) {
47:         throw new IllegalArgumentException("Course and eligibility predicate are required");
48:     }
49:     if (course.getEnrolledStudents().size() >= course.getCapacity()) {
50:         return null;
51:     }
52:     Student candidate;
53:     while ((candidate = course.pollWaitlist()) != null) {
54:         if (course.isEnrolled(candidate.getStudentId())) {
55:             continue;
56:         }
57:         if (!eligibility.test(candidate)) {
58:             continue;
59:         }
60:         course.addEnrolledStudent(candidate);
61:         candidate.enrollInCourse(course.getCourseCode());
62:         return candidate;
63:     }
64:     return null;
65: }
```

---

## 3. Node-to-Line Mapping

| Node | Description | Source Lines |
|---|---|---|
| **N1** | Entry & null check: `if (course == null \|\| eligibility == null)` | L45–44 |
| **N2** | `throw new IllegalArgumentException(...)` | L47 |
| **N3** | Capacity check: `if (course.getEnrolledStudents().size() >= course.getCapacity())` | L49 |
| **N4** | `return null` (no capacity) | L50 |
| **N5** | Loop header: `while ((candidate = course.pollWaitlist()) != null)` | L52–51 |
| **N6** | Already-enrolled check: `if (course.isEnrolled(candidate.getStudentId()))` | L54 |
| **N7** | `continue` (skip already-enrolled candidate) | L55 |
| **N8** | Eligibility check: `if (!eligibility.test(candidate))` | L57 |
| **N9** | `continue` (skip ineligible candidate) | L58 |
| **N10** | Enroll candidate, update student, `return candidate` | L60–60 |
| **N11** | `return null` (waitlist exhausted) | L64 |
| **N12** | Method Exit | L65 |

---

## 4. Control-Flow Graph (CFG)

![Control-flow graph of promoteNextStudent](cfg-promoteNextStudent.svg)

Purple nodes are decisions; dashed edges return to the loop header `N5`. A PNG copy for
slides is in [`cfg-promoteNextStudent.png`](cfg-promoteNextStudent.png). The same graph
in Mermaid form (rendered by GitHub):

```mermaid
flowchart TD
    N1{"N1: course == null || eligibility == null (L46)"}
    N2["N2: throw IllegalArgumentException (L47)"]
    N3{"N3: enrolled.size >= capacity (L49)"}
    N4["N4: return null (L50)"]
    N5{"N5: (candidate = pollWaitlist()) != null (L53)"}
    N6{"N6: isEnrolled(candidateId) (L54)"}
    N7["N7: continue (L55)"]
    N8{"N8: !eligibility.test(candidate) (L57)"}
    N9["N9: continue (L58)"]
    N10["N10: enroll & return candidate (L60-60)"]
    N11["N11: return null (L64)"]
    N12(["N12: Exit (L65)"])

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

$$V(G) = E - N + 2P = 16 - 12 + 2(1) = 6$$

($P$ = number of connected components; the graph of a single method has $P = 1$.)

**Cross-check with the number of decisions ($d$):**
There are `5` decision nodes (`N1`, `N3`, `N5`, `N6`, `N8`), so:

$$V(G) = d + 1 = 5 + 1 = 6$$

Both formulas agree: there are **6** linearly independent basis paths.

> **Note on the compound condition:** `N1` treats `course == null || eligibility == null`
> as one decision. If each operand is modeled as a separate decision node, the graph
> has one more decision and $V(G) = 7$. The extra path (`course != null`,
> `eligibility == null`) is already covered: `throwsForNullArguments` checks both a null
> course and a null predicate, and JaCoCo reports 22/22 branches covered.

---

## 6. Basis Paths with McCabe's Baseline Method

Procedure (Jorgensen, *Software Testing: A Craftsman's Approach*, Ch. 8):

1. Select a **baseline path** that corresponds to a normal-case execution and passes
   through as many decision nodes as possible.
2. Retrace the baseline path, **flipping one decision at a time**: at each decision node
   (outdegree ≥ 2) take the other edge, and keep the rest of the path as close to the
   baseline as possible.
3. Each flip produces a new path that is independent of the previous ones.
4. Continue until the number of paths equals $V(G) = 6$.

**Baseline (P1):** capacity is available and the first candidate in the waitlist is
eligible and not already enrolled, so the candidate is promoted. It passes through all
five decision nodes `N1, N3, N5, N6, N8`.

| Path | Flipped decision | Node sequence | Input condition | Expected result | Test method (`WaitlistServiceTest`) |
|---|---|---|---|---|---|
| **P1** | Baseline | `N1 → N3 → N5 → N6 → N8 → N10 → N12` | Free seat; first candidate eligible, not enrolled | First candidate enrolled, both records updated, returned | `promoteEnrollsFirstEligibleCandidateAndUpdatesBothRecords` |
| **P2** | Flip `N8` | `N1 → N3 → N5 → N6 → N8 → N9 → N5 → N6 → N8 → N10 → N12` | First candidate ineligible, second eligible | First skipped and removed from queue; second enrolled and returned | `promoteSkipsIneligibleCandidateAndPromotesNext` |
| **P3** | Flip `N6` | `N1 → N3 → N5 → N6 → N7 → N5 → N6 → N8 → N10 → N12` | First candidate already enrolled (same ID), second eligible | First skipped and removed from queue; second enrolled and returned | `promoteSkipsAlreadyEnrolledCandidateById` |
| **P4** | Flip `N5` | `N1 → N3 → N5 → N11 → N12` | Free seat, waitlist empty | Returns `null` | `promoteReturnsNullWhenWaitlistIsEmpty` |
| **P5** | Flip `N3` | `N1 → N3 → N4 → N12` | No free seat | Returns `null`, waitlist untouched | `promoteReturnsNullWithoutTouchingQueueWhenNoCapacity` |
| **P6** | Flip `N1` | `N1 → N2 → N12` | `course == null` or `eligibility == null` | Throws `IllegalArgumentException` | `throwsForNullArguments` |

All six paths are feasible, and each one has a JUnit test. Together they cover every
edge of the CFG; JaCoCo reports 100% line and 100% branch coverage for
`WaitlistService`. The extra test `promoteReturnsNullAndEmptiesQueueWhenNoEligibleCandidate`
covers the loop-exit case after skipping candidates
(`N1 → N3 → N5 → N6 → N8 → N9 → N5 → N11 → N12`).
