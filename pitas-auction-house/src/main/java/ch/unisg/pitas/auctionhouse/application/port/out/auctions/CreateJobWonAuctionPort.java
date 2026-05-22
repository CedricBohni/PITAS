package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface CreateJobWonAuctionPort {
    void createJobInScheduler(CreateJobWonAuctionEvent event);
}
