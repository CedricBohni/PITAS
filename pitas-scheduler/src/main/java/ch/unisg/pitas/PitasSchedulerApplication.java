package ch.unisg.pitas;

import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.SchedulerRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories(basePackageClasses = SchedulerRepository.class)
public class PitasSchedulerApplication {

    public static void main(String[] args) {
        SpringApplication pitasSchedulerApp = new SpringApplication(PitasSchedulerApplication.class);
        pitasSchedulerApp.run(args);

    }

}
