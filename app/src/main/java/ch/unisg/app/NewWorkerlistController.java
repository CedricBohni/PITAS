package ch.unisg.app;

import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandProperties;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

//Used to interact as a client with the Pitas-Jobs Service (running locally) to add a new service.

@RestController
public class NewWorkerlistController {


    @PostMapping(path = "/addworkerbreak/", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> addNewWorkerCircuitBreaker(@RequestBody String payload) {

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .setHeader("Content-Type", "application/worker+json")
                    //.uri(URI.create("http://pitas-worker-pool:8082/workers/"))
                    .uri(URI.create("http://127.0.0.1:8082/workers/"))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = addWorkerRequest(request);

            if (response.statusCode() == 201) {
                org.springframework.http.HttpHeaders responseHeaders = new org.springframework.http.HttpHeaders();
                HttpHeaders headers = response.headers();
                List<String> locations = headers.allValues("Location");
                responseHeaders.add(org.springframework.http.HttpHeaders.LOCATION, locations.get(0));
                return new ResponseEntity<Void>(responseHeaders,HttpStatus.CREATED);
            }
        } catch (ConstraintViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return new ResponseEntity<Void>(HttpStatus.BAD_REQUEST);
    }

    public HttpResponse addWorkerRequest(HttpRequest req) {

        HystrixCommand.Setter config = HystrixCommand
                .Setter
                .withGroupKey(HystrixCommandGroupKey.Factory.asKey("addworker"));
        HystrixCommandProperties.Setter commandProperties = HystrixCommandProperties.Setter();
        commandProperties.withExecutionTimeoutInMilliseconds(1_000);
        config.andCommandPropertiesDefaults(commandProperties);

        HttpResponse resp = new HystrixCommand<HttpResponse>(HystrixCommandGroupKey.Factory.asKey("addworker")) {
            protected HttpResponse<String> run() throws Exception {
                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> response = client.send(req, HttpResponse.BodyHandlers.ofString());
                return response;
            }
        }.execute();
        return resp;
    }

}
