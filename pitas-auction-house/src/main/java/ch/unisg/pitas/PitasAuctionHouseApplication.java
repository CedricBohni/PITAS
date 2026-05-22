package ch.unisg.pitas;

import ch.unisg.pitas.auctionhouse.adapter.out.persistence.mongodb.CreditRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Main TAPAS Auction House application.
 */
@SpringBootApplication
@EnableScheduling
@EnableMongoRepositories(basePackageClasses = CreditRepository.class)
@EnableAsync
public class PitasAuctionHouseApplication {

    public static void main(String[] args) {
        new SpringApplication(PitasAuctionHouseApplication.class).run(args);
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
