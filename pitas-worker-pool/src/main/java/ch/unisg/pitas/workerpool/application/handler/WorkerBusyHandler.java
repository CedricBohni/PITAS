package ch.unisg.pitas.workerpool.application.handler;


import ch.unisg.pitas.workerpool.application.port.in.WorkerBusyEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerBusyEventHandler;
import ch.unisg.pitas.workerpool.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkerBusyHandler implements WorkerBusyEventHandler {

    @Autowired
    private WorkerList workerList;

    private final UpdateWorkerPort updateWorkerInRepositoryPort;

    @Override
    public boolean handleWorkerBusy(WorkerBusyEvent workerBusyEvent) throws WorkerNotFoundError {

        boolean result = workerList.changeWorkerStatusToBusy(workerBusyEvent.getWorkerId());

        if (result) {
            Worker worker = workerList.retrieveWorkerById(workerBusyEvent.getWorkerId());
            updateWorkerInRepositoryPort.updateWorker(worker);
        }

        return result;
    }
}
