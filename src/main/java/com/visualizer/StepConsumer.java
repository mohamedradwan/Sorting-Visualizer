package com.visualizer;

import java.io.IOException;

@FunctionalInterface
public interface StepConsumer {
    void accept(int type, int idx1, int idx2) throws IOException;
}
