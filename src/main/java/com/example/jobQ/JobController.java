package com.example.jobQ;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.jobQ.job.Job;
import com.example.jobQ.job.JobStatus;
import com.example.jobQ.queue.IJobQueue;
import com.example.jobQ.queue.JobQueueSynchronized;
import com.example.jobQ.store.IJobStore;
import com.example.jobQ.store.SQLiteJobStore;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private IJobStore jobStore;
    private IJobQueue jobQueue;
    private final String errCode = "SOME_ERROR_CODE";

    public JobController() {
        initStore();
        initQueue(100);
        initWorkers(3);
    }

    private void initQueue(final int capacity) {
        jobQueue = new JobQueueSynchronized(capacity);
        /* Alternative: jobQueue = new JobQueueWithLocks(capacity); */
    }

    private void initStore() {
        jobStore = new SQLiteJobStore();
    }

    private void initWorkers(final int nWorkers) {
        final ExecutorService pool = Executors.newFixedThreadPool(nWorkers);

        for (int i = 0; i < nWorkers; i++) {
            pool.submit(new JobWorker(jobQueue, jobStore));
        }
    }

    private <T> ApiResponse<T> err(final String code, final String msg) {
        return new ApiResponse<>(new ApiError(code, msg), null);
    }

    private <T> ApiResponse<T> succ(final T data) {
        return new ApiResponse<>(null, data);
    }

    private Job buildJobFromRequestBody(final String rawJson) {
        final ObjectMapper objectMapper = new ObjectMapper();
        final JsonNode json = objectMapper.readTree(rawJson);

        final int minSleep = json.get("minSleep").asInt();
        final int maxSleep = json.get("maxSleep").asInt();

        return new Job(minSleep, maxSleep);
    }

    @GetMapping("")
    public ApiResponse<List<Map<String, Object>>> listJobs() {
        try {
            final List<Map<String, Object>> jobs = new ArrayList<>();

            for (final int jobId : jobStore.findAll()) {
                final Job job = jobStore.find(jobId);
                if (job != null) {
                    jobs.add(job.getDetails());
                }
            }

            return succ(jobs);
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }

    @GetMapping("/{jobId}")
    public ApiResponse<Map<String, Object>> listJobDetails(@PathVariable final int jobId) {
        try {
            final Job job = jobStore.find(jobId);
            if (job == null) {
                return err(errCode, "Job #" + jobId + " doesn't exist");
            } else {
                return succ(job.getDetails());
            }
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }

    @GetMapping("/{jobId}/result")
    public ApiResponse<Map<String, Object>> listJobResult(@PathVariable final int jobId) {
        try {
            final Job job = jobStore.find(jobId);
            if (job == null) {
                return err(errCode, "Job #" + jobId + " doesn't exist");
            } else {
                return succ(job.getResult());
            }
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }

    @PostMapping("")
    public ApiResponse<Map<String, Object>> createJob(@RequestBody final String rawJson) {
        try {
            final Job job = buildJobFromRequestBody(rawJson);

            final int jobId = jobStore.store(job);
            jobQueue.produce(jobId);

            return succ(Map.of("id", jobId));
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }

    @PutMapping("/{jobId}")
    public ApiResponse<Void> updateJob(@PathVariable final int jobId,
            @RequestBody final String rawJson) {
        try {
            jobQueue.remove(jobId);

            final Job job = jobStore.find(jobId);
            if (job == null) {
                return err(errCode, "Job doesn't exist");
            } else if (job.status() != JobStatus.READY) {
                return err(errCode, "Can only update job that is still READY");
            }

            final Job newJob = buildJobFromRequestBody(rawJson);
            jobStore.update(jobId, newJob);
            jobQueue.produce(jobId);

            return succ(null);
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }

    @DeleteMapping("/{jobId}")
    public ApiResponse<Void> removeOrAbortJob(@PathVariable final int jobId) {
        try {
            jobQueue.remove(jobId);

            final Job job = jobStore.find(jobId);
            if (job != null) {
                jobStore.cancel(jobId);
            }

            return succ(null);
        } catch (final Exception e) {
            return err(errCode, e.getMessage());
        }
    }
}
