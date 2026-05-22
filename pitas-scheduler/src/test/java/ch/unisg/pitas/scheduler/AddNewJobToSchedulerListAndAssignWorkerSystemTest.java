package ch.unisg.pitas.scheduler;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.common.format.JobJsonRepresentation;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AddNewJobToSchedulerListAndAssignWorkerSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private Environment environment;

    @MockBean
    private HttpClient httpClient;

    @Autowired
    private SchedulerList schedulerList;

    @BeforeEach
    public void setUp() throws IOException, InterruptedException {
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"workerId\":\"123\"}");
        when(httpClient.send(any(java.net.http.HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
    }

    @Test
    void addNewJobToSchedulerListAndAssignWorker() throws JSONException, IOException, InterruptedException, SchedulerNotFoundError {

        Scheduler.SchedulerJobLocation jobLocation = new Scheduler.SchedulerJobLocation("http://joblocationtest");
        Scheduler.SchedulerType jobType = new Scheduler.SchedulerType("jobtypetest");

        ResponseEntity response = whenAddNewJobToEmptyList(jobLocation, jobType);

        URI location = response.getHeaders().getLocation();

        then(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        then(response.getBody() == null);
        then(location.toString()).isNotEmpty();
        then(location.toString()).contains(environment.getProperty("baseuri"));
        then(schedulerList.getListOfScheduler().getValue()).hasSize(1);
    }

    private ResponseEntity whenAddNewJobToEmptyList(
        Scheduler.SchedulerJobLocation jobLocation,
        Scheduler.SchedulerType jobType) throws JSONException {

            schedulerList.getListOfScheduler().getValue().clear();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type", JobJsonRepresentation.MEDIA_TYPE);

            String jsonPayLoad = new JSONObject()
                .put("jobLocation", jobLocation.getValue() )
                .put("jobType", jobType.getValue())
                .put("joblist", "pitas-jobs-tutors-test")
                .toString();

            HttpEntity<String> request = new HttpEntity<>(jsonPayLoad,headers);

            return restTemplate.exchange(
                "/internal/job/",
                HttpMethod.POST,
                request,
                Object.class
            );

    }
}
