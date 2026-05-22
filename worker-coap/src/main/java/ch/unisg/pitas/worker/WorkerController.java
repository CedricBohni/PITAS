package ch.unisg.pitas.worker;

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
    private WorkerService workerService;

    @PostMapping("/dojob/")
    public ResponseEntity<String> addNumbers(@RequestBody String payload) {
        LOGGER.info("Received work todo {}", payload);

        try {

            List<String> thingsDescriptionURIs = workerService.retrieveThingsDescriptionUrisViaSearchEngine();

            String temperature = workerService.receiveTemperatureViaThingsDescription(thingsDescriptionURIs);
            String humidity = workerService.receiveHumidityViaThingsDescription(thingsDescriptionURIs);

            // Used for assignment part 1 without thingsdescription
            //String resp = workerService.receiveHumidityWithCaliforniumLibrary("coap://130.82.171.10:5683/humidity");

            if (temperature != null && humidity != null) {
                HttpHeaders responseHeaders = new HttpHeaders();

                String response = "Humidity: " + humidity + "\nTemperature: " + temperature;
                return new ResponseEntity<>(response, responseHeaders, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            LOGGER.error("Error during work with coap worker: ", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

