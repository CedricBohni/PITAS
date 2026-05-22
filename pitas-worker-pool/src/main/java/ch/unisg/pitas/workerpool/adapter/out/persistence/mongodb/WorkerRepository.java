package ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkerRepository extends MongoRepository<MongoWorkerDocument, String> {

    MongoWorkerDocument findByWorkerId(String workerId, String workerListName);

    List<MongoWorkerDocument> findByWorkerListName(String workerListName);

    List<MongoWorkerDocument> findByWorkerStatusAndWorkerType(String workerStatus, String workerType, String workerListName);

    MongoWorkerDocument findFirstByWorkerStatusAndWorkerType(String workerStatus, String workerType);
}
