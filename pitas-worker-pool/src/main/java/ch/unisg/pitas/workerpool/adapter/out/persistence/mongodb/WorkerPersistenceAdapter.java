package ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb;

import ch.unisg.pitas.workerpool.application.port.out.AddWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WorkerPersistenceAdapter implements
    AddWorkerPort,
    UpdateWorkerPort,
    LoadWorkerPort {

    @Autowired
    private final WorkerRepository workerRepository;

    private final WorkerMapper workerMapper;

    @Override
    public void addWorker(Worker worker) {
        MongoWorkerDocument mongoWorkerDocument = workerMapper.mapToMongoDocument(worker);
        workerRepository.insert(mongoWorkerDocument);
    }

    @Override
    public void updateWorker(Worker worker) {
        MongoWorkerDocument mongoWorkerDocument = workerMapper.mapToMongoDocument(worker);
        workerRepository.save(mongoWorkerDocument);
    }

    @Override
    public Worker loadWorkerById(Worker.WorkerId workerId, WorkerList.WorkerListName workerListName) throws WorkerNotFoundError {
        MongoWorkerDocument mongoWorkerDocument = workerRepository.findByWorkerId(workerId.getValue(), workerListName.getValue());
        if (mongoWorkerDocument == null) {
            throw new WorkerNotFoundError();
        }
        return workerMapper.mapToDomainEntity(mongoWorkerDocument);
    }

    @Override
    public List<Worker> loadWorkerByWorkerListName(WorkerList.WorkerListName workerListName) throws WorkerNotFoundError {
        List<MongoWorkerDocument> mongoWorkerDocument = workerRepository.findByWorkerListName(workerListName.getValue());
        if (mongoWorkerDocument == null  || mongoWorkerDocument.isEmpty()) {
            throw new WorkerNotFoundError();
        }
        return mongoWorkerDocument.stream().map(workerMapper::mapToDomainEntity).toList();
    }

    @Override
    public Worker loadWorkerByStatusAndType(WorkerList.WorkerListName workerListName, Worker.WorkerType workerType, Worker.WorkerStatus workerStatus) throws WorkerNotFoundError {
        MongoWorkerDocument mongoWorkerDocument = workerRepository.findFirstByWorkerStatusAndWorkerType(workerStatus.getValue().toString(), workerType.getValue());
        if (mongoWorkerDocument == null) {
            throw new WorkerNotFoundError();
        }
        return workerMapper.mapToDomainEntity(mongoWorkerDocument);
    }
}
