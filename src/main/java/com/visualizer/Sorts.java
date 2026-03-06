package com.visualizer;

import java.io.IOException;

public class Sorts {

    public SortStats bubbleSort(int[] arr, StepConsumer consumer) throws IOException {
        int comparisons = 0, interchanges = 0;

        long t1 = System.nanoTime();
        for (int i = 0; i < arr.length; i++) {
            for (int j = 1; j < arr.length - i; j++) {
                consumer.accept(Step.COMPARISON, j, j - 1);
                comparisons++;

                if (arr[j] < arr[j - 1]) {
                    consumer.accept(Step.INTERCHANGE, j, j - 1);
                    interchanges++;
                    int temp = arr[j];
                    arr[j] = arr[j - 1];
                    arr[j - 1] = temp;
                }
            }
        }
        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, comparisons, interchanges);
    }

    public SortStats selectionSort(int[] l, StepConsumer consumer) throws IOException {
        int comparisons = 0, interchanges = 0;

        long t1 = System.nanoTime();
        for (int i = 0; i < l.length; i++) {
            int min = Integer.MAX_VALUE, minIndex = 0;
            for (int j = i; j < l.length; j++) {
                comparisons++;
                consumer.accept(Step.COMPARISON, j, minIndex);
                if (l[j] < min) {
                    consumer.accept(Step.INTERCHANGE, j, minIndex);
                    interchanges++;
                    min = l[j];
                    minIndex = j;
                }
            }
            l[minIndex] = l[i];
            l[i] = min;
        }
        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, comparisons, interchanges);
    }

    public SortStats insertionSort(int[] arr, StepConsumer consumer) throws IOException {
        int comparisons = 0, interchanges = 0;
        long t1 = System.nanoTime();

        for (int i = 1; i < arr.length; i++) {
            int j = i;
            while (j > 0) {
                comparisons++;
                consumer.accept(Step.COMPARISON, j, j - 1);
                if (arr[j] < arr[j - 1]) {
                    interchanges++;
                    consumer.accept(Step.INTERCHANGE, j, j - 1);
                    int temp = arr[j];
                    arr[j] = arr[j - 1];
                    arr[j - 1] = temp;
                    j--;
                } else {
                    break;
                }
            }
        }

        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, comparisons, interchanges);
    }

    public SortStats heapSort(int[] arr, StepConsumer consumer) throws IOException {
        int[] counters = { 0, 0 };
        long t1 = System.nanoTime();

        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i, consumer, counters);
        }

        for (int i = n - 1; i > 0; i--) {
            consumer.accept(Step.INTERCHANGE, 0, i);
            counters[1]++;
            int temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;
            heapify(arr, i, 0, consumer, counters);
        }

        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, counters[0], counters[1]);
    }

    private void heapify(int[] arr, int n, int i, StepConsumer consumer, int[] counters) throws IOException {
        int largest = i;
        int l = 2 * i + 1;
        int r = 2 * i + 2;

        if (l < n) {
            counters[0]++;
            consumer.accept(Step.COMPARISON, l, largest);
            if (arr[l] > arr[largest])
                largest = l;
        }

        if (r < n) {
            counters[0]++;
            consumer.accept(Step.COMPARISON, r, largest);
            if (arr[r] > arr[largest])
                largest = r;
        }

        if (largest != i) {
            consumer.accept(Step.INTERCHANGE, i, largest);
            counters[1]++;
            int temp = arr[i];
            arr[i] = arr[largest];
            arr[largest] = temp;
            heapify(arr, n, largest, consumer, counters);
        }
    }

    public SortStats quickSort(int[] arr, StepConsumer consumer) throws IOException {
        int[] counters = { 0, 0 };
        long t1 = System.nanoTime();

        doQuickSort(arr, 0, arr.length - 1, consumer, counters);

        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, counters[0], counters[1]);
    }

    private void doQuickSort(int[] arr, int low, int high, StepConsumer consumer, int[] counters) throws IOException {
        if (low < high) {
            int pi = partition(arr, low, high, consumer, counters);
            doQuickSort(arr, low, pi - 1, consumer, counters);
            doQuickSort(arr, pi + 1, high, consumer, counters);
        }
    }

    private int partition(int[] arr, int low, int high, StepConsumer consumer, int[] counters) throws IOException {
        int pivot = arr[high];
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            counters[0]++;
            consumer.accept(Step.COMPARISON, j, high);
            if (arr[j] < pivot) {
                i++;
                if (i != j) {
                    consumer.accept(Step.INTERCHANGE, i, j);
                    counters[1]++;
                    int temp = arr[i];
                    arr[i] = arr[j];
                    arr[j] = temp;
                }
            }
        }
        consumer.accept(Step.INTERCHANGE, i + 1, high);
        counters[1]++;
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        return i + 1;
    }

    public SortStats mergeSort(int[] arr, StepConsumer consumer) throws IOException {
        int[] counters = { 0, 0 };
        long t1 = System.nanoTime();

        doMergeSort(arr, 0, arr.length - 1, consumer, counters);

        long t2 = System.nanoTime();
        double runtime = (t2 - t1) / 1000000.0;
        return new SortStats(runtime, counters[0], counters[1]);
    }

    private void doMergeSort(int[] arr, int l, int r, StepConsumer consumer, int[] counters) throws IOException {
        if (l < r) {
            int m = l + (r - l) / 2;
            doMergeSort(arr, l, m, consumer, counters);
            doMergeSort(arr, m + 1, r, consumer, counters);
            merge(arr, l, m, r, consumer, counters);
        }
    }

    private void merge(int[] arr, int l, int m, int r, StepConsumer consumer, int[] counters) throws IOException {
        int n1 = m - l + 1;
        int n2 = r - m;
        int[] L = new int[n1];
        int[] R = new int[n2];
        for (int i = 0; i < n1; ++i)
            L[i] = arr[l + i];
        for (int j = 0; j < n2; ++j)
            R[j] = arr[m + 1 + j];

        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            counters[0]++;
            consumer.accept(Step.COMPARISON, l + i, m + 1 + j);
            if (L[i] <= R[j]) {
                arr[k] = L[i];
                i++;
            } else {
                arr[k] = R[j];
                j++;
            }
            k++;
        }
        while (i < n1) {
            arr[k] = L[i];
            i++;
            k++;
        }
        while (j < n2) {
            arr[k] = R[j];
            j++;
            k++;
        }
    }
}