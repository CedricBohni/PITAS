package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.workerpool.domain.WorkerList;

public interface AddNewWorkerToWorkerListUseCase {
    String addNewWorkerToWorkerList(WorkerList workerList, AddNewWorkerToWorkerListCommand command);
}
