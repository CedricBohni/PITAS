package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "mqtt"})
public class AsyncService {
    private static final Logger LOGGER = LogManager.getLogger(AsyncService.class);

    private final SubscribeToAuctionFeedPort subscribeToAuctionFeedPort;

    @Async("AsyncExecutor")
    CompletableFuture<Boolean> subscribeToEndpoint(Auction.AuctionFeedId endpoint) {

        LOGGER.info("Processing endpoint {} with Thread {}", endpoint, Thread.currentThread().getName());
        try {
            subscribeToAuctionFeedPort.subscribeToFeed(endpoint, null);
            LOGGER.info("Successfully subscribed to auction feed: {}", endpoint.value());
            return CompletableFuture.completedFuture(true);
        } catch (Exception e) {
            LOGGER.error("Failed to subscribe to auction feed {}: {}", endpoint.value(), e.getMessage());
            return CompletableFuture.completedFuture(false);
        }
    }

    @Async("AsyncExecutor")
    public void asyncCrawl(SubscribeToAuctionFeedCrawlerUseCase subscribeToAuctionFeedCrawlerUseCase, String category) {
        subscribeToAuctionFeedCrawlerUseCase.startSubscribeAndCrawl(new SubscribeToAuctionFeedCrawlerCommand(null, category));
    }

}
