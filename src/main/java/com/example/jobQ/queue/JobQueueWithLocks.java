package com.example.jobQ.queue;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class JobQueueWithLocks extends JobQueue {
    private final Lock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public JobQueueWithLocks(final int capacity) {
        super(capacity);
    }

    @Override
    public void produce(final int id) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() >= capacity) {
                notFull.await();
            }
            queue.addLast(id);
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int consume() throws InterruptedException {
        lock.lock();
        try {
            return queue.removeFirst();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void remove(final int jobId) throws InterruptedException {
        lock.lock();
        try {
            queue.remove(Integer.valueOf(jobId));
        } finally {
            lock.unlock();
        }
    }
}
