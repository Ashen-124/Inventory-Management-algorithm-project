package com.grocery.datastructures;

import com.grocery.model.InventoryItem;
import java.util.Comparator;

public final class QuickSort {
    private QuickSort() {
    }

    public static InventoryItem[] sort(InventoryItem[] items, Comparator<InventoryItem> comparator) {
        InventoryItem[] arr = items.clone();
        quickSort(arr, 0, arr.length - 1, comparator);
        return arr;
    }

    private static void quickSort(InventoryItem[] arr, int low, int high, Comparator<InventoryItem> comparator) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high, comparator);
            quickSort(arr, low, pivotIndex - 1, comparator);
            quickSort(arr, pivotIndex + 1, high, comparator);
        }
    }

    private static int partition(InventoryItem[] arr, int low, int high, Comparator<InventoryItem> comparator) {
        InventoryItem pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (comparator.compare(arr[j], pivot) <= 0) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(InventoryItem[] arr, int i, int j) {
        InventoryItem temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}

