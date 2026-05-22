package ch.unisg.pitas.workerpool.application.handler;

import ch.unisg.pitas.workerpool.application.port.in.WorkerFreeEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerFreeEventHandler;
import ch.unisg.pitas.workerpool.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkerFreeHandler implements WorkerFreeEventHandler {

    @Autowired
    private WorkerList workerList;

    private final UpdateWorkerPort updateWorkerInRepositoryPort;

    @Override
    public boolean handleWorkerFree(WorkerFreeEvent WorkerFreeEvent) {

        try {
            boolean result = workerList.changeWorkerStatusToFree(WorkerFreeEvent.getWorkerId());

            if (result) {
                Worker Worker = workerList.retrieveWorkerById(WorkerFreeEvent.getWorkerId());
                updateWorkerInRepositoryPort.updateWorker(Worker);
            }
            return result;
        } catch (WorkerNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
