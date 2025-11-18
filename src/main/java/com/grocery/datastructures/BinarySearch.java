package com.grocery.datastructures;

import com.grocery.model.InventoryItem;
import java.util.Comparator;

public final class BinarySearch {
    private BinarySearch() {
    }

    public static InventoryItem search(InventoryItem[] items, InventoryItem key,
            Comparator<InventoryItem> comparator) {
        int left = 0;
        int right = items.length - 1;
        while (left <= right) {
            int mid = (left + right) >>> 1;
            int cmp = comparator.compare(items[mid], key);
            if (cmp == 0) {
                return items[mid];
            } else if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return null;
    }
}

