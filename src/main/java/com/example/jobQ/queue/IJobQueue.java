package com.example.jobQ.queue;

/**
 * A thread-safe queue to store job IDs.
 */
public interface IJobQueue {
    /**
     * Adds the given job ID to the queue. If insufficient space, waits until a slot opens up.
     *
     * @param jobId
     * @throws InterruptedException
     */
    public void produce(int jobId) throws InterruptedException;

    /**
     * Consumes a job ID from the queue. If none exists, waits until a slot is filled.
     *
     * @return the job ID
     * @throws InterruptedException
     */
    public int consume() throws InterruptedException;

    /**
     * Removes the given job ID from the queue, if it exists.
     *
     * @param jobId
     * @throws InterruptedException
     */
    public void remove(int jobId) throws InterruptedException;
}
