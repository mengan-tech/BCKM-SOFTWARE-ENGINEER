# Review of library-draft.puml

The number in brackets is the point of the six-point checklist that the mistake breaks.

| # | Mistake in library-draft | Rule broken | Fix in PlantUML |
|---|--------------------------|-------------|-----------------|
| 1 | There is no named boundary, only a dashed box called "Version 3". | (1) The boundary is drawn and named | `rectangle "Campus Library System" { ... }` around all use cases |
| 2 | Database and Kiosk are actors. | (3) Actors are roles or systems outside the boundary | Delete both `actor` lines. The database is inside; the kiosk is only a channel used by Member. |
| 3 | "Bob (head librarian)" is an actor. | (3) Actors are roles, not people | `actor Librarian` replaces both Bob and the old Librarian |
| 4 | Email Server is on the left, next to Student. | (3) Supporting actors go on the right | `actor "Mail relay" as MailRelay <<system>>` and `UC10 --- MailRelay` |
| 5 | Scan card, Click borrow and Print receipt are use cases. | (2) A use case is a user goal, not a UI step | Delete the three ellipses. They are steps of `UC01` Borrow book. |
| 6 | Update loan table, Calculate fine, Send email and Backup database are use cases. | (2) Internal work is not a user goal | Delete the four ellipses. Fine calculation belongs in the UC-02 specification. |
| 7 | "Library" is a use case, but it is only a noun. | (2) Names are verb + object | Delete it. The library is the system, so it becomes the boundary name. |
| 8 | Login has include arrows pointing to every other use case. | (4) Include points from the base to the included use case | `UC01 ..> UC11 : <<include>>`, only for use cases that need identity |
| 9 | Borrow book extends Scan card. | (4) Extend is for optional behaviour and points to the base | Delete the arrow. Scanning always happens, so it is a step, not an extension. |
| 10 | Return book includes Pay fine. | (4) Include means "every time", but most returns have no fine | `UC04 .left.> UC02 : <<extend>>\n[fine outstanding]` |
| 11 | Pay fine, Calculate fine, Update loan table and Send email are chained with include to show the order. | (4) No functional decomposition | Delete the chain and keep `UC04`. The order belongs in the specification. |
| 12 | The triangle is at Student, on the line to Staff, so Staff is a kind of Student. | (4) The triangle points to the parent | `Student --\|> Member` and `Staff --\|> Member` |
| 13 | Search is connected to nobody. | (5) Every use case can be read as a sentence with an actor | `Visitor -- UC05` and `Member -- UC05` |
| 14 | There are 14 ellipses and 21 arrows. | (5) The diagram is readable in ten seconds | Keep 8 to 12 use cases after fixes 5 to 7 |
| 15 | The use cases have no ids. | (6) Every use case has a stable id | `usecase "UC-01\nBorrow book" as UC01` |

## Summary

The biggest problem is that the draft describes how the program works (database, clicks, order of steps)
instead of what the users want. Fix the boundary and actors first, then remove the steps, then correct the arrows.