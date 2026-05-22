package ch.unisg.pitas.jobs.adapter.in.web;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.application.port.in.*;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller that handles HTTP GET requests for retrieving jobs. This controller implements the
 * {@link RetrieveJobFromJobListUseCase} use case using the {@link RetrieveJobFromJobListQuery}
 * query.
 */
@RestController
@RequiredArgsConstructor
public class RetrieveJobFromJobListWebController {

    @Autowired
    private JobList jobList;

    private final RetrieveJobFromJobListUseCase retrieveJobFromJobListUseCase;

    private final RetrieveJobsByStatusUseCase retrieveJobsByStatusUseCase;

    private final RetrieveJobServiceProviderUseCase retrieveJobServiceProviderUseCase;

    /**
     * Retrieves a representation of job. Returns HTTP 200 OK if the request is successful. The body of the request
     * contains a JSON-based representation with the "application/job+json" media type defined for this
     * project. This custom media type allows to capture the semantics of our JSON representations for
     * jobs.
     *
     * @param jobId the local identifier of the requested job (extracted from the job's URI)
     * @return a representation of the job if the job exists
     */
    @GetMapping(path = "/jobs/{jobId}")
    public ResponseEntity<String> retrieveJobFromJobList(@PathVariable("jobId") String jobId) {
        RetrieveJobFromJobListQuery query = new RetrieveJobFromJobListQuery(new Job.JobId(jobId));
        try {
            Job retrievedJob = retrieveJobFromJobListUseCase.retrieveJobFromJobList(jobList, query);
            String jobRepresentation = JobJsonRepresentation.serialize(retrievedJob);

            // Add the content type as a response header
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, JobJsonRepresentation.MEDIA_TYPE);

            return new ResponseEntity<>(jobRepresentation, responseHeaders, HttpStatus.OK);
        } catch (JobNotFoundError te) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (JsonProcessingException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    /**
     * Gets all Jobs of the given Status
     * Query is requested as follows: baseUri/jobsby/?status=OPEN
     *
     * @param status that is looked for
     * @return a Collection of Jobs with the requested status
     */
    @GetMapping(path = "/jobsby/")
    public ResponseEntity<String> retrieveJobsbyStatus(@RequestParam String status) {
        RetrieveJobsByStatusQuery query = new RetrieveJobsByStatusQuery(new Job.JobStatus(Job.Status.valueOf(status)));

        List<Job> retrievedJobs = retrieveJobsByStatusUseCase.retrieveJobByStatus(jobList, query);

        String jsonArrayRepresentation = retrievedJobs.stream()
            .map(job -> {
                try {
                    return JobJsonRepresentation.serialize(job);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Serialization for job failed: " + job, e);
                }
            })
            .collect(Collectors.joining(",", "[", "]"));

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add(HttpHeaders.CONTENT_TYPE, "application/jobs+json");

        return new ResponseEntity<>(jsonArrayRepresentation, responseHeaders, HttpStatus.OK);
    }

    /**
     * Gets all Jobs
     *
     * @return a Collection of Jobs with the requested status
     */
    @GetMapping(path = "/jobs")
    public ResponseEntity<String> retrieveJobs() {
        RetrieveJobsByStatusQuery query = new RetrieveJobsByStatusQuery(null);

        List<Job> retrievedJobs = retrieveJobsByStatusUseCase.retrieveJobByStatus(jobList, query);

        String jsonArrayRepresentation = retrievedJobs.stream()
            .map(job -> {
                try {
                    return JobJsonRepresentation.serialize(job);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Serialization for job failed: " + job, e);
                }
            })
            .collect(Collectors.joining(",", "[", "]"));

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add(HttpHeaders.CONTENT_TYPE, "application/jobs+json");

        return new ResponseEntity<>(jsonArrayRepresentation, responseHeaders, HttpStatus.OK);
    }

    /**
     * Retrieves the Service Provider of the Job with the given JobId
     *
     * @param jobId of the job
     * @return the jobId and the serviceProvider of the job.
     * The Service Provider is empty if its null.
     */
    @GetMapping(path = "/jobserviceproviderbyId/{jobId}")
    public ResponseEntity<String> retrieveJobAssignment(@PathVariable("jobId") String jobId) {

        RetrieveJobServiceProviderQuery query = new RetrieveJobServiceProviderQuery(new Job.JobId(jobId));
        try {
            Job.ServiceProvider retrievedServiceProvider = retrieveJobServiceProviderUseCase.retrieveJobServiceProvider(jobList, query);

            String responseBody = String.format("{\"jobId\":\"%s\", \"serviceProvider\":\"%s\"}",
                jobId,
                retrievedServiceProvider.getValue());

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.add(HttpHeaders.CONTENT_TYPE, "application/serviceprovider+json");

            return new ResponseEntity<>(responseBody, responseHeaders, HttpStatus.OK);
        } catch (JobNotFoundError e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

    }
}
