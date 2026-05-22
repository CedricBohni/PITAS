package ch.unisg.pitas.worker;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class WorkerController {

    @Autowired
    private Worker worker;

    private static final Logger logger = LogManager.getLogger(WorkerController.class);


    /**
     * Starts a worker function to summarize two numbers
     * <p>
     * Submit two coma separated numbers
     * <p>
     * This method handles HTTP POST requests to summarize two given numbers
     * The HTTP POST has:
     * the MEDIA_TYPE = "application/json"
     * the body structure:
     * {
     * "inputData": String,
     * }
     *
     * @param payload the input data
     * @return a {@link ResponseEntity<Integer>} containing the result of the addition
     */
    @PostMapping("/dojob/")
    public ResponseEntity<Integer> addNumbers(@RequestBody String payload) {
        try {
            logger.info("Received work to do: {}", payload);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(payload);
            // Extract inputData which contains two numbers as a string, example: "5,3"
            if (jsonNode.has("inputData")) {
                String inputData = jsonNode.get("inputData").asText();

                String[] numbers = inputData.split(",");
                if (numbers.length != 2) {
                    logger.error("To much numbers submitted");
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid inputData format, expected two numbers separated by a comma.");
                }

                int a = Integer.parseInt(numbers[0].trim());
                int b = Integer.parseInt(numbers[1].trim());

                int result = worker.addNumbers(a, b);

                HttpHeaders responseHeaders = new HttpHeaders();
                return new ResponseEntity<>(result, responseHeaders, HttpStatus.OK);
            } else {
                logger.error("Missing inputData in the request.");
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing inputData in the request.");
            }
        } catch (NumberFormatException e) {
            logger.error("Invalid number format.", e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid number format.", e);
        } catch (ConstraintViolationException | JsonProcessingException e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }
}
