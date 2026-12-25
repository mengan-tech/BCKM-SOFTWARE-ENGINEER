USE CASE UC-02  Return book
Scope        : Campus Library System (system use case)
Level        : User goal
Primary actor: Member
Goal         : Return a borrowed book copy and close the active loan.
Stakeholders : Member - wants the loan closed promptly and clear confirmation of any fine;
               Library - wants accurate copy availability and timely restocking;
               Director (offstage) - wants overdue penalties applied fairly according to R4 and reservations honored under R3.
Preconditions: Member holds a valid university card; the book copy has an active loan record in the system.
Minimal guar.: The return attempt is logged; the loan record and copy status remain consistent if processing fails.
Success guar.: The active loan is closed, the return timestamp is recorded, the copy status is updated to AVAILABLE (or ON_HOLD if reserved under R3), and the Member receives confirmation.
Trigger      : Member presents a borrowed book copy for return at a terminal or kiosk.

Main success scenario
1. Member presents the university card.
2. System authenticates the Member (UC-11 Authenticate, via University IdP).
3. Member presents the borrowed book copy.
4. System locates the active loan record and verifies the return date against the due date.
5. System closes the active loan and records the return timestamp.
6. System updates the copy status to AVAILABLE, ON_HOLD for 3 days if reserved (R3; System e-mails "reservation ready", R8), or DAMAGED if reported damaged.
7. System confirms the return to the Member.

Extensions
3a. Copy is reported damaged:
    1. System records the damage report.
    2. System notifies library staff for inspection.
    3. Use case rejoins at step 4.
4a. Return is late (past due date, R4):
    1. System calculates the overdue fine at 0.50 per day (R4) and adds it to the Member's fine balance.
    2. System informs the Member of the fine, sends the "fine issued" e-mail (R8) and offers UC-04 Pay fine.
    3. Use case rejoins at step 5.

Special requirements: Return confirmation must be recorded immediately so overdue calculations stop at the moment of return.
Business rules      : R3 (hold 3 days), R4 (0.50/day, block above 10.00)
Open issues         : Confirm whether damaged-copy replacement fees are handled under R4 or a separate rule.