package com.mavasbel.template.e2e;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import com.mavasbel.template.domain.algorithms.MergeSort;
import com.mavasbel.template.domain.algorithms.QuickSort;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("e2e")
@Tag("UC-ALG")
class AlgorithmsE2ETest {

    private final MergeSort mergeSort = new MergeSort();
    private final QuickSort quickSort = new QuickSort();

    @Test
    void mergeSortSortsAndLeavesInputUntouched() {
        int[] input = new int[] {5, 3, 1, 4, 2};
        assertArrayEquals(new int[] {1, 2, 3, 4, 5}, mergeSort.sort(input));
        assertArrayEquals(new int[] {5, 3, 1, 4, 2}, input);
    }

    @Test
    void mergeSortHandlesDuplicatesNegativesAndLeftRemainder() {
        assertArrayEquals(new int[] {-3, -3, 0, 2, 2, 7}, mergeSort.sort(new int[] {2, -3, 7, 2, 0, -3}));
        assertArrayEquals(new int[] {1, 2, 3, 4}, mergeSort.sort(new int[] {3, 4, 1, 2}));
        assertArrayEquals(new int[] {1, 2, 3, 4, 5, 6}, mergeSort.sort(new int[] {1, 2, 3, 4, 5, 6}));
    }

    @Test
    void negativeCaseMergeSortEmptyAndSingleAreCopied() {
        int[] empty = new int[0];
        int[] single = new int[] {9};
        int[] sortedSingle = mergeSort.sort(single);
        assertArrayEquals(new int[0], mergeSort.sort(empty));
        assertArrayEquals(new int[] {9}, sortedSingle);
        sortedSingle[0] = 1;
        assertArrayEquals(new int[] {9}, single);
    }

    @Test
    void quickSortSortsAndLeavesInputUntouched() {
        int[] input = new int[] {4, 1, 6, 2, 5, 3};
        assertArrayEquals(new int[] {1, 2, 3, 4, 5, 6}, quickSort.sort(input));
        assertArrayEquals(new int[] {4, 1, 6, 2, 5, 3}, input);
    }

    @Test
    void quickSortHandlesDuplicatesNegativesAndSortedInput() {
        assertArrayEquals(new int[] {-5, -1, -1, 0, 3}, quickSort.sort(new int[] {3, 0, -1, -1, -5}));
        assertArrayEquals(new int[] {1, 2, 3}, quickSort.sort(new int[] {1, 2, 3}));
    }

    @Test
    void negativeCaseQuickSortEmptyAndSingle() {
        assertArrayEquals(new int[0], quickSort.sort(new int[0]));
        assertArrayEquals(new int[] {4}, quickSort.sort(new int[] {4}));
    }
}
