package com.grocery.app;

import com.grocery.controller.AuthenticationController;
import com.grocery.controller.DeliveryController;
import com.grocery.controller.InventoryController;
import com.grocery.model.DeliveryRequest;
import com.grocery.model.InventoryItem;
import com.grocery.model.User;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final AuthenticationController authenticationController = new AuthenticationController();
    private final InventoryController inventoryController = new InventoryController();
    private final DeliveryController deliveryController = new DeliveryController();

    private Main() {
        seedData();
    }

    private void seedData() {
        inventoryController.addItem(new InventoryItem("ITM-100", "Red Apples", "FRUIT", 120, 0.75, 40, "V-001"));
        inventoryController.addItem(new InventoryItem("ITM-200", "Basmati Rice 1kg", "GRAINS", 80, 3.45, 30, "V-002"));
        inventoryController.addItem(new InventoryItem("ITM-300", "Whole Milk", "DAIRY", 45, 1.80, 25, "V-003"));
        inventoryController.addItem(new InventoryItem("ITM-400", "Brown Bread", "BAKERY", 18, 2.10, 20, "V-004"));

    }

    private void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            Optional<User> loggedIn = authenticate(scanner);
            if (loggedIn.isEmpty()) {
                System.out.println("Authentication failed. Exiting...");
                return;
            }
            System.out.printf("Welcome %s (%s)%n", loggedIn.get().getUsername(), loggedIn.get().getRole());
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt(scanner, "Select option: ");
                switch (choice) {
                    case 1 -> displayInventory();
                    case 2 -> addItem(scanner);
                    case 3 -> updateStock(scanner);
                    case 4 -> showLowStock();
                    case 5 -> searchItem(scanner);
                    case 6 -> createDelivery(scanner);
                    case 7 -> processDelivery();
                    case 8 -> undoDelivery();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option");
                }
            }
        }
    }

    private Optional<User> authenticate(Scanner scanner) {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        return authenticationController.login(username, password);
    }

    private void printMenu() {
        System.out.println("\n==== Grocery Shop Stock & Delivery Management ====");
        System.out.println("1. View inventory");
        System.out.println("2. Add new item");
        System.out.println("3. Update stock levels");
        System.out.println("4. View low stock alerts");
        System.out.println("5. Search item (binary search)");
        System.out.println("6. Add delivery request");
        System.out.println("7. Process next delivery (queue)");
        System.out.println("8. Undo last delivery (stack)");
        System.out.println("0. Exit");
    }

    private int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Enter a valid number: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private double readDouble(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextDouble()) {
            System.out.print("Enter a valid decimal: ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }

    private void displayInventory() {
        System.out.println("-- Inventory --");
        Arrays.stream(inventoryController.sortByCategory()).forEach(System.out::println);
    }

    private void addItem(Scanner scanner) {
        System.out.print("Item ID: ");
        String id = scanner.nextLine();
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Category: ");
        String category = scanner.nextLine();
        int qty = readInt(scanner, "Quantity: ");
        double price = readDouble(scanner, "Price per unit: ");
        int threshold = readInt(scanner, "Reorder threshold: ");
        System.out.print("Vendor ID: ");
        String vendor = scanner.nextLine();
        inventoryController.addItem(new InventoryItem(id, name, category, qty, price, threshold, vendor));
        System.out.println("Item added/updated successfully.");
    }

    private void updateStock(Scanner scanner) {
        System.out.print("Item ID: ");
        String id = scanner.nextLine();
        int delta = readInt(scanner, "Adjust quantity by (+/-): ");
        inventoryController.updateItem(id, item -> {
            item.adjustQuantity(delta);
            return true;
        }).ifPresentOrElse(item -> System.out.println("Updated: " + item),
                () -> System.out.println("Item not found"));
    }

    private void showLowStock() {
        var lows = inventoryController.lowStockItems();
        if (lows.isEmpty()) {
            System.out.println("No low stock items.");
        } else {
            System.out.println("-- Low Stock Alerts --");
            lows.forEach(item -> System.out.printf("%s -> qty %d (threshold %d)%n", item.getName(), item.getQuantity(),
                    item.getReorderThreshold()));
        }
    }

    private void searchItem(Scanner scanner) {
        System.out.print("Enter item id: ");
        String id = scanner.nextLine();
        InventoryItem item = inventoryController.binarySearchById(id);
        if (item == null) {
            System.out.println("Item not found");
        } else {
            System.out.println(item);
        }
    }

    private void createDelivery(Scanner scanner) {
        System.out.print("Request ID: ");
        String reqId = scanner.nextLine();
        System.out.print("Customer name: ");
        String customer = scanner.nextLine();
        System.out.print("Address node (Warehouse/North/East/South/West): ");
        String address = scanner.nextLine();
        System.out.print("Items (comma separated): ");
        List<String> items = Arrays.stream(scanner.nextLine().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
        double total = readDouble(scanner, "Total amount: ");
        DeliveryRequest request = new DeliveryRequest(reqId, customer, address, items, total, LocalDateTime.now());
        deliveryController.addDeliveryRequest(request);
        System.out.println("Delivery queued in FIFO order.");
    }

    private void processDelivery() {
        deliveryController.processNext().ifPresentOrElse(request -> {
            System.out.println("Processing delivery: " + request);
        }, () -> System.out.println("No pending deliveries."));
    }

    private void undoDelivery() {
        deliveryController.undoLastProcessed().ifPresentOrElse(request -> {
            System.out.println("Re-queued delivery: " + request.getRequestId());
        }, () -> System.out.println("Nothing to undo."));
    }

    public static void main(String[] args) {
        new Main().run();
    }
}

