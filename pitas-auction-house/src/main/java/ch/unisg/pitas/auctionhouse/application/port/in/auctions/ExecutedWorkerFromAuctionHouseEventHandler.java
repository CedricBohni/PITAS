package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

public interface ExecutedWorkerFromAuctionHouseEventHandler {
    void handleExecutedJobEvent(ExecutedWorkerFromAuctionHouseEvent event);
}
