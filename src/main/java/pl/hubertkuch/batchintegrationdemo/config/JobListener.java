package pl.hubertkuch.batchintegrationdemo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class JobListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(JobListener.class);
    private long startTime;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        startTime = System.currentTimeMillis();
        log.info("Job {} started at {}", jobExecution.getJobInstance().getJobName(), startTime);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        var endTime = System.currentTimeMillis();
        var duration = endTime - startTime;
        log.info("Job {} finished at {} with status {}", jobExecution.getJobInstance().getJobName(), endTime, jobExecution.getStatus());
        log.info("Job execution time: {} ms", duration);
    }
}
