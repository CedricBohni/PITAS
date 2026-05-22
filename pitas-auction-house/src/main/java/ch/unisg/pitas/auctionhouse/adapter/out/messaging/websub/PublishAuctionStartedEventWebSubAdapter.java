package ch.unisg.pitas.auctionhouse.adapter.out.messaging.websub;

import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionStartedEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * This class is a template for notifying a WebSub Hub that a new auction was started.
 */
@Component
@Profile({"directory-websub", "crawl-websub"})
@RequiredArgsConstructor
public class PublishAuctionStartedEventWebSubAdapter implements AuctionStartedEventPort {
    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionStartedEventWebSubAdapter.class);

    private final ConfigProperties config;

    @Override
    public void publishAuctionStartedEvent(AuctionStartedEvent event) {
        LOGGER.info("Publishing auction started event via WebSub");

        try {
            URI hubURL = config.getPubSubuUbPublishEndpoint();
            URI topicUrl = config.getWebSubAuctionFeedEndpoint();

            String requestBody = "hub.mode=publish&hub.url=" + topicUrl;

            HttpRequest request = HttpRequest.newBuilder()
                .uri(hubURL)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> subscriptionResponse = client.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = subscriptionResponse.statusCode();

            if (statusCode >= 200 && statusCode < 300) {
                LOGGER.info("Successfully published auction started event via WebSub");
            } else {
                LOGGER.error("Failed to publish auction started event. Response code: {}, Response body: {}", statusCode, subscriptionResponse);
            }
        } catch (Exception e) {
            LOGGER.error("Error occurred while publishing auction started event", e);
        }
    }
}
