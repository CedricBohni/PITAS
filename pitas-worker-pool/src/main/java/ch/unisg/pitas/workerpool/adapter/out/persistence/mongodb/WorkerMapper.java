package ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb;

import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
class WorkerMapper {

    @Autowired
    private WorkerList workerList;

    Worker mapToDomainEntity(MongoWorkerDocument worker) {
        return Worker.createWithIdNameUriTypeInputOutputStatusProvider(
            new Worker.WorkerId(worker.workerId),
            new Worker.WorkerName(worker.workerName),
            new Worker.WorkerType(worker.workerType),
            new Worker.InputData(worker.inputData),
            new Worker.OutputData(worker.outputData),
            new Worker.WorkerServiceOriginalURI(worker.serviceProvider),
            new Worker.WorkerStatus(Worker.Status.valueOf(worker.workerStatus))
        );
    }

    MongoWorkerDocument mapToMongoDocument(Worker worker) {

        String serviceProvider =
            (worker.getWorkerServiceOriginalURI() == null) ? ""
                : worker.getWorkerServiceOriginalURI().getValue();

        String WorkerInputData =
            (worker.getInputData() == null) ? ""
                : worker.getInputData().getValue();

        String WorkerOutputData =
            (worker.getOutputData() == null) ? ""
                : worker.getOutputData().getValue();

        return new MongoWorkerDocument(
            worker.getWorkerId().getValue(),
            worker.getWorkerName().getValue(),
            worker.getWorkerType().getValue(),
            WorkerInputData,
            WorkerOutputData,
            serviceProvider,
            workerList.getWorkerListName().getValue(),
            worker.getWorkerStatus().getValue().toString()
        );
    }
}
