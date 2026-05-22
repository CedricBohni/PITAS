package ch.unisg.pitas.workerpool.application.handler;

import ch.unisg.pitas.workerpool.application.port.in.WorkerFinishedEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerFinishedEventHandler;
import ch.unisg.pitas.workerpool.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkerFinishedHandler implements WorkerFinishedEventHandler {

    @Autowired
    private WorkerList workerList;

    private final UpdateWorkerPort updateWorkerInRepositoryPort;


    @Override
    public boolean handleWorkerFinished(WorkerFinishedEvent WorkerFinishedEvent) {

        try {
            boolean result = workerList.changeWorkerStatusToFree(WorkerFinishedEvent.getWorkerId());
            if (result) {
                Worker Worker = workerList.retrieveWorkerById(WorkerFinishedEvent.getWorkerId());
                updateWorkerInRepositoryPort.updateWorker(Worker);
            }

            return result;
        } catch (WorkerNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
