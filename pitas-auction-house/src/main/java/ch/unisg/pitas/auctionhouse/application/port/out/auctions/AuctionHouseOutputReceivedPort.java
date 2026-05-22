package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface AuctionHouseOutputReceivedPort {
    void sendOutputData(AuctionHouseOutputReceivedEvent event);
}
