package ch.unisg.pitas.auctionhouse.adapter.in.web;

import ch.unisg.pitas.auctionhouse.application.port.in.credits.RetrieveCreditsQuery;
import ch.unisg.pitas.auctionhouse.application.port.in.credits.RetrieveCreditsUseCase;
import ch.unisg.pitas.common.ConfigProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RetrieveCreditsWebController {

    private static final Logger LOGGER = LogManager.getLogger(RetrieveCreditsWebController.class);

    private final RetrieveCreditsUseCase retrieveCreditsUseCase;
    private final ConfigProperties config;

    private final ObjectMapper mapper = new ObjectMapper();

    @GetMapping(path = "/credits")
    public ResponseEntity<String> retrieveAuction() {
        LOGGER.info("Received request to retrieve auction house credits.");

        try {

            int credits = retrieveCreditsUseCase.retrieveCredits(new RetrieveCreditsQuery());

            ObjectNode responseJson = mapper.createObjectNode();
            responseJson.put("auctionhouse", config.getGroupName());
            responseJson.put("credits", credits);

            String jsonResponse = mapper.writeValueAsString(responseJson);

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, "application/credits+json");

            LOGGER.info("Successfully retrieved credits for auction house '{}': {}", config.getGroupName(), credits);
            return new ResponseEntity<>(jsonResponse, responseHeaders, HttpStatus.OK);

        } catch (Exception e) {
            LOGGER.error("Failed to retrieve credits: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"Unexpected error occurred: " + e.getMessage() + "\"}");
        }
    }
}
