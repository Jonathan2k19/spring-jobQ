package com.example.jobQ.job;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;


public class Job {
    private final int id;
    private final Instant createdAt;
    private int minSleep;
    private int maxSleep;
    private int sleptFor;
    private JobStatus status;

    public Job(final int minSleep, final int maxSleep) {
        this(-1, /* dummy; set by job store */
                Instant.now(), minSleep, maxSleep, 0, JobStatus.READY);
    }

    public Job(final int id, final Instant createdAt, final int minSleep, final int maxSleep,
            final int sleptFor, final JobStatus status) {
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
        final Map<String, Object> details = new HashMap<>();

        details.put("id", id());
        details.put("createdAt", createdAt());
        details.put("minSleep", minSleep());
        details.put("maxSleep", maxSleep());
        details.put("status", status());

        return details;
    }

    public Map<String, Object> getResult() {
        final Map<String, Object> res = new HashMap<>();

        res.put("status", status().name());
        if (status() == JobStatus.DONE || status() == JobStatus.ABORTED) {
            res.put("slept_for", sleptFor());
        }

        return res;
    }

    /* Getters */
    public int id() {
        return id;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public int minSleep() {
        return minSleep;
    }

    public int maxSleep() {
        return maxSleep;
    }

    public int sleptFor() {
        return sleptFor;
    }

    public JobStatus status() {
        return status;
    }

    /* Setters */
    public void minSleep(final int seconds) {
        minSleep = seconds;
    }

    public void maxSleep(final int seconds) {
        maxSleep = seconds;
    }

    public void sleptFor(final int seconds) {
        sleptFor = seconds;
    }

    public void status(final JobStatus status) {
        this.status = status;
    }
}
