package ch.unisg.pitas.workerpool.application.port.in;


import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface StartWorkerUseCase {

    void startWorker(StartWorkerCommand command) throws WorkerNotFoundError;
}
