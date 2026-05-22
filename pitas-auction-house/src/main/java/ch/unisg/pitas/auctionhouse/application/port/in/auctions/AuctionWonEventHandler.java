package ch.unisg.pitas.auctionhouse.application.port.in.auctions;

public interface AuctionWonEventHandler {

    void handleAuctionWonEvent(AuctionWonEvent auctionWonEvent);
}
