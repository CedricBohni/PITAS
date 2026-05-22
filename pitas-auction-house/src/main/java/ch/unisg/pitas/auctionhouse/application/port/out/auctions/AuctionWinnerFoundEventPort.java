package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

/**
 * Port for sending out auction won events
 */
public interface AuctionWinnerFoundEventPort {

    void publishAuctionWinnerFoundEvent(AuctionWinnerFoundEvent event);
}
