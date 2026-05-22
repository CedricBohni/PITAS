package ch.unisg.pitas.workerpool.application.port.in;


import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface WorkerFinishedEventHandler {

    boolean handleWorkerFinished(WorkerFinishedEvent workerFinishedEvent) throws WorkerNotFoundError;
}
