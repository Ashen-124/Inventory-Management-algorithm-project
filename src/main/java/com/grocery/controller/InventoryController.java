package com.grocery.controller;

import com.grocery.datastructures.BinarySearch;
import com.grocery.datastructures.BubbleSort;
import com.grocery.datastructures.QuickSort;
import com.grocery.model.InventoryItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class InventoryController {
    private final LinkedList<InventoryItem> inventory = new LinkedList<>();

    public synchronized void addItem(InventoryItem item) {
        inventory.remove(item);
        inventory.add(item);
    }

    public synchronized Optional<InventoryItem> updateItem(String id, Predicate<InventoryItem> mutator) {
        for (InventoryItem item : inventory) {
            if (item.getId().equals(id)) {
                mutator.test(item);
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    public synchronized Optional<InventoryItem> removeItem(String id) {
        Optional<InventoryItem> found = getItem(id);
        found.ifPresent(inventory::remove);
        return found;
    }

    public synchronized Optional<InventoryItem> getItem(String id) {
        return inventory.stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    public synchronized List<InventoryItem> listItems() {
        return new ArrayList<>(inventory);
    }

    public synchronized List<InventoryItem> lowStockItems() {
        return inventory.stream().filter(InventoryItem::requiresRestock).collect(Collectors.toList());
    }

    public synchronized InventoryItem[] sortByQuantity(boolean asc, boolean quick) {
        InventoryItem[] array = inventory.toArray(new InventoryItem[0]);
        Comparator<InventoryItem> comparator = Comparator.comparingInt(InventoryItem::getQuantity);
        if (!asc) {
            comparator = comparator.reversed();
        }
        return quick ? QuickSort.sort(array, comparator) : BubbleSort.sort(array, comparator);
    }

    public synchronized InventoryItem[] sortByPrice(boolean asc) {
        InventoryItem[] array = inventory.toArray(new InventoryItem[0]);
        Comparator<InventoryItem> comparator = Comparator.comparingDouble(InventoryItem::getPricePerUnit);
        if (!asc) {
            comparator = comparator.reversed();
        }
        return QuickSort.sort(array, comparator);
    }

    public synchronized InventoryItem[] sortByCategory() {
        InventoryItem[] array = inventory.toArray(new InventoryItem[0]);
        Comparator<InventoryItem> comparator = Comparator.comparing(InventoryItem::getCategory)
                .thenComparing(InventoryItem::getName);
        return BubbleSort.sort(array, comparator);
    }

    public synchronized InventoryItem binarySearchById(String id) {
        InventoryItem[] array = inventory.toArray(new InventoryItem[0]);
        Comparator<InventoryItem> comparator = Comparator.comparing(InventoryItem::getId);
        InventoryItem[] sorted = QuickSort.sort(array, comparator);
        return BinarySearch.search(sorted, new InventoryItem(id, "", "", 0, 0, 0, ""), comparator);
    }

    public synchronized void consumeStock(String id, int quantity) {
        getItem(id).ifPresent(item -> item.adjustQuantity(-quantity));
    }

    public synchronized void restock(String id, int quantity) {
        getItem(id).ifPresent(item -> item.adjustQuantity(quantity));
    }
}

