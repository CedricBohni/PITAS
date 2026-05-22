package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface SchedulerOutputReceivedPort {
    void sendOutputData(SchedulerOutputReceivedEvent event);
}
