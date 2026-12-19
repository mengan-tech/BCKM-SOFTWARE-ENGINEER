# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

- `PricingService.discounted`: rounds with `HALF_EVEN`, but its Javadoc promises half-up like `Money.percentOff`.
  50 % off 0.05 should be 0.03; it returns 0.02.
- `ProductService.restock`: the stock must never go below zero, but the check is off by one.
  Removing 6 units from a stock of 5 should throw `InsufficientStockException`; it succeeds and leaves -1.
- `ProductService.search`: spaces around the query should not matter, but the query is not trimmed.
  `"  key "` should search for `"key"`; the repository receives `"  key "`.

All three are now fixed in `src/main`. `regression/FixedBugsTest` has a test for each one; those tests failed before the
fix and pass after it. The fixes: round with `HALF_UP`, reject when `stock + delta < 0`, and `strip()` the query.

## Task 3: the strict-stubs failure

Paste the `UnnecessaryStubbingException` message here, then say how you fixed the test.

```text
 [ERROR]   ProductServiceTest.getReturnsExistingProduct » UnnecessaryStubbing
Unnecessary stubbings detected.
Clean & maintainable test code requires zero unnecessary code.
Following stubbings are unnecessary (click to navigate to relevant line of code):
  1. -> at edu.itc.shop.service.ProductServiceTest.getReturnsExistingProduct(ProductServiceTest.java:90)
Please remove unnecessary stubbings or use 'lenient' strictness. More info: javadoc for UnnecessaryStubbingException class.
```

## Task 4: how long do the tests take?

| Test class            | Kind                    | Time   |
| --------------------- | ----------------------- | ------ |
| MoneyTest             | unit                    | 0.07 s |
| ProductControllerTest | web slice               | 0.36 s |
| ProductRepositoryTest | JPA slice               | 0.16 s |
| ProductQueryTest      | JPA slice with `@Sql`   | 3.76 s |
| JwtFilterTest         | web slice with security | 2.08 s |

`ProductQueryTest` and `JwtFilterTest` run first in their slice, so their times include starting the Spring context.
`ProductRepositoryTest` and `ProductControllerTest` reuse that cached context. `MoneyTest` needs no Spring at all.

## Task 5: coverage

Line coverage of the whole project: 86.3 % (252 of 292 lines). The gate leaves out `ShopApplication` and the DTOs and
sees 90.7 %, so the required 80 % is met.

The three classes with the lowest coverage:

1. `ShopApplication`: 25.0 % (the demo data and the demo price API only exist in the `dev` profile)
2. `ProductPageController`: 33.3 % (no test opens the HTML page yet)
3. `ApiExceptionHandler`: 75.0 % (the two 409 answers and the 503 answer are not tested)

## Other observations

- Looking for `ß` ignoring case gives different results: H2 turns it into `SS` and also finds "Glass Cleaner" and
  "Wireless Mouse", PostgreSQL finds only "Fußball". `ProductRepositoryPostgresIT` covers this.
- An open VS Code rebuilds `target/classes` too. If it does that during a Maven run, a test can fail with
  "Unknown tax table". Run Maven again or close the editor.
