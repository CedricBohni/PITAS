package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.CrawlJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedCrawlerUseCase;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@Profile("crawl-websub")
@RequiredArgsConstructor
public class SubscribeToAuctionFeedCrawlerWebController {
    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedCrawlerWebController.class);

    private final SubscribeToAuctionFeedCrawlerUseCase subscribeToAuctionFeedCrawlerUseCase;

    /**
     * Handles an HTTP POST request for subscribing to an auction feed.
     *
     * @return a 200 OK status code if the subscription is successful
     */
    @PostMapping(path = "/subscribeToCrawler/", consumes = CrawlJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<Void> subscribeToFeed(@RequestBody CrawlJsonRepresentation payload) {

        LOGGER.info("Received Crawl Post request for category: {} and seedURL: {}", payload.getCategory(), payload.getSeedURL());

        try {
            SubscribeToAuctionFeedCrawlerCommand command;
            if (payload.getSeedURL() == null || payload.getSeedURL().trim().isEmpty()) {
                command = new SubscribeToAuctionFeedCrawlerCommand(null, payload.getCategory());
            } else {
                URI entryUri = URI.create(payload.getSeedURL());
                command = new SubscribeToAuctionFeedCrawlerCommand(entryUri, payload.getCategory());
            }

            subscribeToAuctionFeedCrawlerUseCase.startSubscribeAndCrawl(command);

            LOGGER.info("Successfully subscribed and crawled for category: {} with seed URL: {}", payload.getCategory(), payload.getSeedURL());
            return new ResponseEntity<>(HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid seed URL provided: {}", payload.getSeedURL(), e);
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            LOGGER.error("Error processing the Crawl Post request for category: {} and seedURL: {}", payload.getCategory(), payload.getSeedURL(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
