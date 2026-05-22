package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface NoWinnerFoundEventPort {

    void publishNoWinnerFoundEvent(NoWinnerFoundEvent event);
}
