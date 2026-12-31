# Lab-08 · Class Diagrams

## Task 1 — Noun table

| Noun | Decision | Reason |
|---|---|---|
| Book | class | Catalogue identity and searchable bibliographic details belong together. |
| Copy | class | Each physical copy has its own barcode, shelf and circulation status. |
| Member | class | A registered borrower has identity, contact details and a loan limit. |
| Student | class (Task 3 specialization of Member) | Student number and programme distinguish this member subtype. |
| Staff | class (Task 3 specialization of Member) | Department distinguishes this member subtype. |
| Loan | class | A borrowing period has dates and overdue behaviour. |
| Due date | attribute of Loan (`dueOn: LocalDate`) | It is a date belonging to one loan, not an independent entity. |
| Returned date | optional attribute of Loan (`returnedOn: LocalDate [0..1]`) | It is absent while a copy remains on loan. |
| Reservation | class | A member's place in the queue has a creation date and status. |
| Fine | class | An overdue charge has an amount, issue date and payment state. |
| Fee policy | class (abstract, Task 3) | It encapsulates the rules for calculating overdue charges. |
| Money | value-object class (`<<record>>`) | Fine amounts need an amount and currency as one value. |
| ISBN | value-object class (`<<record>>`) | It is a typed book identifier rather than an arbitrary string. |
| Email | value-object class (`<<record>>`) | Member and librarian contact addresses share a validated value type. |
| Copy status | enumeration | A copy can only be in one of the listed circulation states. |
| Reservation status | enumeration | A reservation moves through a small, defined set of states. |
| Barcode | attribute of Copy (`barcode: String`) | It identifies a physical copy. |
| Shelf | attribute of Copy (`shelf: String`) | It records the current location of a physical copy. |
| Author | attribute of Book (`authors: List<String>`) | The use cases need searchable authors, but not separately managed author records. |
| Catalogue | discard | It is the collection/search capability over books and copies, not a domain record. |
| Notice | discard | It is a message sent to a member, not persistent domain state in these use cases. |
| Payment gateway | discard | It is an external integration used to process a payment, not a library domain entity. |
| Card | discard | It is a payment instrument handled by the gateway and is not retained by the library. |
| Librarian | class | The actor registers members, manages catalogue items and handles circulation. |

The catalogue is discarded as a class because it represents the system's collection of books and search capability rather than a separately identified business entity. A notice is discarded because it is a transient message sent by the system, while the use cases do not require storing notice history. The payment gateway and card are discarded because they belong to an external payment interaction and the library should not model or retain card details.

## Task 1 — Domain model

The analysis-level diagram is in [`diagrams/task1-domain.mmd`](diagrams/task1-domain.mmd), with its rendered export at [`diagrams/task1-domain.png`](diagrams/task1-domain.png). It contains twelve classes/value types/enumerations and intentionally has no associations; `Loan.returnedOn` is optional and is `null` while its copy is out.

## Task 2 — Associations

The diagram is in [`diagrams/task2-associations.mmd`](diagrams/task2-associations.mmd), with its rendered export at [`diagrams/task2-associations.png`](diagrams/task2-associations.png). It keeps the Task 1 classes and adds nine association lines. Every line has a multiplicity at both ends and a role label; the value objects (`Money`, `Isbn`, `Email`) stay in the compartments, and no association end is repeated as an attribute.

### Justification table: Book/Copy and Member/Loan

| Pair | Part exists alone? | Shared? | Who creates? | Delete cascades? | Decision |
|---|---|---|---|---|---|
| Book / Copy | No. A copy is a physical instance of one book record; without that book it has no title or ISBN to be shelved under. | No. A copy belongs to exactly one book and is never moved to another title. | Book creates its copies. UC-08 adds a book together with its copies. | Yes. Deleting or withdrawing the book withdraws every one of its copies. | Composition: `Book "1" *-- "1..*" Copy : copies`, diamond at Book. |
| Member / Loan | No. A loan without a borrower has no meaning; every loan has exactly one member. | No. A loan belongs to one member. | The system creates the Loan when the librarian scans the member card and the copy barcode (UC-03). It is a circulation record, not a part owned by the member. | No. The library keeps loan history after a member leaves; privacy rules may require anonymising it instead of deleting it. | Plain association, navigable from both ends: `Member "1" --> "0..*" Loan : activeLoans` and `Loan "0..*" --> "1" Member : borrower`. No diamond. |

How the decision diagram was applied. Book/Copy answers no to "Can the part exist without the whole?" and yes to "Created and deleted by the whole, never shared?", which lands on composition (filled diamond, `*--`). Member/Loan also answers no to the first question, but no to the second, because loan history survives the member. It then falls through to "Is it a whole-part grouping at all?", answered no, so the pair ends as a plain association with arrows and no diamond. Aggregation fits neither pair: it would need a part that can exist without the whole, and neither Copy nor Loan can.

### All associations

| Line | Multiplicity, read aloud | Role | Use case it comes from |
|---|---|---|---|
| `Book "1" *-- "1..*" Copy : copies` | One book has one or more copies; each copy belongs to exactly one book. | copies | UC-02 counts the available copies of a book; UC-08 adds copies under their book. |
| `Member "1" --> "0..*" Loan : activeLoans` | A member has zero or more loans; each loan belongs to one member. | activeLoans | UC-03 checks the member's number of active loans against the loan limit. |
| `Loan "0..*" --> "1" Member : borrower` | Each loan has exactly one borrower; a member has zero or more loans. | borrower | UC-04 closes the loan and fines its borrower; UC-07 sends overdue notices to the borrower. |
| `Loan "0..*" --> "1" Copy : copy` | Each loan is for exactly one copy; a copy can appear in many loans over time. | copy | UC-03 marks the copy on loan; UC-04 marks it available or reserved when the loan closes. |
| `Loan "0..*" --> "1" Librarian : issuedBy` | Each loan was issued by exactly one librarian; a librarian issues zero or more loans. | issuedBy | UC-03 records which librarian issued the loan. |
| `Reservation "0..*" --> "1" Book : book` | A reservation is for exactly one book; a book can have many reservations. | book | UC-05 queues reservations per book. |
| `Reservation "0..3" --> "1" Member : holder` | A member holds at most three reservations; each reservation has exactly one holder. | holder | UC-05, rule that a member may hold at most three reservations. |
| `Fine "0..1" --> "1" Loan : loan` | A fine is for exactly one loan; a loan has at most one fine. | loan | UC-04 issues a fine when an overdue loan is returned. |
| `Member "1" --> "0..*" Fine : openFines` | A member has zero or more fines; each fine belongs to exactly one member. | openFines | UC-03 refuses a borrow while the member has unpaid fines; UC-06 lets the member pay an open fine. |

Notes on the choices:

- Member/Loan is one association with both ends navigable. It is drawn as two directed lines so each direction keeps its own role name: UC-03 reads the member's `activeLoans`, and UC-04 reads the loan's `borrower` (the `member` field in the Task 4 mapping). This line is the "Loan reaches Member" half of the navigability rule in step 2.
- Reservations are ordered per book. The note attached to Reservation, `{ordered} per Book: first come, first served`, marks the Book end as an ordered set (UC-05).
- No end is stored twice. `Loan` has no `copy` or `member` attribute, `Reservation` has no `book` or `holder` attribute, and `Fine` has no `loan` attribute; those links are the lines above.
- `Author` stayed `authors: List<String>` on Book in Task 1, so step 6 adds no Book–Author line. The Member/Fine pair, which the starter left as a `?` line, is the `openFines` line.

## Task 3 — Generalization, interfaces and abstract classes

The diagram is in [`diagrams/task3-hierarchy.mmd`](diagrams/task3-hierarchy.mmd), with its rendered export at [`diagrams/task3-hierarchy.png`](diagrams/task3-hierarchy.png). It extends Task 2 by making `Member` abstract with `Student` and `Staff` subclasses, adding the abstract `FeePolicy` template-method hierarchy, and introducing the `NotificationChannel` and `PaymentGateway` interfaces along with their realizations and service associations.

### Abstract class vs. interface rationale

`Member` is an abstract class rather than an interface because `Student` and `Staff` share an *is-a* identity hierarchy along with common instance state (`name`, `email`, and `activeLoans`), a protected constructor to initialize that state, and concrete shared behaviour (`canBorrow()` and `activeLoans()`) that relies on the abstract borrowing rules (`maxLoans()` and `loanPeriodDays()`)—none of which an interface can hold. By contrast, `NotificationChannel` is an interface rather than an abstract class because it defines a pure capability contract (`supports` and `send`) with no shared state or constructor; unrelated delivery mechanisms such as `EmailChannel` and `SmsChannel` can implement it without being locked into a single inheritance hierarchy, allowing `NotificationService` to compose and swap multiple channels polymorphically.

### Hierarchy and implementation summary

| Type | Kind | Role / Rule |
|---|---|---|
| `Member` | abstract class | Holds shared state (`name`, `email`, `activeLoans`), concrete `canBorrow()`, and abstract `maxLoans()` / `loanPeriodDays()`. |
| `Student` | subclass of `Member` | Adds `studentNo` and `programme`; `5` loans, `14` days. |
| `Staff` | subclass of `Member` | Adds `department`; `10` loans, `30` days. |
| `FeePolicy` | abstract class | Defines `final compute(loan, today)` template method calling abstract `#fee(daysLate)` and `#cap()`. |
| `DailyFeePolicy` | subclass of `FeePolicy` | `0.50` per day late, capped at `20.00`. |
| `FlatFeePolicy` | subclass of `FeePolicy` | `5.00` flat fee once overdue, no cap. |
| `NotificationChannel` | interface | Contract for `supports(preference)` and `send(to, notification)`; realized by `EmailChannel` and `SmsChannel`. |
| `PaymentGateway` | interface | Contract for `charge(amount, token)`; realized by `StripePaymentGateway`. |
| `Money` | value-object (`<<record>>`) | Stores `BigDecimal amount` and `String currency` with `of`, `times`, `min`, `add`, and `isPositive`. |

## Task 4: Domain-to-JPA Translation & Merge Checklist

### Diagram-to-JPA Translation Table

| Diagram element | Java construct | JPA / Spring annotation or rule |
|---|---|---|
| Package / layer boundary | `edu.itc.library.{web,service,domain,repository,infrastructure}` | Component scan & `@EnableJpaRepositories` |
| Entity (`Loan`, `Member`, `Book`, `Copy`) | Mutable domain classes with `protected` no-arg constructors | `@Entity`, `@Id` |
| Inheritance hierarchy | `abstract class Member` with `Student` and `Staff` subclasses | `@Inheritance(strategy = InheritanceType.JOINED)` |
| Value object (`Email`, `Money`) | Immutable value types / records | `@Embeddable` / `@Embedded` |
| Many-to-one association | `Loan.member`, `Loan.copy`, `Copy.book` | `@ManyToOne` |
| One-to-many association | `Book.copies` | `@OneToMany` |
| Enum status | `CopyStatus` (`AVAILABLE`, `ON_LOAN`, etc.) | `@Enumerated` |
| Repository interface | `JpaLoanRepository` in `edu.itc.library.repository` | Spring Data JPA repository auto-detected on startup |

### JPA Deviations from Pure Domain Modeling

* **Non-`final` mapped fields:** Removed `final` from persisted fields on `Loan` and `Member` so Hibernate ORM 7.4.5 can hydrate and proxy entities reliably.
* **Protected no-arg constructors:** Added `protected Loan() {}` and `protected Member() {}` for JPA reflection while keeping Task 3 constructors (`Loan(LocalDate, LocalDate)`, `Loan(LocalDate, LocalDate, LocalDate)`) and `Student`/`Staff` constructors intact.
* **Transient in-memory state:** Marked `Member.activeLoans` with `@Transient` so unit tests (`canBorrow()`, `borrow(Copy, LocalDate)`) keep working without forcing a JPA collection mapping.
* **Task 3 compatibility:** Preserved `isOverdue(LocalDate)` and `daysLate(LocalDate)` on `Loan` alongside the overloaded `UUID`/`Member`/`Copy` Task 4 constructor.