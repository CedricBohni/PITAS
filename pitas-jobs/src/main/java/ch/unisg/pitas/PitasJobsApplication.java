package ch.unisg.pitas;

import ch.unisg.pitas.jobs.adapter.out.persistence.mongodb.JobRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableMongoRepositories(basePackageClasses = JobRepository.class)
public class PitasJobsApplication {

    public static void main(String[] args) {
        SpringApplication pitasJobsApp = new SpringApplication(PitasJobsApplication.class);
        pitasJobsApp.run(args);

    }

}
