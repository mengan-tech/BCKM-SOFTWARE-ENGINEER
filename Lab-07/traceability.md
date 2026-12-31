# Traceability - Campus Library System

`x` = the use case covers the requirement. `x (3a)` = covered by that step or extension.

## Requirements to use cases

| Req | UC01 | UC02 | UC03 | UC04 | UC05 | UC06 | UC07 | UC08 | UC09 | UC10 | UC11 | UC12 | Test class (JUnit 6) |
|-----|------|------|------|------|------|------|------|------|------|------|------|------|----------------------|
| R1  | x |   |   |   |   |   |   |   |   |   | x |   | BorrowBookTest, AuthenticateTest |
| R2  |   | x |   |   |   |   |   |   |   |   |   |   | ReturnBookTest |
| R3  | x (4a) | x (6) | x |   |   |   |   |   |   |   |   |   | ReserveBookTest, BorrowBookTest, ReturnBookTest |
| R4  | x (3a) | x (4a) |   | x |   |   |   |   | x |   |   |   | BorrowBookTest, ReturnBookTest, PayFineTest, WaiveFineTest |
| R5  |   |   |   | x |   |   |   |   |   |   |   |   | PayFineTest |
| R6  |   |   |   |   |   |   | x |   |   |   |   |   | ManageCatalogueTest |
| R7  |   |   |   |   |   |   |   | x | x |   |   |   | ExtendLoanTest, WaiveFineTest |
| R8  |   | x (4a, 6) | x |   |   |   |   |   |   | x |   |   | SendRemindersTest, ReturnBookTest, ReserveBookTest |
| R9  |   |   |   |   | x | x |   |   |   |   |   |   | SearchCatalogueTest, ViewAccountTest |
| R10 | x (2) | x (2) | x | x (2) |   | x |   |   |   |   | x | x | AuthenticateTest |

## Use cases to test classes

| Use case | Test class (JUnit 6) |
|----------|----------------------|
| UC-01 Borrow book | BorrowBookTest |
| UC-02 Return book | ReturnBookTest |
| UC-03 Reserve book | ReserveBookTest |
| UC-04 Pay fine | PayFineTest |
| UC-05 Search catalogue | SearchCatalogueTest |
| UC-06 View account | ViewAccountTest |
| UC-07 Manage catalogue | ManageCatalogueTest |
| UC-08 Extend loan | ExtendLoanTest |
| UC-09 Waive fine | WaiveFineTest |
| UC-10 Send due-date reminders | SendRemindersTest |
| UC-11 Authenticate | AuthenticateTest |
| UC-12 Request purchase | RequestPurchaseTest |

## Scenario methods

| Test class | Method | Scenario |
|------------|--------|----------|
| BorrowBookTest | mainSuccessScenario | UC-01 main |
| BorrowBookTest | ext2aCardRejected | UC-01 2a |
| BorrowBookTest | ext3aFineAboveLimit | UC-01 3a (R4) |
| BorrowBookTest | ext4aCopyReserved | UC-01 4a (R3) |
| ReturnBookTest | mainSuccessScenario | UC-02 main |
| ReturnBookTest | step6ReservedCopyIsHeld | UC-02 step 6 (R3) |
| ReturnBookTest | ext3aCopyDamaged | UC-02 3a |
| ReturnBookTest | ext4aLateReturnCreatesFine | UC-02 4a (R4) |
| PayFineTest | mainSuccessScenario | UC-04 main |
| PayFineTest | ext6aPaymentDeclined | UC-04 6a |
| PayFineTest | ext6bCampusPayUnreachable | UC-04 6b |

## Findings

### Forward (requirement to use case)

| Id | Finding | Resolution |
|----|---------|------------|
| F-1 | Every requirement R1-R10 has at least one use case. | No change needed. |
| F-2 | R8: the "fine issued" and "reservation ready" e-mails were not in any use case step. | Changed: added to UC-02 (4a and step 6). |
| F-3 | R3: a book is held for 3 days, but no use case says what happens after day 3. | Open question OQ-2. |
| F-4 | R6 and R7 are librarian actions, but R10 only talks about member identity. Nothing says how a librarian signs in. | Open question OQ-3. |

### Backward (use case to requirement)

| Id | Finding | Resolution |
|----|---------|------------|
| B-1 | UC-12 Request purchase comes from the director interview. No requirement asks for it (possible gold plating). | Kept for now, open question OQ-1. |
| B-2 | UC-12 is only for Staff, so the system must know who the person is (R10), but library-v2 had no include. | Changed: added `UC12 ..> UC11` in library-final. |
| B-3 | UC-11 Authenticate is not a user goal. | Kept: it is a shared subfunction required by R10. |

### Use case to test

| Id | Finding | Resolution |
|----|---------|------------|
| T-1 | Every use case has a planned test class. | No change needed. |
| T-2 | UC-10 depends on the date, so a normal test would give different results each day. | Use a fixed `Clock` in SendRemindersTest (Chapter 06). |
| T-3 | UC-04 and UC-11 call external systems (CampusPay, IdP). | Use test doubles, never the real systems. |

## Open questions for the product owner

| Id | Question | From |
|----|----------|------|
| OQ-1 | Should staff be able to suggest titles to buy? If yes, add it as requirement R11. If no, remove UC-12. | B-1 |
| OQ-2 | When a 3-day hold expires, does the copy go to the next member in the queue or back to the shelf? Is the member told? | F-3 |
| OQ-3 | Do librarians also sign in through the University IdP? | F-4 |