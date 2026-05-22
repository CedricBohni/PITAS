package ch.unisg.pitas.auctionhouse.adapter.out.messaging.websub;

import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Profile({"crawl-websub", "directory-websub"})
@RequiredArgsConstructor
public class SubscribeToAuctionFeedWebSubAdapter implements SubscribeToAuctionFeedPort {
    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedWebSubAdapter.class);

    private final ConfigProperties config;

    @Override
    public List<String> subscribeToFeed(Auction.AuctionFeedId feedId, String category) {
        LOGGER.info("Subscribing to auction feed via WebSub: {}", feedId.value());

        List<String> nextLinks = new ArrayList<>();

        try {
            // Step 1: Discover the WebSub hub
            String feedUrl = feedId.value();
            HttpResponse<String> feedResponse = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                    .uri(URI.create(feedUrl))
                    .GET()
                    .build(),
                HttpResponse.BodyHandlers.ofString()
            );

            List<String> hubUrls = extractAllLinkUrlsFromHeader(feedResponse.headers(), "hub");
            String selfUrl = extractSelfUrlFromHeader(feedResponse.headers(), "Link");
            if (category != null) {
                nextLinks = extractAllLinkUrlsFromHeader(feedResponse.headers(), category);
            }

            if (hubUrls.isEmpty() || selfUrl == null) {
                throw new IllegalStateException("Could not find hub or self link in feed.");
            }
            int id = 0;
            for (String hubUrl : hubUrls) {
                id++;
                LOGGER.info("Discovered hub URL: {}", hubUrl);
                LOGGER.info("Discovered self URL: {}", selfUrl);

                String callbackUrl = config.getWebSubAuctionFeedEndpoint().toString() + "/" + id + "/websubcallback/";
                LOGGER.info("Send subscription to Hub: {} with callbackUrl: {}", hubUrl, callbackUrl);
                subscribeToAuction(callbackUrl, hubUrl, selfUrl);
            }
        } catch (Exception e) {
            LOGGER.info("Failed to subscribe to {}", feedId.value());
        }
        return nextLinks;
    }

    private void subscribeToAuction(String callbackUrl, String hubUrl, String selfUrl) throws IOException, InterruptedException {
        String requestBody =
            "hub.mode=subscribe"
                + "&hub.topic=" + URLEncoder.encode(selfUrl, StandardCharsets.UTF_8)
                + "&hub.callback=" + URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);

        HttpResponse<String> subscriptionResponse = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder()
                .uri(URI.create(hubUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build(),
            HttpResponse.BodyHandlers.ofString()
        );

        if (200 <= subscriptionResponse.statusCode() && subscriptionResponse.statusCode() < 300) {
            LOGGER.info("Successfully subscribed to feed: {} on Hub: {}", selfUrl, hubUrl);
        } else {
            LOGGER.info("Failed to subscribe to: {} Response code: {}", selfUrl, subscriptionResponse.statusCode());
        }
    }

    /**
     * Extracts all hub URLs from the headers.
     *
     * @param headers The HTTP headers
     * @return A list of all hub URLs
     */
    public List<String> extractAllLinkUrlsFromHeader(HttpHeaders headers, String linkValue) {
        return headers.allValues("Link").stream()
            .flatMap(headerValue -> Arrays.stream(headerValue.split(","))) // Split by commas
            .map(String::trim) // Trim whitespace
            .filter(link -> link.contains("rel=\"" + linkValue + "\"")) // Check for rel="hub"
            .map(link -> {
                int start = link.indexOf('<') + 1; // Start of the URL
                int end = link.indexOf('>'); // End of the URL
                if (start > 0 && end > start) {
                    return link.substring(start, end); // Extract the URL
                }
                return null; // Return null if parsing fails
            })
            .filter(Objects::nonNull) // Filter out nulls
            .collect(Collectors.toList()); // Collect all hub URLs into a list
    }

    /**
     * Extracts the self URL from the headers.
     *
     * @param headers    The HTTP headers
     * @param headerName The name of the header (e.g., "Link")
     * @return The self URL or null if not found
     */
    public String extractSelfUrlFromHeader(HttpHeaders headers, String headerName) {
        return headers.allValues(headerName).stream()
            .flatMap(headerValue -> Arrays.stream(headerValue.split(","))) // Split by commas
            .map(String::trim) // Trim whitespace
            .filter(link -> link.contains("rel=\"self\"")) // Check for rel="self"
            .map(link -> {
                int start = link.indexOf('<') + 1; // Start of the URL
                int end = link.indexOf('>'); // End of the URL
                if (start > 0 && end > start) {
                    return link.substring(start, end); // Extract the URL
                }
                return null; // Return null if parsing fails
            })
            .filter(Objects::nonNull) // Filter out nulls
            .findFirst() // Get the first match
            .orElse(null); // Return null if no match is found
    }
}
