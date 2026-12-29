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