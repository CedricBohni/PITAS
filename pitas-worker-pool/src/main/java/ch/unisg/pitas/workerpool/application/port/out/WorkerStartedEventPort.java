package ch.unisg.pitas.workerpool.application.port.out;

public interface WorkerStartedEventPort {

    void workerStarted(WorkerStartedEvent event);

}
