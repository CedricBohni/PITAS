package ch.unisg.pitas.Worker;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class WorkerController {
    private static final Logger LOGGER = LogManager.getLogger(WorkerController.class);

    @Autowired
    private ThingsDescriptionService thingsDescriptionService;

    @PostMapping("/dojob/")
    public ResponseEntity<String> addNumbers(@RequestBody String payload) {
        LOGGER.info("Received work todo {}", payload);

        try {
            List<String> thingsDescriptionURIs = thingsDescriptionService.retrieveThingsDescriptionUrisViaSearchEngine();

            String availableBotTdUrl = thingsDescriptionService.registerToFirstAvailableRobot(thingsDescriptionURIs, "test@test.ch", "Anonymous");

            if (availableBotTdUrl == null) {
                availableBotTdUrl = thingsDescriptionService.registerToFirstRobot(thingsDescriptionURIs, "test@test.ch", "Anonymous");
            }

            String newTCP = thingsDescriptionService.doSomethingUsefully(availableBotTdUrl);

            HttpHeaders responseHeaders = new HttpHeaders();

            return new ResponseEntity<>(newTCP, responseHeaders, HttpStatus.OK);

        } catch (Exception e) {
            LOGGER.error("Error during work with robot: ", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
