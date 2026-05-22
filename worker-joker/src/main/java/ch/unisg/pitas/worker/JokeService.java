package ch.unisg.pitas.worker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class JokeService {

    private static final Logger logger = LogManager.getLogger(JokeService.class);

    public JokeService() {

    }

    public String getRandomJoke() {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.chucknorris.io/jokes/random"))
            .GET()
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(response.body());
                if (jsonNode.has("value")) {
                    String joke = jsonNode.get("value").asText();
                    logger.info("Here's a joke for you: {}", joke);
                    return joke;
                } else if (jsonNode.has("message")) {
                    String message = jsonNode.get("message").asText();
                    logger.error(message);
                    return "Failed: There is no Joke out there for you";
                } else {
                    logger.error("Unexpected response format.");
                    return "Failed: There is no Joke out there for you";
                }
            } else {
                logger.error("Error: Received status code {}", response.statusCode());
                return "Failed: There is no Joke out there for you";
            }

        } catch (IOException | InterruptedException e) {
            return "Failed: There is no Joke out there for you";
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException();
        }
    }

    /**
     * Available Categories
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
     */
    public String getRandomJokeWithCategory(String category) {
        HttpClient client = HttpClient.newHttpClient();

        String apiUrl = "https://api.chucknorris.io/jokes/random";
        if (!category.isEmpty()) {
            apiUrl += "?category=" + category;
        }

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(apiUrl))
            .GET()
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(response.body());

                if (jsonNode.has("value")) {
                    String joke = jsonNode.get("value").asText();
                    logger.info("Here's a joke for you:{}", joke);
                    return joke;
                } else if (jsonNode.has("message")) {
                    String message = jsonNode.get("message").asText();
                    logger.error("Error: {}", message);
                    return "Failed: There is no Joke out there for you";
                } else {
                    logger.error("Unexpected response format.");
                    return "Failed: There is no Joke out there for you";
                }
            } else {
                logger.error("Error: Received status code {}", response.statusCode());
                return "Failed: There is no Joke out there for you";
            }

        } catch (IOException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            return "Failed: There is no Joke out there for you";
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException();
        }
    }
}
