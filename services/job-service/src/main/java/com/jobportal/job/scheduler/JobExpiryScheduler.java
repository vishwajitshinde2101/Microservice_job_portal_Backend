package com.jobportal.job.scheduler;

import com.jobportal.job.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobExpiryScheduler {

    private final JobService jobService;

    @Scheduled(cron = "0 0 2 * * *") // Daily at 2 AM
    public void expireOldJobs() {
        log.info("Running job expiry scheduler");
        jobService.expireOldJobs();
    }
}
