package com.example.jobQ.job;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;


public class Job {
    private int id;
    private Instant createdAt;
    private int minSleep;
    private int maxSleep;
    private int sleptFor;
    private JobStatus status;
    
    public Job(int minSleep, int maxSleep) {
        this(
            -1, /* dummy; set by job store */
            Instant.now(),
            minSleep,
            maxSleep,
            0,
            JobStatus.READY
        );
    }

    public Job(int id, Instant createdAt, int minSleep, int maxSleep, int sleptFor, JobStatus status) {
        if (minSleep < 0) {
            throw new IllegalArgumentException("minSleep must be non-negative");
        } else if (maxSleep < minSleep) {
            throw new IllegalArgumentException("maxSleep must be greater than minSleep");
        }

        this.id = id;
        this.createdAt = createdAt;
        this.minSleep = minSleep;
        this.maxSleep = maxSleep;
        this.sleptFor = sleptFor;
        this.status = status;
    }
    
    public Map<String, Object> getDetails() {
        Map<String, Object> details = new HashMap<>();

        details.put("id", this.id());
        details.put("createdAt", this.createdAt());
        details.put("minSleep", this.minSleep());
        details.put("maxSleep", this.maxSleep());
        details.put("status", this.status());

        return details;
    }

    public Map<String, Object> getResult() {
        Map<String, Object> res = new HashMap<>();

        res.put("status", this.status().name());
        if (this.status() == JobStatus.DONE || this.status() == JobStatus.ABORTED) {
            res.put("slept_for", this.sleptFor());
        }

        return res;
    }

    /* Getters */
    public int id() { return this.id; }
    public Instant createdAt() { return this.createdAt; }
    public int minSleep() { return this.minSleep; }
    public int maxSleep() { return this.maxSleep; }
    public int sleptFor() { return this.sleptFor; }
    public JobStatus status() { return this.status; }

    /* Setters */
    public void minSleep(int seconds) { this.minSleep = seconds; }
    public void maxSleep(int seconds) { this.maxSleep = seconds; }
    public void sleptFor(int seconds) { this.sleptFor = seconds; }
    public void status(JobStatus status) { this.status = status; }
}
