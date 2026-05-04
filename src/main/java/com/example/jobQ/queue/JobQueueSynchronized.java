package com.example.jobQ.queue;

public class JobQueueSynchronized extends JobQueue {
    public JobQueueSynchronized(int capacity) {
        super(capacity);
    }

    @Override
    public synchronized void produce(int id) throws InterruptedException {
        while (this.queue.size() >= this.capacity) {
            wait();
        }
        this.queue.addLast(id);
        notifyAll();
    }

    @Override
    public synchronized int consume() throws InterruptedException {
        while (this.queue.size() <= 0) {
            wait();
        }

        final int jobId = this.queue.removeFirst();
        notifyAll();

        return jobId;
    }

    @Override
    public synchronized void remove(int jobId) throws InterruptedException {
        this.queue.remove(Integer.valueOf(jobId));
    }
}
