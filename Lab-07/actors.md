# Actors and boundary - Campus Library System

## Candidates
| Noun from R1–R10 | Actor / inside / not an actor | Reason |
|------------------|-------------------------------|--------|
| Member (Student, Staff) | actor | Borrows, returns, reserves, pays fines, views account |
| Librarian | actor | Manages catalogue, extends loans, waives fines |
| Visitor (anonymous) | actor | Searches catalogue without signing in |
| University IdP | actor | External system that authenticates cards |
| CampusPay | actor | External system that collects fine payments |
| Mail relay | actor | External system that delivers e-mails |
| Book, Loan, Fine, Reservation | inside | Data managed by the system |
| Database | inside | Internal storage, not an external role |
| Kiosk / desk terminal | not an actor | UI/hardware channel, not a role |
| Library director | not an actor | Stakeholder; never interacts with the system |
| Time (reminder trigger) | not an actor | Handled as an internal scheduled job |

## Actors
| Id | Actor | Kind | Primary / supporting | Goals or service | From |
|----|-------|------|----------------------|------------------|------|
| A1 | Member (Student, Staff) | person | primary | Borrow, return, reserve, pay fine, view account, search | R1–R5, R9 |
| A2 | Librarian | person | primary | Manage catalogue, extend loan, waive fine | R6, R7 |
| A3 | Visitor (anonymous) | person | primary | Search catalogue | R9 |
| A4 | University IdP | system | supporting | Authenticate university card (OIDC) | R1, R10 |
| A5 | CampusPay | system | supporting | Collect fine payments | R5 |
| A6 | Mail relay | system | supporting | Deliver notification e-mails | R8 |

## Boundary: "Campus Library System"
Inside: loans, reservations, fines, catalogue, and notifications logic (including database and UI).

Out of scope:
1. **Managing IdP accounts & passwords:** owned by the University IdP (R10).
2. **Refunds & payment processing:** handled inside CampusPay (R5).
3. **Purchasing new titles:** librarians catalogue copies, not buying them (R6).
4. **Delivering e-mails:** handled by the university mail relay (R8).

## Key decisions
- **Self-service kiosk — No:** It is a hardware/UI channel for Members, not a role.
- **Time (reminder trigger) — No:** Treated as an internal scheduled job inside the system.
- **Anonymous visitor — Yes:** Has a distinct goal (search catalogue without logging in) in R9.