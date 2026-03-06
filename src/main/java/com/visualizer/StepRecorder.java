package com.visualizer;

import java.util.ArrayList;

public class StepRecorder {
    public ArrayList<Step> steps;
    private double runtime;
    private int comparisons;
    private int interchanges;

    public StepRecorder(ArrayList<Step> steps, double runtime, int comparisons, int interchanges) {
        this.steps = steps;
        this.runtime = runtime;
        this.comparisons = comparisons;
        this.interchanges = interchanges;
    }

    public ArrayList<Step> getSteps() {
        return steps;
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("steps : ");
        for (Step step : this.steps) {
            sb.append(step.toString());
        }
        sb.append(String.format("\nruntime : %.3f ms\ncomparisons : %d\ninterchanges: %d",
                this.runtime, this.comparisons, this.interchanges));

        return sb.toString();
    }
}
