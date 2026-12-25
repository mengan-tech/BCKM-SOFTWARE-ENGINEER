# Lab-07 – ITC Campus Library System (UML)

**Name:** HAN MENGAN
**Tool:** PlantUML (plantuml.jar, smetana layout)

## How to render
```
java -jar tools/plantuml.jar -Playout=smetana -tpng diagrams/*.puml
```
## Task 2 - Use cases

| Id | Name | Primary actor | Goal | Requirements |
|---|---|---|---|---|
| UC-01 | Borrow book | Member | Take a copy home on loan | R1, R4, R10 |
| UC-02 | Return book | Member | Give a copy back and close the loan | R2, R3, R4, R8, R10 |
| UC-03 | Reserve book | Member | Get a book that is on loan when it comes back | R3, R8, R10 |
| UC-04 | Pay fine | Member | Clear an outstanding fine | R4, R5, R10 |
| UC-05 | Search catalogue | Visitor (also Member) | Find a book | R9 |
| UC-06 | View account | Member | See own loans, reservations and fines | R9, R10 |
| UC-07 | Manage catalogue | Librarian | Keep titles and copies up to date | R6 |
| UC-08 | Extend loan | Librarian | Give a member more time, with a reason | R7 |
| UC-09 | Waive fine | Librarian | Cancel a fine, with a reason | R7 |
| UC-10 | Send due-date reminders | Time | Remind members 2 days before the due date | R8 |

## Task 3 - Include, extend and generalization

| Relationship | From -> To | Reason | Alternative considered |
|---|---|---|---|
| include | UC01, UC02, UC03, UC04, UC06 -> UC11 Authenticate | R10 requires the same university-card identity step for every use case that acts on a member account or loan. Extracting it avoids repeating the IdP steps. | Copying Authenticate steps into five specifications would duplicate the same behaviour. |
| extend | UC04 Pay fine -> UC02 Return book [fine outstanding] | A return remains valid when no fine is owed; paying a fine is an optional extension detected during a return. UC04 remains reachable directly by Member. | Making UC02 include UC04 would incorrectly require every return to pay a fine. |
| generalization | Student --|> Member; Staff --|> Member | Student and Staff share Member goals, while Staff has a child-only UC12 Request purchase association. | A Member actor alone would hide the Staff-only purchase goal. |
| rejected generalization | Pay fine by CampusPay / Pay fine at desk --|> Pay fine | Paying at a desk follows different actor/payment flow; drawing one parent use-case generalization would imply more shared behaviour than is justified. | Keep UC04 and cover online and desk outcomes as separate scenarios or future extensions. |

Relationships in `diagrams/library-v2.puml`:
- **Include:** UC01, UC02, UC03, UC04, and UC06 include UC11.
- **Extend:** UC04 extends UC02 at the named `fine outstanding` extension point.
- **Actor generalization:** Student and Staff specialize Member; UC12 Request purchase is associated only with Staff.
- **Not included:** UC05 Search catalogue does not include UC11 because R9 allows anonymous visitors.

## Task 5 - Traceability, review and final diagram

- Matrix and findings: [traceability.md](traceability.md)
- Review of the draft: [review.md](review.md)
- Final diagram: `diagrams/library-final.puml`

Change from library-v2: UC-12 Request purchase now includes UC-11 Authenticate, because only Staff may use it (finding B-2).

Counts in library-final: associations 17, include 6, extend 1, generalization 2.

### Checklist for library-final

- [x] 1. The boundary is drawn and named "Campus Library System".
- [x] 2. Every use case is a goal named verb + object (UC-11 is a shared subfunction).
- [x] 3. Actors are external roles or systems, primary on the left and supporting on the right.
- [x] 4. Include, extend and generalization arrows point the right way, with no functional decomposition.
- [x] 5. The diagram is readable in ten seconds: 12 use cases and every one is connected.
- [x] 6. Every use case has a stable id (UC-01 to UC-12) that is used in the specs and the matrix.