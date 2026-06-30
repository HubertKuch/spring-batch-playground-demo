package pl.hubertkuch.batchintegrationdemo.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import pl.hubertkuch.batchintegrationdemo.jooq.tables.records.CustomerRecord;
import pl.hubertkuch.batchintegrationdemo.user.UserService;

@Configuration
public class BatchConfiguration {

    @Bean(name = "processDatasetJob")
    public Job job(JobRepository jobRepository, JobListener listener, @Qualifier("readData") Step readDataStep) {
        return new JobBuilder("myJob", jobRepository)
                .preventRestart()
                .listener(listener)
                .start(readDataStep)
                .build();
    }

    @Bean
    public Step readData(JobRepository jobRepository,
                         FlatFileItemReader<CustomerRecord> reader, ItemWriter<CustomerRecord> writer) {
        return new StepBuilder("readData", jobRepository)
                .<CustomerRecord, CustomerRecord>chunk(10000)
                .reader(reader)
                .writer(writer)
                .build();
    }

    @Bean
    public FlatFileItemReader<CustomerRecord> reader() {
        return new FlatFileItemReaderBuilder<CustomerRecord>()
                .name("customerReader")
                .resource(new FileSystemResource("customers.csv"))
                .delimited()
                .names("id", "name", "email", "address", "city", "country")
                .fieldSetMapper(fieldSet -> {
                    var customerRecord = new CustomerRecord();
                    
                    customerRecord.setId(fieldSet.readInt("id"));
                    customerRecord.setName(fieldSet.readString("name"));
                    customerRecord.setEmail(fieldSet.readString("email"));
                    customerRecord.setAddress(fieldSet.readString("address"));
                    customerRecord.setCity(fieldSet.readString("city"));
                    customerRecord.setCountry(fieldSet.readString("country"));
                    
                    return customerRecord;
                })
                .linesToSkip(1)
                .build();
    }

    @Bean
    public ItemWriter<CustomerRecord> writer(UserService userService) {
        return userService::saveBatch;
    }
}