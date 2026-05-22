package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

/**
 * Port for sending out auction started events
 */
public interface AuctionStartedEventPort {

    void publishAuctionStartedEvent(AuctionStartedEvent event);
}
