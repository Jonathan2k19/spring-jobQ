package com.example.jobQ.store;

import java.util.List;

import com.example.jobQ.job.Job;

public interface IJobStore {
    /** @return the job ID */
    int store(Job job);

    /** Update job details, except for `created_at` */
    void update(int id, Job newJob);

    void cancel(int jobId);
    boolean isCancelled(int jobId);
    Job find(int jobId);
    List<Integer> getAllJobIds();
    void remove(int jobId);
}
