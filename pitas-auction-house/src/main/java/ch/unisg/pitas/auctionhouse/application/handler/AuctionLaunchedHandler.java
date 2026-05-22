package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionLaunchedEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.out.bids.PlaceBidForAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Transactional
@Component
@RequiredArgsConstructor
public class AuctionLaunchedHandler implements AuctionLaunchedEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(AuctionLaunchedHandler.class);

    @Autowired
    private final PlaceBidForAuctionPort placeBidForAuctionPort;

    @Override
    public void handleEvent(AuctionLaunchedEvent event) {
        String auctionId = event.getAuctionId().value();
        String jobType = event.getJobType().value();

        if (WorkerRegistry.getInstance().containsJobType(event.getJobType())) {
            LOGGER.info("Capable to execute job type '{}'. Placing bid for auction ID: {}", jobType, auctionId);

            try {
                placeBidForAuctionPort.placeBid(event.getAuctionId(), event.getBidCallback());
                LOGGER.info("Successfully placed bid for auction ID: {}", auctionId);
            } catch (Exception e) {
                LOGGER.error("Failed to place bid for auction ID: {}. Error: {}", auctionId, e.getMessage(), e);
            }
        } else {
            LOGGER.info("Job type '{}' is not supported. Ignoring auction ID: {}.", jobType, auctionId);
        }
    }
}
