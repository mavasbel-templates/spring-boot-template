package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import com.mavasbel.template.domain.algorithms.MergeSort;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-ALG")
class MergeSortTest {

    private final MergeSort sorter = new MergeSort();

    @Test
    void sortsUnsortedArray() {
        assertArrayEquals(new int[] {1, 2, 3, 4, 5}, sorter.sort(new int[] {5, 3, 1, 4, 2}));
    }

    @Test
    void sortsWithDuplicatesAndNegatives() {
        assertArrayEquals(new int[] {-3, -3, 0, 2, 2, 7}, sorter.sort(new int[] {2, -3, 7, 2, 0, -3}));
    }

    @Test
    void emptyAndSingleElementAreCopied() {
        int[] empty = new int[0];
        int[] single = new int[] {9};
        int[] sortedEmpty = sorter.sort(empty);
        int[] sortedSingle = sorter.sort(single);
        assertArrayEquals(new int[0], sortedEmpty);
        assertArrayEquals(new int[] {9}, sortedSingle);
        assertArrayEquals(new int[0], empty);
        sortedSingle[0] = 1;
        assertArrayEquals(new int[] {9}, single);
    }

    @Test
    void negativeCaseAlreadySortedPreserved() {
        assertArrayEquals(new int[] {1, 2, 3}, sorter.sort(new int[] {1, 2, 3}));
    }

    @Test
    void sortsWhenLeftHalfHasTwoRemainingElements() {
        assertArrayEquals(new int[] {1, 2, 3, 4}, sorter.sort(new int[] {3, 4, 1, 2}));
    }

    @Test
    void sortsLargeAlreadySortedArray() {
        int[] input = new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        assertArrayEquals(input, sorter.sort(input));
    }
}
