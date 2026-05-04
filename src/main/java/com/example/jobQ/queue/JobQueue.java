package com.example.jobQ.queue;

import java.util.ArrayList;
import java.util.List;

public abstract class JobQueue implements IJobQueue {
    protected final List<Integer> queue;
    protected final int capacity;

    public JobQueue(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Queue capacity must be >=1");
        }

        this.capacity = capacity;
        this.queue = new ArrayList<>();
    }
}
