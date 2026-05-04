package com.example.jobQ.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.jobQ.job.Job;
import com.example.jobQ.job.JobStatus;


public abstract class JobStoreTests {
    private IJobStore store;

    public JobStoreTests(IJobStore store) {
        this.store = store;
    }

    private void clearStore() {
        for (int jobId : store.getAllJobIds()) {
            store.remove(jobId);
        }
    }

    @BeforeEach
    void setUp() {
        clearStore();
    }

    @Test
    void testAbortJob() {
        Job job = new Job(0, 42);

        int jobId = store.store(job);
        assertFalse(store.isCancelled(jobId));

        store.cancel(jobId);
        assertTrue(store.isCancelled(jobId));
    }

    @Test
    void testCreateJob() {
        assertEquals(0, store.getAllJobIds().size());

        Job job = new Job(0, 42);
        int jobId = store.store(job);

        job = store.find(jobId);
        assertEquals(1, store.getAllJobIds().size());
        assertEquals(0, job.minSleep());
        assertEquals(42, job.maxSleep());
        assertEquals(0, job.sleptFor());
        assertEquals(JobStatus.READY, job.status());
    }

    @Test
    void testFindExistingJob() {
        Job job = new Job(0, 42);
        int jobId = store.store(job);
        assertNotNull(store.find(jobId));
    }

    @Test
    void testFindNonExistingJob() {
        assertNull(store.find(42));
    }

    @Test
    void testFindAllJobs() {
        assertEquals(0, store.getAllJobIds().size());
        
        for (int i = 0; i < 3; i++) {
            store.store(new Job(0, 1));
        }
        assertEquals(3, store.getAllJobIds().size());
    }

    @Test
    void testUpdateExistingJob() {
        Job job = new Job(0, 42);
        int jobId = store.store(job);

        job.minSleep(1);
        job.maxSleep(43);
        job.sleptFor(1337);
        job.status(JobStatus.DONE);
        store.update(jobId, job);

        job = store.find(jobId);
        assertEquals(1, job.minSleep());
        assertEquals(43, job.maxSleep());
        assertEquals(1337, job.sleptFor());
        assertEquals(JobStatus.DONE, job.status());
    }

    @Test
    void testDeleteExistingJob() {
        Job job = new Job(0, 42);
        int jobId = store.store(job);
        assertNotNull(store.find(jobId));

        store.remove(jobId);
        assertNull(store.find(jobId));
    }

    @Test
    void testDeleteNonExistingJob() {
        assertNull(store.find(42));
        store.remove(42);
        assertNull(store.find(42));
    }
}
