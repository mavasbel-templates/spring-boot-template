package com.mavasbel.template.unit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import com.mavasbel.template.domain.algorithms.QuickSort;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
@Tag("UC-ALG")
class QuickSortTest {

    private final QuickSort sorter = new QuickSort();

    @Test
    void sortsUnsortedArray() {
        assertArrayEquals(new int[] {1, 2, 3, 4, 5}, sorter.sort(new int[] {5, 3, 1, 4, 2}));
    }

    @Test
    void sortsDescendingWithDuplicatesAndNegatives() {
        assertArrayEquals(new int[] {-5, -1, -1, 0, 3}, sorter.sort(new int[] {3, 0, -1, -1, -5}));
    }

    @Test
    void emptyAndSingleAndAlreadySorted() {
        assertArrayEquals(new int[0], sorter.sort(new int[0]));
        assertArrayEquals(new int[] {4}, sorter.sort(new int[] {4}));
        assertArrayEquals(new int[] {1, 2, 3}, sorter.sort(new int[] {1, 2, 3}));
    }

    @Test
    void sortsArrayWithElementsOnBothSidesOfPivot() {
        assertArrayEquals(new int[] {1, 2, 3, 4, 5, 6}, sorter.sort(new int[] {4, 1, 6, 2, 5, 3}));
    }

    @Test
    void negativeCaseInputNotMutated() {
        int[] input = new int[] {2, 1};
        int[] sorted = sorter.sort(input);
        assertArrayEquals(new int[] {2, 1}, input);
        assertArrayEquals(new int[] {1, 2}, sorted);
    }
}
