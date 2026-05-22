package ch.unisg.pitas.auctionhouse.adapter.in.messaging.websub;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEventHandler;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class is a template for handling auction started events received via WebSub
 */
@RestController
@Profile({"directory-websub", "crawl-websub"})
@RequiredArgsConstructor
public class AuctionStartedEventListenerWebSubAdapter {

    private static final Logger LOGGER = LogManager.getLogger(AuctionStartedEventListenerWebSubAdapter.class);
    private final ObjectMapper mapper = new ObjectMapper();

    private final AuctionLaunchedEventHandler auctionLaunchedEventHandler;

    @PostMapping(path = "/auctions/{subId}/websubcallback/", consumes = MediaType.ALL_VALUE)
    public ResponseEntity<Void> handleAuctionLaunchedEvent(
        @PathVariable("subId") String subId,
        @RequestBody JsonNode payload,
        @RequestHeader(value = "Link", required = false) String linkHeader
    ) {

        LOGGER.info("Received auction started event via WebSub from Hub: {} with payload: {}", subId, payload);

        try {
            String selfUrl = extractSelfUrl(linkHeader);

            if (selfUrl == null) {
                LOGGER.warn("No valid self URL found in Link header. Aborting.");
                return ResponseEntity.badRequest().build();
            }

            JsonNode auctions = getAuctions(selfUrl);
            if (auctions == null || !auctions.isArray()) {
                LOGGER.warn("No auctions data found or invalid format.");
                return ResponseEntity.noContent().build();
            }

            for (JsonNode auction : auctions) {
                try {
                    String auctionId = auction.get("auctionId").asText();
                    String jobType = auction.get("jobType").asText();
                    LOGGER.info("Processing Auction ID: {}", auctionId);

                    String bidURL = selfUrl + "/" + auctionId + "/bids";

                    AuctionLaunchedEvent auctionLaunchedEvent = new AuctionLaunchedEvent(
                        new AuctionedJob.JobType(jobType),
                        new Auction.CallbackUri(new URI(bidURL)),
                        new Auction.AuctionId(auctionId)
                    );

                    auctionLaunchedEventHandler.handleEvent(auctionLaunchedEvent);
                } catch (URISyntaxException e) {
                    LOGGER.error("Invalid URI while processing auction: {}", auction, e);
                } catch (Exception e) {
                    LOGGER.error("Error processing auction: {}", auction, e);
                }
            }

            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            LOGGER.error("Error handling auction started event: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private String extractSelfUrl(String linkHeader) {
        if (linkHeader == null || linkHeader.isEmpty()) {
            LOGGER.warn("Link header is missing or empty.");
            return null;
        }

        Pattern pattern = Pattern.compile("<([^>]+)>;\\s*rel=self");
        Matcher matcher = pattern.matcher(linkHeader);
        if (matcher.find()) {
            String selfUrl = matcher.group(1);
            LOGGER.info("Extracted self URL: {}", selfUrl);
            return selfUrl;
        }

        LOGGER.warn("No 'self' URL found in Link header.");
        return null;
    }

    private JsonNode getAuctions(String selfUrl) {
        try {
            HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                    .uri(URI.create(selfUrl))
                    .header("Accept", "application/auction-list+json")
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofString()
            );

            JsonNode body = mapper.readTree(response.body());
            return body.get("auctions");
        } catch (Exception e) {
            LOGGER.error("Failed to get auctions from self URL '{}': {}", selfUrl, e.getMessage(), e);
            return null;
        }
    }
}
