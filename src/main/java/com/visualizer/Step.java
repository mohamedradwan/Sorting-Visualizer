package com.visualizer;

public class Step {
    public static final int COMPARISON = 0;
    public static final int INTERCHANGE = 1;

    private int type;
    private int idx1;
    private int idx2;

    public Step(int type, int idx1, int idx2) {
        this.type = type;
        this.idx1 = idx1;
        this.idx2 = idx2;
    }

    public int getType() {
        return type;
    }

    public int getIdx1() {
        return idx1;
    }

    public int getIdx2() {
        return idx2;
    }

    @Override
    public String toString() {
        String typeName = (this.type == COMPARISON) ? "comparison" : "interchange";
        return String.format("[type : %s ,indeces : {%d,%d}]",
                typeName, this.idx1, this.idx2);
    }
}
