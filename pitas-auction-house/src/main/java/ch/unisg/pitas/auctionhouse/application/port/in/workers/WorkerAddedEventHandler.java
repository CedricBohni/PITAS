package ch.unisg.pitas.auctionhouse.application.port.in.workers;

public interface WorkerAddedEventHandler {

    void handleNewWorkerEvent(WorkerAddedEvent workerAddedEvent);
}
