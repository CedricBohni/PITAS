package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

import java.util.List;

public interface LoadWorkerPort {

    Worker loadWorkerById(Worker.WorkerId jobId, WorkerList.WorkerListName workerListName) throws WorkerNotFoundError;

    Worker loadWorkerByStatusAndType(WorkerList.WorkerListName workerListName, Worker.WorkerType workerType, Worker.WorkerStatus workerStatus) throws WorkerNotFoundError;

    List<Worker> loadWorkerByWorkerListName(WorkerList.WorkerListName workerListName) throws WorkerNotFoundError;

}
