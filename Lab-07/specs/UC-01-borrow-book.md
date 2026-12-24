USE CASE UC-01  Borrow book
Scope        : Campus Library System (system use case)
Level        : User goal
Primary actor: Member
Goal         : Borrow an available book copy and record the loan with its due date.
Stakeholders : Member - wants to borrow a copy quickly and know the due date;
               Library - wants accurate loan records, protected inventory, and enforced rules;
               Director (offstage) - wants policy compliance (R3, R4) and auditability of loans and fines.
Preconditions: Member holds a valid university card; Member has fewer than the maximum allowed active loans; Member's outstanding fine does not exceed 10.00 (R4).
Minimal guar.: No loan is created, the copy status remains unchanged, and any failed attempt is logged without corrupting member or catalog records.
Success guar.: A loan record is created with a due date 28 days from today, the copy status is updated to ON_LOAN, and the Member is notified of the due date.
Trigger      : Member presents a copy and the university card at a terminal or kiosk.

Main success scenario
  1. Member presents the university card
  2. System authenticates the Member (UC-11 Authenticate, via University IdP)
  3. Member presents the book copy to be borrowed.
  4. System checks the Member's fine balance against R4 and verfies the copy is AVAILABLE and not reserved for another member ynder R3.
  5. System creates the loan record with a due date 28 days from today.
  6. System updates the copy status to ON_LOAN.
  7. System confirms the loan and provides the due date to the Member.

Extensions
  2a. IdP rejects the card: 
        1. System informs teh Member that authentication failed.
        2. use case fails.
  3a. Outstanding fine is above 10.00 (R4):
        1. System refuses the loan with reason FINE_LIMIT and leaves the copy status as AVAILABLE.
        2. System offers UC-04 Pay fine.
        3. use case fails.
  4a. Copy is reserved for another member (R3):
        1. System refuses the loan with reason RESERVED and leaves the reservation intact.
        2. Use case fails.

Special requirements: Response time at the kiosk is under 2 seconds; accessible audio/visual feedback is available for visually or hearing-impaired members.
Business rules    : R3 (hold 3 days), R4 (0.50/day, block above 10.00)
Open issues       : COnfirm the exact maximum number of concurrent active loans per Member.