# Online Shop - Software Design Project (Phase 2)

In Phase 1 we analysed the requirements (Domain Stories and User Stories), designed the domain model and implemented
the shop with a layered design. In Phase 2 we modelled the implemented code with UML, reviewed it against the SOLID
principles and refactored it where needed, and managed the work with Git and GitHub.

## Features

The program implements the 36 user stories of Phase 1:

- **Accounts:** register, log in and out, password recovery, profile and address book
- **Catalog:** list products, product details, search, filter, sort, categories (also available to guests)
- **Cart:** add products, view the cart, change quantity, remove a product, empty the cart
- **Checkout and payment:** choose a shipping address, see the final amount, place the order, pay with a simulated
  payment gateway, retry a failed payment
- **Orders:** order history and order details
- **Reviews:** customers who bought a product can review and rate it
- **Manager:** inventory and stock history, create, edit and deactivate products, view and filter all orders

All data is kept in memory while the program runs. There is no database.

## Technologies

- Java 17
- Maven (build)
- JUnit 5 (tests only)
- PlantUML (only for the diagram sources in `docs/diagrams`)

## Repository structure

```
online-shop-software-design/
├── README.md
├── .gitignore
├── SE-P1-2/                              our Phase 1 submission (the code is updated in Phase 2)
│   ├── Domain-Model-40213002-40213003.pdf   Phase 1 domain model document
│   └── online-shop/                         the Java project (Maven)
│       ├── pom.xml
│       └── src/
│           ├── main/java/org/example/
│           │   ├── Main.java             creates and connects all objects, then starts the menu
│           │   ├── cli/                  presentation layer: console menus
│           │   ├── service/              application services with in-memory storage
│           │   └── model/                entities, value objects and business rules
│           └── test/java/org/example/    JUnit tests (121 tests)
└── docs/
    ├── Phase2-Design-Document.pdf        the Phase 2 design document (in Persian)
    ├── SOLID-Review.md                   our SOLID review and the refactor
    └── diagrams/                         UML diagrams: PlantUML sources (.puml) and images (.png)
```

The code follows the layers `Main -> cli -> service -> model`. The model does not depend on any other layer.
Storage is not a separate layer: each service keeps its data in private maps.

## How to run

### Prerequisites

- JDK 17 or newer
- Maven 3, or IntelliJ IDEA (it includes Maven)

### With IntelliJ IDEA

1. Choose **File > Open**, select `SE-P1-2/online-shop/pom.xml` and choose **Open as Project**.
2. If IntelliJ asks for an SDK, choose Java 17.
3. Run `org.example.Main`.
4. To run the tests, right-click `src/test/java` and choose **Run 'All Tests'**.

### From the terminal

From the folder `SE-P1-2/online-shop`:

```bash
mvn clean package
```

This compiles the code, runs all tests and builds `target/online-shop-1.0-SNAPSHOT.jar`. Then start the program:

```bash
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

To run only the tests:

```bash
mvn test
```

Note: on some Windows systems Java cannot start the program from a folder whose path contains non-English
characters. If you get `Could not find or load main class org.example.Main`, move the project to a path with
English letters only (for example `C:\dev\`).

### Demo accounts

The program creates sample data when it starts:

| Role | Email | Password |
|---|---|---|
| Manager | `manager@shop.test` | `manager123` |
| Customer | `sara@shop.test` | `sara1234` |

The payment gateway is simulated: before each payment the program asks whether the gateway should approve it,
so both a successful and a failed payment can be tried.

## Design document

The Phase 2 design document is [docs/Phase2-Design-Document.pdf](docs/Phase2-Design-Document.pdf). It contains our
details and the task division, a short introduction to the system, all UML diagrams with explanations, and the SOLID
review with the refactor.

## UML diagrams

All diagrams are based on the final code and are in `docs/diagrams`:

| Diagram | Files |
|---|---|
| Class diagram (4 sheets) | `class-diagram-1-model-users-shopping`, `class-diagram-2-model-catalog`, `class-diagram-3-services`, `class-diagram-4-cli` |
| Object diagram | `object-diagram` |
| Activity diagram (checkout and payment) | `activity-diagram` |
| Component diagram | `component-diagram` |
| Deployment diagram | `deployment-diagram` |
| Sequence diagram (paying an order) | `sequence-diagram` |

Each diagram has a `.puml` source file and a `.png` image. To render a diagram again with PlantUML:

```bash
java -DPLANTUML_LIMIT_SIZE=16384 -jar plantuml.jar -tpng docs/diagrams/class-diagram-3-services.puml
```

The size option is needed because some sheets are larger than PlantUML's default limit.

## SOLID review

We reviewed the code against all five SOLID principles (details in [docs/SOLID-Review.md](docs/SOLID-Review.md)).
SRP, OCP, LSP and ISP were already respected. We found one Dependency Inversion problem: `OrderCli` depended on the
concrete class `SimulatedPaymentGateway` only to call `declineNextPayment()`. We added the interface
`PaymentSimulatorControl` in the `service` package, `SimulatedPaymentGateway` implements it, and `OrderCli` now depends
on the interface. The behaviour of the program did not change and all 121 tests still pass.

## Git workflow

- `main`: the final, stable version
- `develop`: integration branch
- `member-1` and `member-2` : personal branches created from `develop`
- `feature/...`: one branch for each task, created from the owner's personal branch

Each feature is merged into its owner's personal branch through a pull request. Personal branches are merged into
`develop` through pull requests reviewed by the other member, and the final version is merged from `develop` into
`main`. Feature branches are never merged directly into `develop` or `main`. Merged branches are kept, so the
history of each member stays visible.

Commit messages follow the format `<type>: <short summary>` with the types `init`, `feat`, `fix`, `style`,
`refactor`, `docs` and `chore`.
