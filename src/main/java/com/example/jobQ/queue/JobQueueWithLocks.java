package com.example.jobQ.queue;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


public class JobQueueWithLocks extends JobQueue {
    private Lock lock = new ReentrantLock();
    private Condition notEmpty = lock.newCondition();
    private Condition notFull = lock.newCondition();

    public JobQueueWithLocks(int capacity) {
        super(capacity);
    }

    @Override
    public void produce(int id) throws InterruptedException {
        lock.lock();
        try {
            while (this.queue.size() >= this.capacity) {
                notFull.await();
            }
            this.queue.addLast(id);
            notEmpty.signalAll();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int consume() throws InterruptedException {
        lock.lock();
        try {
            return this.queue.removeFirst();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void remove(int jobId) throws InterruptedException {
        lock.lock();
        try {
            this.queue.remove(Integer.valueOf(jobId));
        } finally {
            lock.unlock();
        }
    }
}
