package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchedulerRepository extends MongoRepository<MongoSchedulerDocument, String> {

    MongoSchedulerDocument findBySchedulerId(String schedulerId, String schedulerListName);

    List<MongoSchedulerDocument> findBySchedulerListName(String schedulerListName);
}
