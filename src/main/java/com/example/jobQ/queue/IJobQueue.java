package com.example.jobQ.queue;

public interface IJobQueue {
    public void produce(int jobId) throws InterruptedException;
    public int consume() throws InterruptedException;
    public void remove(int jobId) throws InterruptedException;
}
