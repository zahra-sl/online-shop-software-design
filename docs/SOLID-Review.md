# SOLID Review

This is our review of the Phase 1 code against the five SOLID principles, using the definitions from the SOLID workshop.
For each principle we looked for a real design smell first, and only changed the code when we found one.

All file paths are relative to `SE-P1-2/online-shop/src/main/java/org/example/`.

## Summary

| Principle | Result | Change |
|---|---|---|
| SRP | Already respected | None |
| OCP | Already respected | None |
| LSP | Already respected | None |
| ISP | Already respected | None (one possible small improvement noted) |
| DIP | One violation found in `OrderCli` | Fixed with the `PaymentSimulatorControl` interface (PR #1) |

## SRP - Single Responsibility Principle

A class should have only one reason to change (one axis of change).

- Each service handles one use-case area and keeps its own in-memory data:
  - `UserService`: accounts, login, password recovery, profile and addresses (`service/UserService.java:20-21`)
  - `ProductService`: catalog and categories (`service/ProductService.java:19-20`)
  - `InventoryService`: stock changes and stock history for the manager (`service/InventoryService.java:21-29`)
  - `CartService`: the customers' carts (`service/CartService.java:12`)
  - `OrderService`: checkout and orders (`service/OrderService.java:18`)
  - `PaymentService`: payments of orders (`service/PaymentService.java:14`)
  - `ReviewService`: reviews and ratings (`service/ReviewService.java:21-36`)
- Business rules are in the model, not in the services or the CLI. For example stock rules are in `Product` (`model/Product.java:113-121`, `model/Product.java:135`), the empty cart check is in `Cart` (`model/Cart.java:58-63`) and the payment result check is in `Payment` (`model/Payment.java:50`).
- The CLI classes only read input and print output. Each CLI class belongs to one menu.

We did not split the bigger services (`UserService`, `ProductService`). Their methods change for the same reason (the same user stories), and the workshop says an axis of change is only real if those changes actually happen (SOLID workshop p.5). Splitting them would add Needless Complexity.

## OCP - Open/Closed Principle

Software should be open for extension but closed for modification.

- The payment provider is behind the `PaymentGateway` interface (`service/PaymentGateway.java:8`). `PaymentService` only knows this interface (`service/PaymentService.java:13`, `:17`, `:28`), so a real gateway can be added as a new class without changing `PaymentService`.
- Sorting options are a data-driven enum: each option carries its own comparator (`model/ProductSortOption.java:7-14`, `:28-30`). Adding a new sort option means adding one enum constant; the sorting code itself does not change.
- The `switch` statements in the CLI (for example `cli/OrderCli.java:64`) select a menu option. They do not switch on object types, so they are not the OCP smell described in the workshop.

## LSP - Liskov Substitution Principle

Subtypes must be usable through their base type without breaking the program.

- The only type hierarchy in the code is `PaymentGateway`. It has two implementations: `SimulatedPaymentGateway` (`service/SimulatedPaymentGateway.java:7`) and a test stub written as a lambda (`SE-P1-2/online-shop/src/test/java/org/example/service/CartOrderPaymentTest.java:208-209`).
- Both keep the contract: `charge` always returns a `PaymentResult`, and `PaymentService` decides success only with `PaymentResult.confirms` (`model/PaymentResult.java:13`). Even the test stub that approves a wrong amount is handled correctly: the payment becomes FAILED and the order is not paid (test `us25ApprovedPaymentWithWrongAmountDoesNotPayTheOrder`).
- Customer and manager are not subclasses of `User`. They are a `UserRole` value (`model/UserRole.java:3-6`) checked by `Session` (`model/Session.java:35-39`), so there is no inheritance that could break substitution.

## ISP - Interface Segregation Principle

Clients should not be forced to depend on methods they do not use.

- Both interfaces in the project are small and have one method each: `PaymentGateway.charge` and `PaymentSimulatorControl.declineNextPayment`.
- `SimulatedPaymentGateway` implements both, but each client only sees the part it needs: `PaymentService` uses it as a `PaymentGateway`, and `OrderCli` uses it as a `PaymentSimulatorControl`. This is the same idea as the TimedDoor and TimerClient example in the workshop (SOLID workshop pp.13-14).
- Possible small improvement (not done): `ReviewService` depends on the whole `OrderService` but only calls `hasPurchased` (`service/ReviewService.java:43`). A one-method interface would make this narrower. We left it because it is a stable class in the same layer and the change would add little; the workshop also warns against premature abstraction (SOLID workshop p.9).

## DIP - Dependency Inversion Principle

High-level modules should depend on abstractions, and classes should not hold references to volatile concrete classes (SOLID workshop p.17).

### The problem we found

Before the refactor, `OrderCli` imported and stored the concrete class `SimulatedPaymentGateway` only to call `declineNextPayment()` (the simulator question "Should the gateway approve this payment?"). A simulator is a volatile class: in a real shop it would be replaced, so the CLI should not depend on it directly.

### The fix (PR #1)

- New interface `PaymentSimulatorControl` with one method, `declineNextPayment()`, in the `service` package (`service/PaymentSimulatorControl.java:3-5`). It is in `service` and not in `cli`, otherwise the `service` layer would depend on the `cli` layer.
- `SimulatedPaymentGateway` implements `PaymentGateway` and `PaymentSimulatorControl` (`service/SimulatedPaymentGateway.java:7`).
- `OrderCli` now depends on the interface: import, field and constructor parameter (`cli/OrderCli.java:11`, `:19`, `:26`) and the call (`cli/OrderCli.java:111`).
- `Main` did not change. It still creates one simulator and passes it to both `PaymentService` and `OrderCli` (`Main.java:30-31`, `:46`).

The new interface is not just a copy of the simulator class. It only describes what the CLI needs from it (one method), and `charge` stays in `PaymentGateway`.

### Result

- All 121 tests pass after the change, and no test had to be changed.
- The program behaves the same: the checkout and payment prompts, their order and the results did not change.

### Other dependencies we checked

- Services depend on other concrete services (for example `OrderService` uses `CartService` and `ProductService`, `service/OrderService.java:16-17`). These are stable classes in the same layer, and the workshop says the rule does not need to be applied to concrete classes that rarely change (SOLID workshop p.17).
- The CLI depends on the services and the services depend on the model, which is the correct direction for the layers. The model does not import anything from `service` or `cli`.
- All objects are created and connected only in `Main` (`Main.java:25-48`). Constructor injection is used everywhere, but as the workshop says, DIP is about the direction of dependencies and is not the same as Dependency Injection (SOLID workshop p.19).
