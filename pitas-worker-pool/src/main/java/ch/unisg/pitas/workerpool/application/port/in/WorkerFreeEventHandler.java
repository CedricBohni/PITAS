package ch.unisg.pitas.workerpool.application.port.in;


import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface WorkerFreeEventHandler {

    boolean handleWorkerFree(WorkerFreeEvent workerFreeEvent) throws WorkerNotFoundError;
}
