package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;


@Service
@Profile("crawl-websub")
@RequiredArgsConstructor
public class SubscribeToAuctionFeedCrawlerService implements SubscribeToAuctionFeedCrawlerUseCase {
    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedCrawlerService.class);


    private final SubscribeToAuctionFeedPort subscribeToAuctionFeedPort;
    private final AsyncService asyncService;
    private final ConfigProperties config;

    @Scheduled(fixedDelay = 1200000) //20 minutes
    private void executeAtStartup() {
        LOGGER.info("Executing subscription and crawling at Routine.");
        asyncService.asyncCrawl(this, "information");
        asyncService.asyncCrawl(this, "computation");
    }

    @Override
    public void startSubscribeAndCrawl(SubscribeToAuctionFeedCrawlerCommand command) {
        List<String> links = initializeLinks(command.getSeedURL());

        subscribeAndCrawl(links, command.getCategory());
        LOGGER.info("Completed subscription and crawling for category: {}.", command.getCategory());
    }

    private List<String> initializeLinks(URI seedURL) {
        List<String> links = new ArrayList<>();

        if (seedURL != null) {
            links.add(seedURL.toString());
            LOGGER.info("Seed URL provided: {}", seedURL);
        } else {
            addInitialAuctionHouseLinks(links);
        }

        return links;
    }

    private void addInitialAuctionHouseLinks(List<String> links) {
        for (int i = 1; i <= 3; i++) {
            String discoveryLink = config.getDiscoveryLinks("ah" + i).toString();
            if (discoveryLink != null) {
                links.add(discoveryLink);
                LOGGER.info("Added discovery link: {}", discoveryLink);
            } else {
                LOGGER.warn("Discovery link for ah{} is null", i);
            }
        }
    }

    private void subscribeAndCrawl(List<String> links, String category) {
        LOGGER.info("Starting subscription and crawling for category: {}", category);

        int i = 0;
        while (i < links.size()) {
            String link = links.get(i);
            try {
                List<String> feeds = subscribeToAuctionFeedPort
                    .subscribeToFeed(new Auction.AuctionFeedId(link), category + "+auctionhouse");

                LOGGER.info("Discovered feeds from {}: {}", link, feeds);
                for (String feed : feeds) {
                    if (!links.contains(feed)) {
                        LOGGER.info("found new link: {}", feed);
                        links.add(feed);
                    }
                }
                i++;
            } catch (Exception e) {
                LOGGER.error("Error subscribing to feed from link: {}. Skipping link.", link, e);
            }
        }
    }
}
