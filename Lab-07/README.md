# Lab-07 – ITC Campus Library System (UML)

**Name:** HAN MENGAN
**Tool:** PlantUML (plantuml.jar, smetana layout)

## How to render
```
java -jar tools/plantuml.jar -Playout=smetana -tpng diagrams/*.puml
```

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