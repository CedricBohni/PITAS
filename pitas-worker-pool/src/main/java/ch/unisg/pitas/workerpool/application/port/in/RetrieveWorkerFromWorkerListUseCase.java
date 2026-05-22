package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface RetrieveWorkerFromWorkerListUseCase {
    Worker retrieveWorkerFromWorkerList(WorkerList workerList, RetrieveWorkerFromWorkerListQuery query) throws WorkerNotFoundError;

    Worker retrieveWorkerByTypeAndStatusFromWorkerList(WorkerList workerList, RetrieveWorkerByStatusAndTypeFromWorkerListQuery query) throws WorkerNotFoundError;
}
