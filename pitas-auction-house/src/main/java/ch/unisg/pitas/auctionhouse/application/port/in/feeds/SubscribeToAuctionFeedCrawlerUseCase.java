package ch.unisg.pitas.auctionhouse.application.port.in.feeds;

public interface SubscribeToAuctionFeedCrawlerUseCase {
    void startSubscribeAndCrawl(SubscribeToAuctionFeedCrawlerCommand command);

}
