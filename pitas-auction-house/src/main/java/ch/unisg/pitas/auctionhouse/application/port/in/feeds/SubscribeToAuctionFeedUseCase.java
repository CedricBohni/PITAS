package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

public interface SubscribeToAuctionFeedUseCase {

    void subscribeToFeed(SubscribeToAuctionFeedCommand command);
}
