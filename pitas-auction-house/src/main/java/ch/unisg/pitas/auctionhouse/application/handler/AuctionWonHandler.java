package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionWonEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.AuctionWonEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.CreateJobWonAuctionEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.CreateJobWonAuctionPort;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

/**
 * Handler for auction started events. This handler will automatically bid in any auction for a
 * job of known type, i.e. a job for which the auction house knows an worker is available.
 */
@Component
@Transactional
@RequiredArgsConstructor
public class AuctionWonHandler implements AuctionWonEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(AuctionWonHandler.class);

    private final CreateJobWonAuctionPort createJobWonAuctionPort;

    /**
     * Handles an auction won event and informs the scheduler to do the job.
     *
     * @param auctionWonEvent the auction started domain event
     */
    @Override
    public void handleAuctionWonEvent(AuctionWonEvent auctionWonEvent) {

        if (WorkerRegistry.getInstance().containsJobType(auctionWonEvent.getAuctionedJob().getJobType())) {
            LOGGER.info("Scheduling Job ID: {} of type: {}", auctionWonEvent.getAuctionedJob().getJobId().value(), auctionWonEvent.getAuctionedJob().getJobType().value());

            CreateJobWonAuctionEvent createJobWonAuctionEvent = new CreateJobWonAuctionEvent(auctionWonEvent.getAuctionedJob(), auctionWonEvent.getCallback());

            createJobWonAuctionPort.createJobInScheduler(createJobWonAuctionEvent);

        } else {
            LOGGER.warn("Unsupported job type: {}", auctionWonEvent.getAuctionedJob().getJobType());
        }

    }
}
