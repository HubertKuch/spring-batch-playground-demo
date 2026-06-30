package pl.hubertkuch.batchintegrationdemo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.JobRestartException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class BatchIntegrationDemoApplication {
    private static final Logger log = LoggerFactory.getLogger(BatchIntegrationDemoApplication.class);
    private final JobOperator jobOperator;
    private final Job processDatasetJob;

    public BatchIntegrationDemoApplication(JobOperator jobOperator, Job processDatasetJob) {
        this.jobOperator = jobOperator;
        this.processDatasetJob = processDatasetJob;
    }

    static void main(String[] args) {
        SpringApplication.run(BatchIntegrationDemoApplication.class, args);

    }

    @EventListener(DatasetGeneratedEvent.class)
    public void processDatasetAfterGeneration() throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        log.info("Starting dataset processing...");

        var params = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        jobOperator.start(processDatasetJob, params);
    }
}
