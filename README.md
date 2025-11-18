# Grocery Shop Stock & Delivery Management System

Java 17 console application demonstrating how data structures (linked lists, queues, stacks, arrays, binary search, bubble/quick sort) can drive an automated inventory & delivery workflow for a grocery shop.

## Features

- JavaFX desktop UI with login, inventory, and delivery tabs
- Linked-list inventory with add/update/delete actions
- Automatic low-stock alerts and restock helpers
- Binary search, bubble sort, and quick sort views
- FIFO delivery queue with stack-based undo

## Running (JavaFX UI)

```bash
mvn clean package
mvn javafx:run
```

Use the on-screen login (`admin / admin123` or `delivery / deliver123`) to open the dashboard.

## Optional CLI Mode

```bash
mvn clean package
java -cp target/grocery-management-1.0.0.jar com.grocery.app.Main
```

Log in with `admin / admin123` or `delivery / deliver123`.

