# Library Management System

A console-based Library Management System built in **core Java 17+**, demonstrating clean architecture, OOP principles, SOLID design, and classic design patterns.

---

## Table of Contents
- [Features](#features)
- [Quick Start](#quick-start)
- [Project Structure](#project-structure)
- [Architecture & Design](#architecture--design)
- [Class Diagram](#class-diagram)
- [Design Patterns](#design-patterns)
- [SOLID Principles](#solid-principles)
- [Menu Reference](#menu-reference)
- [Sample Session](#sample-session)

---

## Features

### Core
| Feature | Description |
|---|---|
| Book Management | Add, remove, update, and search books (by title / author / ISBN) |
| Patron Management | Register patrons, update info, view full borrowing history |
| Lending | Checkout with auto due-date, return with overdue detection |
| Inventory | Real-time summary of available vs checked-out vs reserved stock |

### Extensions (all implemented)
| Feature | Description |
|---|---|
| Multi-Branch | Multiple library locations; books belong to a branch |
| Book Transfer | Move available books between branches |
| Reservations | FIFO reservation queue per book; patron notified on return |
| Recommendations | Genre + author + collaborative-filter scoring algorithm |
| Logging | Append-only `library.log` file; every write is timestamped |
| Observer Events | Checkout, return, transfer, reservation — all fire domain events |

---

## Quick Start

### Prerequisites
- Java 17 or higher (`java -version`)
- `javac` (JDK, not just JRE)

### Compile & Run

```bash
# From the project root (LibraryMS/)
mkdir -p out/classes

# Compile all sources
find src/main/java -name "*.java" | xargs javac -d out/classes

# Run
java -cp out/classes library.ui.LibraryConsoleApp
```

The application seeds **2 branches**, **8 books**, and **3 patrons** automatically so you can explore straight away.

---

## Project Structure

```
LibraryMS/
└── src/main/java/library/
    ├── model/              # Domain entities (Book, Patron, LendingRecord, Branch, Reservation)
    ├── service/            # Business logic layer
    │   ├── BookService.java
    │   ├── PatronService.java
    │   ├── LendingService.java
    │   ├── BranchService.java
    │   ├── ReservationService.java
    │   └── RecommendationService.java
    ├── repository/         # Data access layer (interfaces + in-memory impls)
    ├── strategy/           # Search strategies (Strategy pattern)
    ├── observer/           # Event publisher + observer (Observer pattern)
    ├── factory/            # Object creation (Factory pattern)
    ├── exception/          # Domain-specific unchecked exceptions
    ├── logging/            # LibraryLogger façade (file + stderr)
    ├── util/               # DisplayUtil — console formatting helpers
    └── ui/                 # LibraryConsoleApp — composition root + menu loop
```

---

## Architecture & Design

The system follows a classic **Layered Architecture**:

```
┌─────────────────────────────────────┐
│            UI Layer                 │  LibraryConsoleApp
├─────────────────────────────────────┤
│          Service Layer              │  *Service classes
├─────────────────────────────────────┤
│        Repository Layer             │  *Repository interfaces & InMemory impls
├─────────────────────────────────────┤
│          Domain / Model             │  Book, Patron, LendingRecord, Branch …
└─────────────────────────────────────┘
```

**Key decisions:**
- Services depend on **repository interfaces**, not concrete implementations → easy to swap for a database later.
- The UI layer wires everything together in one place (*Composition Root*) — no `new` calls inside service code.
- Domain objects are plain POJOs — no framework annotations.

---

## Class Diagram

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                         LIBRARY MANAGEMENT SYSTEM                            │
└──────────────────────────────────────────────────────────────────────────────┘

 ╔══════════════╗           ╔════════════════╗          ╔══════════════════╗
 ║    Book      ║           ║    Patron      ║          ║  LendingRecord   ║
 ╠══════════════╣           ╠════════════════╣          ╠══════════════════╣
 ║ -isbn        ║     ┌────▶║ -patronId      ║◀────┐    ║ -recordId        ║
 ║ -title       ║     │     ║ -name          ║     │    ║ -checkoutDate    ║
 ║ -author      ║     │     ║ -email         ║     │    ║ -dueDate         ║
 ║ -pubYear     ║     │     ║ -phone         ║     │    ║ -returnDate      ║
 ║ -genre       ║     │     ║ -borrowHistory ║─────┼───▶║ +isOverdue()     ║
 ║ -status      ║◀────┼─────║ -genrePref     ║     │    ╚══════════════════╝
 ║ -branchId    ║     │     ║ +getTopGenres()║     │              │
 ╚══════════════╝     │     ╚════════════════╝     │              │ has-a
        │             │                            │              ▼
        │ belongs-to  │     ╔════════════════╗     │    ╔══════════════════╗
        ▼             │     ║    Branch      ║     │    ║  Reservation     ║
 ╔══════════════╗     │     ╠════════════════╣     │    ╠══════════════════╣
 ║  BookStatus  ║     │     ║ -branchId      ║     │    ║ -reservationId   ║
 ╠══════════════╣     │     ║ -name          ║     │    ║ -isbn            ║
 ║ AVAILABLE    ║     │     ║ -inventory     ║     │    ║ -patronId        ║
 ║ CHECKED_OUT  ║     │     ║ +addBook()     ║     │    ║ -status (enum)   ║
 ║ RESERVED     ║     │     ║ +transferBook()║     │    ╚══════════════════╝
 ║ TRANSFERRED  ║     │     ╚════════════════╝     │
 ╚══════════════╝     │                            │
                      │                            │
 ─────────────────────────── SERVICE LAYER ─────────────────────────────────

 ╔══════════════════╗   ╔═══════════════════╗   ╔═══════════════════════╗
 ║   BookService    ║   ║  PatronService    ║   ║   LendingService      ║
 ╠══════════════════╣   ╠═══════════════════╣   ╠═══════════════════════╣
 ║ -bookRepo        ║   ║ -patronRepo       ║   ║ -lendingRepo          ║
 ║ -publisher       ║   ║                   ║   ║ -bookService          ║
 ║ -titleStrategy   ║   ║ +addPatron()      ║   ║ -patronService        ║
 ║ -authorStrategy  ║   ║ +updatePatron()   ║   ║ -reservationService   ║
 ║ -isbnStrategy    ║   ║ +getAllPatrons()   ║   ║                       ║
 ║ +addBook()       ║   ╚═══════════════════╝   ║ +checkoutBook()       ║
 ║ +removeBook()    ║                           ║ +returnBook()         ║
 ║ +searchByTitle() ║   ╔═══════════════════╗   ║ +getOverdueRecords()  ║
 ║ +searchByAuthor()║   ║  BranchService    ║   ╚═══════════════════════╝
 ║ +searchByIsbn()  ║   ╠═══════════════════╣
 ╚══════════════════╝   ║ -branches (Map)   ║   ╔═══════════════════════╗
          │             ║ +addBranch()      ║   ║ ReservationService    ║
          │ uses        ║ +transferBook()   ║   ╠═══════════════════════╣
          ▼             ╚═══════════════════╝   ║ -reservationQueues    ║
 ╔══════════════════╗                           ║ +reserveBook()        ║
 ║ «interface»      ║   ╔═══════════════════╗   ║ +cancelReservation()  ║
 ║ SearchStrategy   ║   ║RecommendationSvc  ║   ║ +fulfillNext()        ║
 ╠══════════════════╣   ╠═══════════════════╣   ╚═══════════════════════╝
 ║ +search()        ║   ║ +getRecommend.()  ║
 ╚══════════════════╝   ║  (genre+author+   ║
        △               ║   collab filter)  ║
        │               ╚═══════════════════╝
  ┌─────┴─────────┐
  │               │
 ╔════════════╗ ╔══════════════╗ ╔══════════════╗
 ║TitleSearch ║ ║AuthorSearch  ║ ║IsbnSearch    ║
 ╚════════════╝ ╚══════════════╝ ╚══════════════╝

 ──────────────────────── REPOSITORY LAYER ────────────────────────────────

 ╔══════════════════╗   ╔══════════════════╗   ╔══════════════════╗
 ║ «interface»      ║   ║ «interface»      ║   ║ «interface»      ║
 ║ BookRepository   ║   ║ PatronRepository ║   ║ LendingRepository║
 ╚══════════════════╝   ╚══════════════════╝   ╚══════════════════╝
        △                      △                      △
        │                      │                      │
 ╔══════════════════╗   ╔══════════════════╗   ╔══════════════════╗
 ║InMemoryBookRepo  ║   ║InMemoryPatronRepo║   ║InMemoryLendingRep║
 ╚══════════════════╝   ╚══════════════════╝   ╚══════════════════╝

 ──────────────────────── OBSERVER PATTERN ────────────────────────────────

 ╔══════════════════════╗        ╔══════════════════════╗
 ║LibraryEventPublisher ║        ║ «interface»          ║
 ║  (Singleton)         ║◀──────▶║ LibraryEventObserver ║
 ╠══════════════════════╣        ╚══════════════════════╝
 ║ -observers (List)    ║                  △
 ║ +subscribe()         ║                  │
 ║ +unsubscribe()       ║     ╔════════════════════════╗
 ║ +publish(BookEvent)  ║     ║ConsoleNotificationObs  ║
 ╚══════════════════════╝     ╚════════════════════════╝

 ╔══════════════════╗
 ║   BookEvent      ║
 ╠══════════════════╣
 ║ type (EventType) ║ ← BOOK_ADDED, BOOK_CHECKED_OUT, BOOK_RETURNED,
 ║ book             ║   BOOK_TRANSFERRED, RESERVATION_NOTIFIED
 ║ patron           ║
 ║ message          ║
 ╚══════════════════╝

 ──────────────────────── FACTORY PATTERN ─────────────────────────────────

 ╔══════════════════╗        ╔══════════════════╗
 ║   BookFactory    ║        ║  PatronFactory   ║
 ╠══════════════════╣        ╠══════════════════╣
 ║ +createBook(...) ║        ║ +createPatron()  ║
 ║   (overloaded)   ║        ║  (auto-gen ID)   ║
 ╚══════════════════╝        ╚══════════════════╝
```

---

## Design Patterns

### 1. Observer Pattern
**Classes:** `LibraryEventPublisher`, `LibraryEventObserver`, `ConsoleNotificationObserver`, `BookEvent`

All significant state changes (checkout, return, transfer, reservation fulfillment) fire a `BookEvent` through the singleton publisher. Any number of observers can subscribe — the notification system is decoupled from business logic. Adding an email or SMS observer requires zero changes to service code.

### 2. Strategy Pattern
**Classes:** `SearchStrategy`, `TitleSearchStrategy`, `AuthorSearchStrategy`, `IsbnSearchStrategy`

Book search is delegated to a pluggable strategy injected into `BookService`. New search algorithms (e.g. full-text, fuzzy) can be added without touching the service — this is the Open/Closed Principle in action.

### 3. Factory Method Pattern
**Classes:** `BookFactory`, `PatronFactory`

Object creation is centralised. `PatronFactory.createPatron(name, email, phone)` auto-generates a UUID-based patron ID so callers never construct domain objects raw. Switching ID schemes or adding validation is a single-file change.

### 4. Repository Pattern
**Classes:** `BookRepository`, `PatronRepository`, `LendingRepository` (interfaces) + `InMemory*` implementations

Separates persistence from business logic. Services depend on interfaces — the in-memory implementation can be replaced with JDBC or JPA without touching a single service class.

---

## SOLID Principles

| Principle | How it's applied |
|---|---|
| **S** — Single Responsibility | Each class has one reason to change: `BookService` manages books, `LendingService` manages lending, `LibraryLogger` handles logging, `DisplayUtil` handles console formatting. |
| **O** — Open/Closed | `SearchStrategy` is open for extension (new strategy classes) and closed for modification (no changes to `BookService`). Likewise, new observer types can be added without touching `LibraryEventPublisher`. |
| **L** — Liskov Substitution | `InMemoryBookRepository` is a proper substitution for `BookRepository`; all three `SearchStrategy` implementations satisfy the interface contract completely. |
| **I** — Interface Segregation | `BookRepository`, `PatronRepository`, and `LendingRepository` are separate narrow interfaces — services only depend on the contract they need. |
| **D** — Dependency Inversion | Services receive repository interfaces (not concrete classes) via constructor injection. `LibraryConsoleApp` (the composition root) is the only place that constructs concrete implementations. |

---

## Menu Reference

```
MAIN MENU
 1. Book Management        → add / remove / update / search books
 2. Patron Management      → register / update / view history
 3. Lending                → checkout / return / view overdue
 4. Inventory              → summary dashboard
 5. Branch Management      → add branch / view books / transfer
 6. Reservations           → reserve / cancel / list
 7. Recommendations        → personalised list by patron ID
 0. Exit
```

---

## Sample Session

```
╔══════════════════════════════════════════╗
║    Library Management System  v1.0       ║
╚══════════════════════════════════════════╝

  ✓ Sample data loaded (2 branches, 8 books, 3 patrons).

  Select option: 3        ← Lending menu

  Option: 1               ← Checkout
  Book ISBN: 978-0-06-112008-4
  Patron ID: P001
[NOTIFICATION] [BOOK_CHECKED_OUT] 'To Kill a Mockingbird' checked out by Alice Johnson — due 2026-05-10
  ✓ Checked out. Record: LR-A1B2C3D4  Due: 2026-05-10

  Option: 2               ← Return
  Book ISBN: 978-0-06-112008-4
[NOTIFICATION] [BOOK_RETURNED] 'To Kill a Mockingbird' returned by Alice Johnson
  ✓ Returned 'To Kill a Mockingbird'.
```

All events are written to `library.log` in the working directory.

---

## Logging

Events are appended to `library.log`:

```
[2026-04-26 14:32:01] [INFO] [BookService] Book added: 978-0-06-112008-4 - To Kill a Mockingbird
[2026-04-26 14:32:05] [INFO] [LendingService] Checkout: Book '978-0-06-112008-4' to Patron 'P001', due 2026-05-10
[2026-04-26 14:32:09] [INFO] [LendingService] Return: Book '978-0-06-112008-4' returned by Patron 'P001'
```

---

## Extension Points

| Extension | Where to plug in |
|---|---|
| Database persistence | Implement `BookRepository` / `PatronRepository` / `LendingRepository` with JDBC |
| Email / SMS notifications | Implement `LibraryEventObserver`, subscribe in `LibraryConsoleApp` |
| Advanced search | Implement `SearchStrategy`, inject into `BookService` |
| REST API | Add a controller layer on top of the service layer; no service changes needed |
| Fine calculation | Add a `FineService` that queries `LendingService.getOverdueRecords()` |
