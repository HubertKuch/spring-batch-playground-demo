package pl.hubertkuch.batchintegrationdemo;

import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@Component
public class DataGeneratorRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataGeneratorRunner.class);
    private static final String FILE_PATH = "customers.csv";
    private static final int ROWS_COUNT = 1_000_000;
    private final ApplicationEventPublisher applicationEventPublisher;

    public DataGeneratorRunner(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void run(String... args) throws Exception {
        var file = new File(FILE_PATH);
        if (file.exists()) {
            log.info("File {} already exists, skipping generation.", FILE_PATH);
            return;
        }

        log.info("Generating {} rows to {}...", ROWS_COUNT, FILE_PATH);
        var startTime = System.currentTimeMillis();

        var faker = new Faker();

        try (var writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("id,name,email,address,city,country");
            writer.newLine();

            for (var i = 1; i <= ROWS_COUNT; i++) {
                var row = String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                        i,
                        faker.name().fullName().replace("\"", "\"\""),
                        faker.internet().emailAddress().replace("\"", "\"\""),
                        faker.address().streetAddress().replace("\"", "\"\""),
                        faker.address().city().replace("\"", "\"\""),
                        faker.address().country().replace("\"", "\"\"")
                );
                writer.write(row);
                writer.newLine();

                if (i % 100_000 == 0) {
                    log.info("Generated {} rows...", i);
                }
            }
        } catch (IOException e) {
            log.error("Error generating CSV file", e);
            throw e;
        }

        var endTime = System.currentTimeMillis();
        log.info("Generation finished in {} ms", (endTime - startTime));

        applicationEventPublisher.publishEvent(DatasetGeneratedEvent.class);
    }
}
