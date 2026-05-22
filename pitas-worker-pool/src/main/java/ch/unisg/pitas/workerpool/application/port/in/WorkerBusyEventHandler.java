package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface WorkerBusyEventHandler {

    boolean handleWorkerBusy(WorkerBusyEvent workerBusyEvent) throws WorkerNotFoundError;
}
