package com.grocery.datastructures;

import com.grocery.model.InventoryItem;
import java.util.Comparator;

public final class BubbleSort {
    private BubbleSort() {
    }

    public static InventoryItem[] sort(InventoryItem[] input, Comparator<InventoryItem> comparator) {
        InventoryItem[] arr = input.clone();
        boolean swapped;
        for (int i = 0; i < arr.length - 1; i++) {
            swapped = false;
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (comparator.compare(arr[j], arr[j + 1]) > 0) {
                    InventoryItem temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
        return arr;
    }
}

