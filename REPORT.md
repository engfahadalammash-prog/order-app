# Report

> Draft: sentences marked **TODO** need your own observations from your own runs.
> Reword everything in your own words before you submit.

## 1. Which defect did you find first, and which test exposed it? What was the fix?

I found two defects. Both are in `OrderService`.

- **Quantity zero was accepted.** The check was `quantity < 0`, so a quantity of 0 passed
  validation and created an order with total 0. It was exposed by the unit test
  `zeroQuantityIsRejected` and by the API test "quantity of zero returns 400" (the API
  returned 201 instead of 400). Fix: `quantity <= 0`.
- **The discount started at exactly 100.** The code used `subtotal >= 100`, but the README says
  the discount applies when the subtotal is *greater than* 100. It was exposed by the boundary
  test `subtotalOfExactlyHundredHasNoDiscount` (4 x 25 returned 90 instead of 100). Fix: `subtotal > 100`.

**TODO:** write which of the two you saw fail first.

## 2. Which level gave feedback fastest? Which was slowest?

**TODO:** fill in the times from the Actions tab or your terminal, for example:
unit-tests job: ___ s, api-tests job: ___ s. Say which was faster and why
(unit tests need no running server and no HTTP; API tests wait for Spring Boot to start).

## 3. Why do the slower tests run last, and what would happen to the pipeline time if you reversed the order?

The unit tests are the cheapest, so they run first. If they fail, the pipeline stops and the
API job (which has to start the whole backend) never runs. If the order were reversed, a simple
logic mistake would only be reported after the backend has been started and the API tests have run,
so a red pipeline would take longer. **TODO:** add the real numbers you saw.

The UI level was not implemented (I chose unit + API, as allowed by the instructor).

## 4. What did you have to change in the tests so they could run on the pipeline and not only on your machine?

**TODO:** write what you actually changed. Points that apply to this project:
the backend has to be started in the background and the job has to wait until it answers
(`curl` loop) before the tests start; the tests use `baseURL` from the Playwright config instead of
a hard-coded address; Java 25 and Node are installed by the workflow; the Spring Boot version was raised
because 3.5.0 predates Java 25 support.

## 5. One test that was flaky or failed for a reason you did not expect

**TODO:** describe a real failure you hit and its cause. Do not invent one.
