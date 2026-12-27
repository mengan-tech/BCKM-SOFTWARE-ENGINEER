USE CASE UC-04  Pay fine
Scope        : Campus Library System (system use case)
Level        : User goal
Primary actor: Member
Goal         : Pay an outstanding library fine to restore borrowing privileges under R4.
Stakeholders : Member - wants to clear the fine quickly and regain borrowing eligibility;
               Library - wants accurate settlement of overdue balances;
               Director (offstage) - wants secure, auditable payment reconciliation with CampusPay.
Preconditions: Member holds a valid university card; Member has an outstanding fine balance greater than 0.00 (R4).
Minimal guar.: If payment does not succeed, the Member's fine balance remains unchanged and no partial settlement is recorded.
Success guar.: Payment is confirmed by CampusPay, the fine balance is reduced or cleared, borrowing eligibility under R4 is updated, and a receipt is recorded.
Trigger      : Member initiates payment of an outstanding fine at a terminal or kiosk (or following an offer from UC-01 or UC-02).

Main success scenario
1. Member presents the university card.
2. System authenticates the Member (UC-11 Authenticate, via University IdP).
3. System retrieves and displays the Member's current outstanding fine balance (R4).
4. Member submits payment authorization for the fine amount.
5. System sends the payment request to CampusPay.
6. CampusPay authorizes and confirms the payment.
7. System marks the fine as paid, updates borrowing eligibility under R4, and issues a payment confirmation.

Extensions
6a. CampusPay declines the payment:
    1. System informs the Member that payment was declined and leaves the fine balance unchanged.
    2. Use case fails.
6b. CampusPay is unreachable:
    1. System informs the Member that the payment service is temporarily unavailable and leaves the fine balance unchanged.
    2. System logs the failed attempt for retry later.
    3. Use case fails.

Special requirements: Payment requests must time out after 15 seconds if CampusPay does not respond; no raw card details are stored by the library system.
Business rules      : R4 (0.50/day, block above 10.00)
Open issues         : Confirm whether partial fine payments are permitted.