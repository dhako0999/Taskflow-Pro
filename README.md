

# TaskFlow Pro


TaskFlow Pro is a Java-based CLI task and workflow manager designed to demonstrate real-world backend engineering concepts such as persistence and dependency management.


# Features

- Create, view, list, complete, and delete tasks
- READY / BLOCKED / OVERDUE task labels
- Persistent data storage (JSON)
- CSV export for reporting


# Tech Stack

- Java 21 
- Maven
- Jackson (SJON + Java Time)
- JUnit 5

# Architecture

- `storage` - persistence layer (JSON repository)
- `cli` - command-line interface, user interaction

#Design Highlights

- Separation of concerns across layers




