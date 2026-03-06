package com.visualizer;

public class SortStats {
    private double runtime;
    private int comparisons;
    private int interchanges;

    public SortStats(double runtime, int comparisons, int interchanges) {
        this.runtime = runtime;
        this.comparisons = comparisons;
        this.interchanges = interchanges;
    }

    public double getRuntime() {
        return runtime;
    }

    public int getComparisons() {
        return comparisons;
    }

    public int getInterchanges() {
        return interchanges;
    }
}
