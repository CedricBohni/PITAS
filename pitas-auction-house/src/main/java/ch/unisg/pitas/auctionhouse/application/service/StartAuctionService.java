package ch.unisg.pitas.auctionhouse.application.service;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.*;
import ch.unisg.pitas.auctionhouse.application.port.out.credit.LoadCreditPort;
import ch.unisg.pitas.auctionhouse.domain.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service that implements the {@link LaunchAuctionUseCase} to start an auction. If a deadline is
 * specified for the auction, the service automatically closes the auction at the deadline. If a
 * deadline is not specified, the service closes the auction after 10s by default.
 */
@Service
public class StartAuctionService implements LaunchAuctionUseCase {
    private static final Logger LOGGER = LogManager.getLogger(StartAuctionService.class);

    private final static int DEFAULT_AUCTION_DEADLINE_MILLIS = 10000;

    private final AuctionStartedEventPort auctionStartedEventPort;
    private final AuctionWinnerFoundEventPort auctionWinnerFoundEventPort;

    private final JobDelegatedEventPort jobDelegatedEventPort;
    private final NoWinnerFoundEventPort noWinnerFoundEventPort;

    private final ScheduledExecutorService service;
    private final AuctionRegistry auctions;

    private final LoadCreditPort loadCreditPort;

    public StartAuctionService(AuctionStartedEventPort auctionStartedEventPort,
                               AuctionWinnerFoundEventPort auctionWinnerFoundEventPort,
                               JobDelegatedEventPort jobDelegatedEventPort,
                               LoadCreditPort loadCreditPort,
                               NoWinnerFoundEventPort noWinnerFoundEventPort
    ) {
        this.auctionStartedEventPort = auctionStartedEventPort;
        this.auctionWinnerFoundEventPort = auctionWinnerFoundEventPort;
        this.noWinnerFoundEventPort = noWinnerFoundEventPort;
        this.auctions = AuctionRegistry.getInstance();
        this.jobDelegatedEventPort = jobDelegatedEventPort;
        this.service = Executors.newScheduledThreadPool(1);
        this.loadCreditPort = loadCreditPort;
    }

    /**
     * Launches an auction.
     *
     * @param command the domain command used to launch the auction (see {@link LaunchAuctionCommand})
     * @return the launched auction
     */
    @Override
    public Auction.AuctionId launchAuction(LaunchAuctionCommand command) throws NotEnoughBalanceError {
        AuctionedJob.JobCredit jobCredit = command.getAuctionedJob().getCredits();

        AuctionRegistry.Credit credit;
        try {
            credit = auctions.getCreditBalance();
        } catch (CreditNotFoundError e) {
            try {
                credit = loadCreditPort.loadCredit();
                auctions.setCreditBalance(credit);
            } catch (CreditNotFoundError ex) {
                throw new NotEnoughBalanceError("You have no Balance");
            }
        }

        if (jobCredit.value() > credit.value()) {
            throw new NotEnoughBalanceError("Your Balance is too low");
        }

        Auction.AuctionDeadline deadline = command.getDeadline() != null
            ? command.getDeadline()
            : new Auction.AuctionDeadline(DEFAULT_AUCTION_DEADLINE_MILLIS);

        // Create a new auction and add it to the auction registry
        Auction auction = new Auction(command.getAuctionedJob(), deadline);
        auctions.addAuction(auction);

        // Schedule the closing of the auction at the deadline
        service.schedule(new CloseAuctionJob(auction.getAuctionId()), deadline.value(), TimeUnit.MILLISECONDS);

        // Publish an auction started event
        AuctionStartedEvent auctionStartedEvent = new AuctionStartedEvent(auction);
        auctionStartedEventPort.publishAuctionStartedEvent(auctionStartedEvent);

        LOGGER.info("Auction {} started with deadline: {} ms", auction.getAuctionId().value(), deadline.value());

        return auction.getAuctionId();
    }

    /**
     * This job closes the auction at the deadline and selects a winner if any bids were placed. It
     * also sends out associated events and commands.
     */
    private class CloseAuctionJob implements Runnable {
        private final Auction.AuctionId auctionId;

        public CloseAuctionJob(Auction.AuctionId auctionId) {
            this.auctionId = auctionId;
        }

        @Override
        public void run() {
            try {
                Auction auction = auctions.getAuctionById(auctionId);

                Optional<Bid> winningBid = auction.selectBid();

                // Close the auction
                auction.close();

                if (winningBid.isPresent()) {
                    Bid bid = winningBid.get();

                    LOGGER.info("Auction {} has a winner with bid: {}", auctionId.value(), bid.getAuctionId());

                    auctionWinnerFoundEventPort.publishAuctionWinnerFoundEvent(new AuctionWinnerFoundEvent(bid, auction));
                    jobDelegatedEventPort.publishJobDeligatedEvent(new JobDelegatedEvent(auction.getAuctionId(), bid.getWinCallbackUri().value()));

                } else {
                    LOGGER.info("Auction {} ended without bids", auctionId.value());

                    NoWinnerFoundEvent event = new NoWinnerFoundEvent(auction.getJob().getJobId());
                    noWinnerFoundEventPort.publishNoWinnerFoundEvent(event);
                }
            } catch (AuctionNotFoundError e) {
                LOGGER.error("Failed to close auction {}: {}", auctionId.value(), e.getMessage(), e);
            }
        }
    }
}
