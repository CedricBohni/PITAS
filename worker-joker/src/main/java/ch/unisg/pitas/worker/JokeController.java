package ch.unisg.pitas.worker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JokeController {

    private static final Logger logger = LogManager.getLogger(JokeController.class);
    private JokeService jokeService;

    /**
     * Starts a worker function to generate a random Chuck Norris joke
     * <p>
     * Submit the category of the joke in the input data
     * <p>
     * Available categories are --> The best is dev
     * [
     * "animal",
     * "career",
     * "celebrity",
     * "dev",
     * "explicit",
     * "fashion",
     * "food",
     * "history",
     * "money",
     * "movie",
     * "music",
     * "political",
     * "religion",
     * "science",
     * "sport",
     * "travel"
     * ]
     * <p>
     * This method handles HTTP POST requests
     * The HTTP POST has:
     * the MEDIA_TYPE = "application/json"
     * the body structure:
     * {
     * "inputData": String,
     * }
     *
     * @param payload the input data
     * @return a {@link ResponseEntity<String>} containing the joke
     */
    @PostMapping("/dojob/")
    public ResponseEntity<String> getJoke(@RequestBody String payload) {
        try {

            logger.info("Received work to do: " + payload);
            jokeService = new JokeService();
            String joke = "";

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(payload);

            if (jsonNode.has("inputData")) {
                String inputData = jsonNode.get("inputData").asText();
                joke = jokeService.getRandomJokeWithCategory(inputData);
            } else {
                joke = jokeService.getRandomJoke();
            }

            HttpHeaders responseHeaders = new HttpHeaders();

            logger.info("Found a funny joke: {}", joke);


            return new ResponseEntity<>(joke, responseHeaders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error during Joke generation: ", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
