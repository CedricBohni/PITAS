package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

public interface JobDelegatedEventPort {

    void publishJobDeligatedEvent(JobDelegatedEvent event);
}
