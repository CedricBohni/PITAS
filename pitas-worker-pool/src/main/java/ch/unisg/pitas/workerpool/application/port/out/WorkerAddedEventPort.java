package ch.unisg.pitas.workerpool.application.port.out;

public interface WorkerAddedEventPort {

    void workerAdded(WorkerAddedEvent workerAddedEvent);
}
