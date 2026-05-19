package com.example.jobQ.queue;

public class JobQueueSynchronized extends JobQueue {
    public JobQueueSynchronized(final int capacity) {
        super(capacity);
    }

    @Override
    public synchronized void produce(final int id) throws InterruptedException {
        while (queue.size() >= capacity) {
            wait();
        }
        queue.addLast(id);
        notifyAll();
    }

    @Override
    public synchronized int consume() throws InterruptedException {
        while (queue.size() <= 0) {
            wait();
        }

        final int jobId = queue.removeFirst();
        notifyAll();

        return jobId;
    }

    @Override
    public synchronized void remove(final int jobId) throws InterruptedException {
        queue.remove(Integer.valueOf(jobId));
    }
}
