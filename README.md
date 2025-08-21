# Ticket Service Coding Exercise

## Objective
This is a coding exercise that demonstrates the ability to implement a small ticketing service.  
You will be assessed on:
- Writing clean, reusable, and well-tested code.
- Correctly applying and enforcing the business rules.

---

## Business Rules

- There are **3 types of tickets**: **Infant**, **Child**, and **Adult**.
- Ticket prices vary by type:

| Ticket Type | Price |
|-------------|-------|
| INFANT      | £0    |
| CHILD       | £15   |
| ADULT       | £25   |

- Multiple tickets can be purchased at once.
- A **maximum of 25 tickets** may be purchased in a single transaction.
- **Infants do not pay for tickets and do not get seats** (they sit on an Adult’s lap).
- **Child and Infant tickets cannot be purchased without at least one Adult ticket.**
- The purchaser declares how many and what type of tickets they want to buy.
- There are two existing external services:
    - `TicketPaymentService` — responsible for taking payments.
    - `SeatReservationService` — responsible for reserving seats.

---

## Constraints

- The `TicketService` interface **CANNOT** be modified.
- Code inside the `thirdparty.*` packages **CANNOT** be modified.
- The `TicketTypeRequest` **SHOULD** be immutable.

---

## Assumptions

- All accounts with an ID greater than zero are valid.
- All valid accounts have sufficient funds for any number of tickets.
- `TicketPaymentService` is reliable and will always succeed.
- `SeatReservationService` is reliable and will always succeed.

---

## Task

Provide a working implementation of `TicketService` that:
1. Validates the purchase request against all business rules.
2. Calculates the total payment and calls `TicketPaymentService.makePayment`.
3. Calculates the number of seats to reserve and calls `SeatReservationService.reserveSeat`.
4. Rejects any invalid purchase requests (e.g., no Adult tickets with Children/Infants, exceeding 25 tickets, invalid account ID).

---

## How to Run

1. Clone the repository.
2. Build the project with Maven/Gradle.
3. Run the unit tests to validate the implementation.

---

## Example Purchase Flow

- Request:
    - 2 Adult tickets, 1 Child ticket, 1 Infant ticket.
- Validation passes (Adult ticket present, under 25 tickets).
- Total payment = `(2 × £25) + (1 × £15) + (1 × £0)` = **£65**.
- Seats reserved = `2 Adults + 1 Child` = **3 seats** (Infant excluded).
- Calls:
    - `TicketPaymentService.makePayment(accountId, 65)`
    - `SeatReservationService.reserveSeat(accountId, 3)`

---

## Testing

- Ensure invalid requests throw an `InvalidPurchaseException`.
- Example invalid cases:
    - Account ID ≤ 0.
    - No tickets requested.
    - More than 25 tickets requested.
    - Child/Infant tickets without at least one Adult.  
