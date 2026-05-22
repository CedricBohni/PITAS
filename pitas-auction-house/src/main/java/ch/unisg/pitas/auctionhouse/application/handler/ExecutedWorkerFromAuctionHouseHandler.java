package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromAuctionHouseEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.UpdateCreditsCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.WithdrawCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionHouseOutputReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.AuctionHouseOutputReceivedPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Transactional
@Component
@RequiredArgsConstructor
public class ExecutedWorkerFromAuctionHouseHandler implements ExecutedWorkerFromAuctionHouseEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(ExecutedWorkerFromAuctionHouseHandler.class);

    private final AuctionHouseOutputReceivedPort externalJobExecutedPort;

    private final WithdrawCreditsUseCase withdrawCreditsUseCase;

    @Override
    public void handleExecutedJobEvent(ExecutedWorkerFromAuctionHouseEvent event) {

        LOGGER.info("Job execution completed by Auction House. Auction ID: {}, Output Data: {}", event.getAuctionId().value(), event.getOutput().value());

        AuctionHouseOutputReceivedEvent auctionHouseOutputReceivedEvent = new AuctionHouseOutputReceivedEvent(event.getAuctionId(), event.getOutput());

        externalJobExecutedPort.sendOutputData(auctionHouseOutputReceivedEvent);

        LOGGER.info("Output data for Auction ID: {} successfully sent to the Scheduler.", event.getAuctionId().value());

        withdrawCreditsUseCase.updateCredits(new UpdateCreditsCommand(50));
    }
}
