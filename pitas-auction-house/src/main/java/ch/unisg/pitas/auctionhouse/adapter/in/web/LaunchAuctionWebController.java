package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.LaunchAuctionJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.auctions.LaunchAuctionUseCase;
import ch.unisg.pitas.auctionhouse.application.service.NotEnoughBalanceError;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.common.ConfigProperties;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller that handles HTTP requests for launching auctions. This controller implements the
 * {@link LaunchAuctionUseCase} use case using the {@link LaunchAuctionCommand}.
 */
@RestController
@RequiredArgsConstructor
public class LaunchAuctionWebController {

    private static final Logger LOGGER = LogManager.getLogger(LaunchAuctionWebController.class);

    private final LaunchAuctionUseCase launchAuctionUseCase;
    private final ConfigProperties config;

    /**
     * Handles HTTP POST requests for launching auctions.
     *
     * @param payload a representation of the auction to be launched
     * @return HTTP response
     */
    @PostMapping(path = "/auctions/", consumes = LaunchAuctionJsonRepresentation.MEDIA_TYPE)
    public ResponseEntity<String> launchAuction(@RequestBody LaunchAuctionJsonRepresentation payload) {
        LaunchAuctionCommand command = getLaunchAuctionCommand(payload);

        try {
            Auction.AuctionId auctionId = launchAuctionUseCase.launchAuction(command);
            LOGGER.info("Successfully launched auction with ID: {}", auctionId.value());

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, config.getAuctionHouseUri() + "auctions/" + auctionId.value());

            return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);

        } catch (NotEnoughBalanceError e) {
            LOGGER.warn("Failed to launch auction due to insufficient balance for auction ID: {}", payload.getJobId());
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
        } catch (Exception e) {
            LOGGER.error("Unexpected error while launching auction for job ID: {}", payload.getJobId(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private static LaunchAuctionCommand getLaunchAuctionCommand(LaunchAuctionJsonRepresentation payload) {
        Auction.AuctionDeadline deadline = (payload.getDeadline() == null) ? null : new Auction.AuctionDeadline(payload.getDeadline());
        AuctionedJob.InputData inputData = (payload.getInputData() == null) ? null : new AuctionedJob.InputData(payload.getInputData());

        return new LaunchAuctionCommand(
            new AuctionedJob(
                new AuctionedJob.JobId(payload.getJobId()),
                new AuctionedJob.JobName(payload.getJobName()),
                new AuctionedJob.JobType(payload.getJobType()),
                new AuctionedJob.JobCredit(payload.getCredits()),
                inputData
            ),
            deadline
        );
    }
}
