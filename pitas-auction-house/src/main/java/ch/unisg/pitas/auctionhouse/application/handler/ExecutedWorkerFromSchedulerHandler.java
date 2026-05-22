package ch.unisg.pitas.auctionhouse.application.handler;

import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromSchedulerEvent;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.ExecutedWorkerFromSchedulerEventHandler;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.DepositCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.UpdateCreditsCommand;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedEvent;
import ch.unisg.pitas.auctionhouse.application.port.out.auctions.SchedulerOutputReceivedPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

@Transactional
@Component
@RequiredArgsConstructor
public class ExecutedWorkerFromSchedulerHandler implements ExecutedWorkerFromSchedulerEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(ExecutedWorkerFromSchedulerHandler.class);

    private final SchedulerOutputReceivedPort schedulerOutputReceivedPort;

    private final DepositCreditsUseCase depositCreditsUseCase;

    @Override
    public void handleExecutedJobEvent(ExecutedWorkerFromSchedulerEvent event) {
        LOGGER.info("Processing executed job. Auction ID: {}", event.getAuctionId().value());

        SchedulerOutputReceivedEvent schedulerOutputReceivedEvent = new SchedulerOutputReceivedEvent(event.getAuctionId(), event.getOutput(), event.getResultCallback());

        schedulerOutputReceivedPort.sendOutputData(schedulerOutputReceivedEvent);

        LOGGER.info("Output data for Auction ID: {} successfully sent to Auction House.", event.getAuctionId().value());

        depositCreditsUseCase.updateCredits(new UpdateCreditsCommand(50));
    }
}
