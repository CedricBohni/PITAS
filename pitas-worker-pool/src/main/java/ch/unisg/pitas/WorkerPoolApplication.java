package ch.unisg.pitas;

import ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb.WorkerRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@SpringBootApplication
@EnableAsync
@EnableMongoRepositories(basePackageClasses = WorkerRepository.class)
public class WorkerPoolApplication {

    public static void main(String[] args) {
        SpringApplication pitasWorkerPoolApp = new SpringApplication(WorkerPoolApplication.class);
        pitasWorkerPoolApp.run(args);
    }

    @Bean("AsyncExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(11);
        executor.setMaxPoolSize(11);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("Async-");
        executor.initialize();
        return executor;
    }

}
