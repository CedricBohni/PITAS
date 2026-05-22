package ch.unisg.pitas.jobs;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.adapter.out.persistence.mongodb.JobRepository;
import ch.unisg.pitas.jobs.adapter.out.web.PublishNewJobAddedEventWebAdapter;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.net.URI;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.ArgumentMatchers.any;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SpringExtension.class)
public class AddNewJobToJobListSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private Environment environment;

    @Autowired
    private JobList jobList;

    @MockBean
    private PublishNewJobAddedEventWebAdapter publishNewJobAddedEventWebAdapter;

    @BeforeEach
    void setUp() {
        // Mock the external event publishing to always succeed
        Mockito.doNothing().when(publishNewJobAddedEventWebAdapter).publishNewJobAddedEvent(any(ch.unisg.pitas.jobs.application.port.out.NewJobAddedEvent.class));
    }

    @Test
    void addNewJobToJobList() throws JSONException {

        Job.JobName jobName = new Job.JobName("system-integration-test-job");
        Job.JobType jobType = new Job.JobType("system-integration-test-type");
        Job.JobCredit jobCredit = new Job.JobCredit(50);

        ResponseEntity<?> response = whenAddNewJobToEmptyList(jobName, jobType, jobCredit);

        URI location = response.getHeaders().getLocation();

        then(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        then(response.getBody() == null);
        then(location.toString()).isNotEmpty();
        then(location.toString()).contains(environment.getProperty("baseuri"));
        then(jobList.getListOfJobs().value()).hasSize(1);
    }

    private ResponseEntity<?> whenAddNewJobToEmptyList(
        Job.JobName jobName,
        Job.JobType jobType,
        Job.JobCredit jobCredit) throws JSONException {

        jobList.getListOfJobs().value().clear();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", JobJsonRepresentation.MEDIA_TYPE);

        String jsonPayLoad = new JSONObject()
            .put("jobName", jobName.getValue())
            .put("jobType", jobType.getValue())
            .put("jobCredit", jobCredit.getValue()).toString();

        HttpEntity<String> request = new HttpEntity<>(jsonPayLoad, headers);

        return restTemplate.exchange(
            "/jobs/",
            HttpMethod.POST,
            request,
            Object.class
        );
    }
}
