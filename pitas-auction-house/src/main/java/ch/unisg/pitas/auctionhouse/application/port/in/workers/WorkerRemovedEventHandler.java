package ch.unisg.pitas.auctionhouse.application.port.in.workers;

public interface WorkerRemovedEventHandler {

    void handleWorkerRemovedEvent(WorkerRemovedEvent workerRemovedEvent);
}
