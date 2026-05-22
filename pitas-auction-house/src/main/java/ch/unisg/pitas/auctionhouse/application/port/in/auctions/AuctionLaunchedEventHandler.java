package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

public interface AuctionLaunchedEventHandler {

    void handleEvent(AuctionLaunchedEvent event);
}
