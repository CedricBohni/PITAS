package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

public interface ExecutedWorkerFromSchedulerEventHandler {
    void handleExecutedJobEvent(ExecutedWorkerFromSchedulerEvent event);
}
