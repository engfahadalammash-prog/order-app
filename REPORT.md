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

An error occurred in the subtotalOfExactlyHundredHasNoDiscount test First 
The error message was:   expected: <100.0> but was: <90.0>  
Then zeroQuantityIsRejected The error message was: Expected java.lang.IllegalArgumentException to be thrown, but nothing was 

## 2. Which level gave feedback fastest? Which was slowest?

The time display for me shows up with strange symbols, like this:  Total time:  ┘ت┘ر.┘ت┘ث┘ر  s 
BUT IN GIT WAS : unit-tests 11s ; api-tests 27s.

## 3. Why do the slower tests run last, and what would happen to the pipeline time if you reversed the order?

The unit tests are the cheapest, so they run first. If they fail, the pipeline stops and the
API job (which has to start the whole backend) never runs. If the order were reversed, a simple
logic mistake would only be reported after the backend has been started and the API tests have run,
so a red pipeline would take longer. The fastest to fail does so first, thereby saving time and The time display for me shows up with strange symbols, like this:  Total time:  ┘ت┘ر.┘ت┘ث┘ر  s 
BUT IN GIT WAS : unit-tests 11s ; api-tests 27s. 
## 4. What did you have to change in the tests so they could run on the pipeline and not only on your machine?

Running the backend in the background, waiting for it using a `curl` loop, and installing Java and Node in the workflow.
## 5. One test that was flaky or failed for a reason you did not expect

The requirements were more extensive than I expected, and I did not anticipate that completing the project would take so much time.
