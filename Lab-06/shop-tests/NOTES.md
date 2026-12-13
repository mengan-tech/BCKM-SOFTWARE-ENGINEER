# Lab-06 notes

Fill this file in while you work. The grader reads it.

## Bugs found in `src/main` (Tasks 1 to 5)

Do not fix them yet: write down the class, what you expected and what happened. The challenge is where you fix bugs.

-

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

| Test class            | Kind                    | Time |
| --------------------- | ----------------------- | ---- |
| MoneyTest             | unit                    |      |
| ProductControllerTest | web slice               |      |
| ProductRepositoryTest | JPA slice               |      |
| JwtFilterTest         | web slice with security |      |

## Task 5: coverage

Line coverage of the whole project: ... %

The three classes with the lowest coverage:

1.
2.
3.

## Other observations

-
