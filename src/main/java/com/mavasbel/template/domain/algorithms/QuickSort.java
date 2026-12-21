package com.mavasbel.template.domain.algorithms;

import java.util.Arrays;

public final class QuickSort {

    public int[] sort(int[] arr) {
        int[] copy = Arrays.copyOf(arr, arr.length);
        quicksort(copy, 0, copy.length - 1);
        return copy;
    }

    private void quicksort(int[] arr, int low, int high) {
        if (low <= high - 1) {
            int pivot = partition(arr, low, high);
            quicksort(arr, low, pivot - 1);
            quicksort(arr, pivot + 1, high);
        }
    }

    private int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int store = low;
        for (int i = low; i <= high - 1; i++) {
            if (Integer.compare(arr[i], pivot) == -1) {
                swap(arr, i, store);
                store++;
            }
        }
        swap(arr, store, high);
        return store;
    }

    private void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }
}
