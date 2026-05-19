package com.example.jobQ.store;

import java.util.List;
import com.example.jobQ.job.Job;

public interface IJobStore {
    /**
     * Stores a job.
     *
     * @param job
     * @return the assigned job ID
     */
    int store(Job job);

    /**
     * Update job details, except for the Job's ID and time of creation.
     *
     * @param jobId
     * @param newJob
     */
    void update(int jobId, Job newJob);

    /**
     * Abort the job with the given ID.
     *
     * @param jobId
     */
    void cancel(int jobId);

    /**
     * Whether there has been a request to cancel the job with the given ID.
     *
     * @param jobId
     * @return `true` if job has been cancelled, else `false`
     */
    boolean isCancelled(int jobId);

    /**
     * Tries to find the job with the given ID.
     *
     * @param jobId
     * @return the Job if existing, else `null`
     */
    Job find(int jobId);

    /**
     * @return all IDs of jobs that were found in the store
     */
    List<Integer> findAll();

    /**
     * Remove the job with the given ID.
     *
     * @param jobId
     */
    void remove(int jobId);
}
