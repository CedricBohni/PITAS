package ch.unisg.pitas.auctionhouse.adapter.out.messaging.http;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionWinnerJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWinnerFoundEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionWinnerFoundEventPort;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.jsonpointer.JsonPointer;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.ReplaceOperation;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Another auction house has won the auction and we inform them
 */
@Component
@RequiredArgsConstructor
@Profile({"directory-websub", "crawl-websub", "http"})
public class PublishAuctionWinnerFoundEventHttpAdapter implements AuctionWinnerFoundEventPort {

    private static final Logger LOGGER = LogManager.getLogger(PublishAuctionWinnerFoundEventHttpAdapter.class);

    private final ConfigProperties config;

    @Override
    public void publishAuctionWinnerFoundEvent(AuctionWinnerFoundEvent event) {
        LOGGER.info("Publishing auction winner event via HTTP for Auction ID: {}", event.auction().getAuctionId().value());

        try {
            String requestBody = AuctionWinnerJsonRepresentation.serialize(
                event.auction().getJob(),
                config.getWebSubAuctionFeedEndpoint() + "/" + event.auction().getAuctionId().value() + "/result"
            );

            LOGGER.info("Winbid callback {}", event.winningBid().getWinCallbackUri());

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(event.winningBid().getWinCallbackUri().value()))
                .header("Content-Type", AuctionWinnerJsonRepresentation.MEDIA_TYPE)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
            LOGGER.info("Sending Job to winner event: {}", request.uri().toString());

            client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("Auction winner event successfully sent.");

            JsonPatch jsonPatch = new JsonPatch(List.of(
                new ReplaceOperation(new JsonPointer("/schedulerStatus"), new TextNode("RUNNING"))
            ));

            requestBody = new ObjectMapper().writeValueAsString(jsonPatch);

            request = HttpRequest.newBuilder()
                .uri(URI.create(config.getSchedulerUri() + "/scheduler/" + event.auction().getAuctionId().value()))
                .header("Content-Type", "application/json-patch+json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

            client = HttpClient.newHttpClient();
            client.send(request, HttpResponse.BodyHandlers.ofString());

            LOGGER.info("Job unassigned sent successfully for Job ID: {}", event.auction().getAuctionId().value());

        } catch (Exception e) {
            LOGGER.error("Failed to publish auction winner event for Auction ID: {}", event.auction().getAuctionId().value());
            throw new RuntimeException("Error while publishing auction winner event.", e);
        }
    }

}
