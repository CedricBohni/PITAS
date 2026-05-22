package ch.unisg.pitas.scheduler.application.port.out;

public interface WorkerAssignedEventPort {
    void publishWorkerAssignedEvent(WorkerAssignedEvent workerAssignedEvent);
}
