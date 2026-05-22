package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedDirectoryCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedDirectoryUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.OutputPortError;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;

/**
 * Controller that handles HTTP requests for subscribing to auction feeds from an Auction House Resource
 * Directory. This controller implements the {@link SubscribeToAuctionFeedDirectoryUseCase} use case
 * using the {@link SubscribeToAuctionFeedDirectoryCommand} command.
 */
@RestController
@Profile("directory-websub")
@RequiredArgsConstructor
public class SubscribeToAuctionFeedDirectoryWebController {
    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedDirectoryWebController.class);

    private final SubscribeToAuctionFeedDirectoryUseCase subscribeToAuctionFeedDirectoryUseCase;
    private final ConfigProperties config;

    /**
     * Handles an HTTP POST request for subscribing to auction feeds listed in an Auction House
     * Resource Directory.
     *
     * @param payload the URI of the Auction House Resource Directory
     * @return a 200 OK status code if the subscription is successful, an error status code otherwise
     */
    @PostMapping(path = "/subscribeToDirectory/")
    public ResponseEntity<Void> subscribeToDirectory(@RequestBody(required = false) String payload) {
        URI directoryUri = getDirectoryUri(payload);

        if (directoryUri == null) {
            LOGGER.error("No valid URI provided for the Auction House Directory.");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        LOGGER.info("Retrieving feeds from directory: {}", directoryUri.toASCIIString());

        try {

            SubscribeToAuctionFeedDirectoryCommand command = new SubscribeToAuctionFeedDirectoryCommand(directoryUri);
            subscribeToAuctionFeedDirectoryUseCase.subscribeToDirectory(command);
            LOGGER.info("Successfully subscribed to directory: {}", directoryUri.toASCIIString());
            return new ResponseEntity<>(HttpStatus.CREATED);

        } catch (OutputPortError e) {
            LOGGER.error("Error subscribing to directory: {}", directoryUri.toASCIIString(), e);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Failed to subscribe to directory", e);
        }
    }

    private URI getDirectoryUri(String payload) {
        if (payload == null) {
            String defaultUri = config.getPropertyByName("websub.discovery.directory");
            if (defaultUri != null) {
                try {
                    return URI.create(defaultUri);
                } catch (IllegalArgumentException e) {
                    LOGGER.warn("Default URI from config is invalid: {}", defaultUri, e);
                }
            } else {
                LOGGER.warn("No default URI configured for Auction House Directory");
            }
        }

        if (payload != null) {
            try {
                return URI.create(payload);
            } catch (IllegalArgumentException e) {
                LOGGER.warn("Invalid URI in the request payload: {}", payload, e);
            }
        }

        return null;
    }
}
