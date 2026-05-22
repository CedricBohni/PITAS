package ch.unisg.app;

import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.HystrixCommandGroupKey;
import com.netflix.hystrix.HystrixCommandProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.ConstraintViolationException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

//Used to interact as a client with the Pitas-Jobs Service (running locally) to add a new service.

@RestController
public class NewJobController {

    //Used to receive a job as JSON via HTTP Post and call the PITAS Jobs service to add this job via HTTP Post in the standard way.
    @PostMapping(path = "/appjobs/", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> addNewJob(@RequestBody String payload) {

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .setHeader("Content-Type", "application/job+json")
                    .uri(URI.create("http://localhost:8081/jobs/"))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                org.springframework.http.HttpHeaders responseHeaders = new org.springframework.http.HttpHeaders();
                HttpHeaders headers = response.headers();
                List<String> locations = headers.allValues("Location");
                responseHeaders.add(org.springframework.http.HttpHeaders.LOCATION, locations.get(0));
                return new ResponseEntity<Void>(responseHeaders,HttpStatus.CREATED);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ConstraintViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return new ResponseEntity<Void>(HttpStatus.BAD_REQUEST);
    }

    //Used to receive a job as JSON via HTTP POST and call the TapasJobs service to add this job via HTTP POST
    //wrapping the POST in a Hystrix command which fails after a timeout of 1 second. You can test this e.g. by enabling
    //the latency assault in TapasJobs via Chaos Monkey and then using this method to add a new job.
    @PostMapping(path = "/appjobsbreak/", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> addNewJobCircuitBreaker(@RequestBody String payload) {

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .setHeader("Content-Type", "application/job+json")
                    .uri(URI.create("http://localhost:8081/jobs/"))
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = addJobRequest(request);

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

    public HttpResponse addJobRequest(HttpRequest req) {

        HystrixCommand.Setter config = HystrixCommand
                .Setter
                .withGroupKey(HystrixCommandGroupKey.Factory.asKey("addjob"));
        HystrixCommandProperties.Setter commandProperties = HystrixCommandProperties.Setter();
        commandProperties.withExecutionTimeoutInMilliseconds(1_000);
        config.andCommandPropertiesDefaults(commandProperties);

        HttpResponse resp = new HystrixCommand<HttpResponse>(HystrixCommandGroupKey.Factory.asKey("addjob")) {
            protected HttpResponse<String> run() throws Exception {
                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> response = client.send(req, HttpResponse.BodyHandlers.ofString());
                return response;
            }
        }.execute();
        return resp;
    }

}
