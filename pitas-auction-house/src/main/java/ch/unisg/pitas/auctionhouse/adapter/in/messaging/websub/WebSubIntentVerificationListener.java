package ch.unisg.pitas.auctionhouse.adapter.in.messaging.websub;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verifies the intent to subscribe/unsubscribe to a topic (cf. WebSub protocol).
 */
@RestController
@Profile({"directory-websub", "crawl-websub"})
public class WebSubIntentVerificationListener {

    private static final Logger LOGGER = LogManager.getLogger(WebSubIntentVerificationListener.class);

    @GetMapping(path = "/auctions/{hubId}/websubcallback/")
    public ResponseEntity<String> verifyWebSubIntent(
        @PathVariable("hubId") String hubId,
        @RequestParam(name = "hub.topic") String hubTopic,
        @RequestParam(name = "hub.mode") String hubMode,
        @RequestParam(name = "hub.challenge") String hubChallenge
    ) {

        LOGGER.info("Intent verification request received for hubId: {}, mode: {}, topic: {}, challenge: {}",
            hubId, hubMode, hubTopic, hubChallenge);

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add(HttpHeaders.CONTENT_TYPE, "text/plain");

        if (!"subscribe".equalsIgnoreCase(hubMode) && !"unsubscribe".equalsIgnoreCase(hubMode)) {
            LOGGER.warn("Unexpected hub.mode value received: {}", hubMode);
        }

        return new ResponseEntity<>(hubChallenge, responseHeaders, HttpStatus.OK);
    }
}
