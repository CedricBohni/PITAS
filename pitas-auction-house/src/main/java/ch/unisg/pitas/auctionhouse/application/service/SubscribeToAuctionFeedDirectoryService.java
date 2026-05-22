package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedDirectoryCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.feeds.SubscribeToAuctionFeedDirectoryUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.OutputPortError;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.RetrieveAuctionFeedsFromDirectoryPort;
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
import java.util.concurrent.CompletableFuture;

@Service
@Profile("directory-websub")
@RequiredArgsConstructor
public class SubscribeToAuctionFeedDirectoryService implements SubscribeToAuctionFeedDirectoryUseCase {

    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedDirectoryService.class);

    private final RetrieveAuctionFeedsFromDirectoryPort retrieveAuctionFeedsFromDirectoryPort;
    private final AsyncService asyncService;
    private final ConfigProperties config;

    @Scheduled(fixedDelay = 1200000) // 20 minutes
    private void executeAtStart() {
        try {
            URI directoryUri = URI.create(config.getPropertyByName("websub.discovery.directory"));
            subscribeToDirectory(new SubscribeToAuctionFeedDirectoryCommand(directoryUri));
        } catch (Exception e) {
            LOGGER.error("Error during startup subscription process: {}", e.getMessage(), e);
            throw new RuntimeException("Startup subscription failed", e);
        }
    }

    @Override
    public void subscribeToDirectory(SubscribeToAuctionFeedDirectoryCommand command) throws OutputPortError {

        List<Auction.AuctionFeedId> auctionHouseEndpoints = retrieveAuctionFeedsFromDirectoryPort.retrieveFeedsFromDirectory(command.getFeedId());
        LOGGER.info("Retrieved {} auction house feed endpoints from the directory", auctionHouseEndpoints.size());

        List<CompletableFuture<Boolean>> futures = new ArrayList<>();

        for (Auction.AuctionFeedId endpoint : auctionHouseEndpoints) {
            futures.add(asyncService.subscribeToEndpoint(endpoint));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<Boolean> results = futures.stream()
            .map(CompletableFuture::join)
            .toList();

        long successCount = results.stream().filter(Boolean::booleanValue).count();
        LOGGER.info("Successfully subscribed to {} out of {} auction feeds.", successCount, results.size());

    }
}

