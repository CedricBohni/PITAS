package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.AuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.RetrieveOpenAuctionsUseCase;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Collection;

/**
 * Controller that handles HTTP requests for retrieving auctions hosted by this auction house that
 * are open for bids. This controller implements the {@link RetrieveOpenAuctionsUseCase} use case
 * using the {@link RetrieveOpenAuctionsQuery}.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveOpenAuctionsWebController {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveOpenAuctionsWebController.class);


    private final RetrieveOpenAuctionsUseCase retrieveAuctionListUseCase;
    private final ConfigProperties config;

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Handles HTTP GET requests to retrieve the auctions that are open. Note: you are free to modify
     * this handler as you see fit to reflect the discussions for the uniform HTTP API for the
     * auction house. You should also ensure that this handler has the exact behavior you would expect
     * from the defined uniform HTTP API (status codes, returned payload, HTTP headers, etc.).
     *
     * @return a representation of a collection with the auctions that are open for bids
     */
    @GetMapping(path = "/auctions")
    public ResponseEntity<String> retrieveOpenAuctions() {
        try {
            Collection<Auction> auctions = retrieveAuctionListUseCase.retrieveAuctions(new RetrieveOpenAuctionsQuery());

            ArrayNode array = mapper.createArrayNode();

            auctions.forEach(auction -> {
                AuctionJsonRepresentation representation = new AuctionJsonRepresentation(auction);
                array.add(mapper.valueToTree(representation));
            });

            HttpHeaders responseHeaders = createResponseHeaders();

            ObjectNode jsonResponse = mapper.createObjectNode();
            jsonResponse.set("auctions", array);

            return new ResponseEntity<>(jsonResponse.toString(), responseHeaders, HttpStatus.OK);

        } catch (Exception e) {
            LOGGER.error("Error retrieving open auctions: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error retrieving open auctions");
        }
    }

    private HttpHeaders createResponseHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_TYPE, "application/auction-list+json");

        headers.add(HttpHeaders.CONTENT_TYPE, "application/auction-list+json");

        // WebSub Hub and Self Links
        addLinkHeader(headers, config.getWebSubHubPubSub(), "hub");
        addLinkHeader(headers, config.getWebSubHuSwitchboard(), "hub");
        addLinkHeader(headers, config.getWebSubAuctionFeedEndpoint(), "self");

        // Auction Feed Links
        addLinkHeader(headers, config.getWebSubAuctionFeedEndpoint(), "information+auctionhouse");
        addLinkHeader(headers, config.getWebSubAuctionFeedEndpoint(), "computation+auctionhouse");

        // Discovery Links
        for (int i = 1; i < 4; i++) {
            URI discoveryLink = config.getDiscoveryLinks("ah" + i);
            addLinkHeader(headers, discoveryLink, "information+auctionhouse");
            addLinkHeader(headers, discoveryLink, "computation+auctionhouse");
        }

        return headers;
    }


    private void addLinkHeader(HttpHeaders headers, URI url, String rel) {
        headers.add(HttpHeaders.LINK, "<" + url + ">; rel=\"" + rel + "\"");
    }
}
