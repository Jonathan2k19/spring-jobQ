package com.example.jobQ;

import java.util.concurrent.ThreadLocalRandom;
import com.example.jobQ.job.Job;
import com.example.jobQ.job.JobStatus;
import com.example.jobQ.queue.IJobQueue;
import com.example.jobQ.store.IJobStore;

public class JobWorker implements Runnable {
    private final IJobQueue queue;
    private final IJobStore store;

    public JobWorker(final IJobQueue queue, final IJobStore store) {
        this.queue = queue;
        this.store = store;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                final int jobId = queue.consume();

                final Job job = store.find(jobId);
                if (job == null) {
                    throw new RuntimeException("Expected job #" + jobId + " in store");
                }

                if (store.isCancelled(jobId)) {
                    job.status(JobStatus.ABORTED);
                    store.update(jobId, job);
                    continue;
                }

                int sleepSec =
                        ThreadLocalRandom.current().nextInt(job.minSleep(), job.maxSleep() + 1);
                if (sleepSec < 1) {
                    sleepSec = 1; /* Must sleep at least 1s */
                }
                final int sleepSecBackup = sleepSec;

                job.status(JobStatus.PENDING);
                store.update(jobId, job);

                while (sleepSec-- > 0) {
                    Thread.sleep(1000);

                    if (store.isCancelled(jobId)) {
                        job.status(JobStatus.ABORTED);
                        break;
                    }
                }
                job.sleptFor(sleepSecBackup - sleepSec);

                if (job.status() != JobStatus.ABORTED) {
                    job.status(JobStatus.DONE);
                }

                store.update(jobId, job);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt(); /* set flag to break while */
                break;
            }
        }
    }
}
