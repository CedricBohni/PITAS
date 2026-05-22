package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.CreditJsonRepresentation;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.UpdateCreditsCommand;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.WithdrawCreditsUseCase;
import ch.unisg.pitas.auctionhouse.application.service.NotEnoughBalanceError;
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

@RestController
@RequiredArgsConstructor
public class WithdrawCreditsWebController {

    private static final Logger LOGGER = LogManager.getLogger(WithdrawCreditsWebController.class);

    private final WithdrawCreditsUseCase withdrawCreditsUseCase;

    private final ConfigProperties config;

    @PostMapping(path = "/credits/", consumes = "application/withdraw+credits+json")
    public ResponseEntity<String> updateCredits(@RequestBody CreditJsonRepresentation payload) {
        LOGGER.info("Received request to withdraw credits with payload: {}", payload);

        try {
            if (payload.getCredits() <= 0) {
                LOGGER.error("Invalid payload received: {}. Must be greater than zero.", payload);
                throw new IllegalArgumentException("Payload must be greater than zero.");
            }

            UpdateCreditsCommand command = new UpdateCreditsCommand(payload.getCredits());
            withdrawCreditsUseCase.updateCredits(command);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.LOCATION, config.getAuctionHouseUri() + "/credits");

            LOGGER.info("Credits withdraw successfully, sending response.");
            return new ResponseEntity<>(responseHeaders, HttpStatus.CREATED);

        } catch (NotEnoughBalanceError e) {
            LOGGER.warn("Not enough balance to process credits withdraw: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
        } catch (Exception e) {
            LOGGER.error("Unexpected error occurred while processing credits withdraw", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
