package ch.unisg.pitas.jobs.adapter.in.formats;

import ch.unisg.pitas.jobs.domain.Job;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

/**
 * This class is used to expose and consume representations of jobs through the HTTP interface. The
 * representations conform to the custom JSON-based media type "application/job+json". The media type
 * is just an identifier and can be registered with
 * <a href="https://www.iana.org/assignments/media-types/">IANA</a> to promote interoperability.
 */
final public class JobJsonRepresentation {
    // The media type used for this job representation format
    public static final String MEDIA_TYPE = "application/job+json";

    // A job identifier specific to our implementation (e.g., a UUID). This identifier is then used
    // to generate the job's URI. URIs are standard uniform identifiers and use a universal syntax
    // that can be referenced (and dereferenced) independent of context. In our uniform HTTP API,
    // we identify jobs via URIs and not implementation-specific identifiers.
    @Getter
    @Setter
    private String jobId;

    // A string that represents the job's name
    @Getter
    private final String jobName;

    // A string that identifies the job's type. This string could also be a URI (e.g., defined in some
    // Web ontology, as we shall see later in the course), but it's not constrained to be a URI.
    // The job's type can be used to assign executors to jobs, to decide what jobs to bid for, etc.
    @Getter
    private final String jobType;

    // A string that identifies the job's credits. This string could also be a URI (e.g., defined in some
    // Web ontology, as we shall see later in the course), but it's not constrained to be a URI.
    // The job's credits can be used to set the maximum for a biding executors to jobs externally.
    @Getter
    private final Integer jobCredit;

    // The job's status: OPEN, ASSIGNED, RUNNING, or EXECUTED (see Job.Status)
    @Getter
    @Setter
    private String jobStatus;

    // If this job is a delegated job (i.e., a shadow of another job), this URI points to the
    // original job. Because URIs are standard and uniform, we can just dereference this URI to
    // retrieve a representation of the original job.
    @Getter
    @Setter
    private String originalJobUri;

    // The service provider who executes this job. The service provider is a any string that identifies
    // a TAPAS group (e.g., tapas-group1). This identifier could also be a URI (if we have a good reason
    // for it), but it's not constrained to be a URI.
    @Getter
    @Setter
    private String serviceProvider;

    // A string that provides domain-specific input data for this job. In the context of this project,
    // we can parse and interpret the input data based on the job's type.
    @Getter
    @Setter
    private String inputData;

    // A string that provides domain-specific output data for this job. In the context of this project,
    // we can parse and interpret the output data based on the job's type.
    @Getter
    @Setter
    private String outputData;

    /**
     * Instantiate a job representation with a job name and type.
     *
     * @param jobName string that represents the job's name
     * @param jobType string that represents the job's type
     */
    public JobJsonRepresentation(String jobName, String jobType, Integer jobCredit) {
        this.jobName = jobName;
        this.jobType = jobType;
        this.jobCredit = jobCredit;

        this.jobStatus = null;
        this.inputData = null;
        this.outputData = null;
    }

    /**
     * Instantiate a job representation from a domain concept.
     *
     * @param job the job
     */
    public JobJsonRepresentation(Job job) {
        this(job.getJobName().getValue(), job.getJobType().getValue(), job.getJobCredit().getValue());

        this.jobId = job.getJobId().value();
        this.jobStatus = job.getJobStatus().getValue().name();

        this.originalJobUri = (job.getOriginalJobUri() == null || job.getOriginalJobUri().getValue().isEmpty())
            ? null : job.getOriginalJobUri().getValue();

        this.serviceProvider = (job.getServiceProvider() == null || job.getServiceProvider().getValue().isEmpty())
            ? null : job.getServiceProvider().getValue();

        this.inputData = (job.getInputData() == null || job.getInputData().getValue().isEmpty())
            ? null : job.getInputData().getValue();

        this.outputData = (job.getOutputData() == null || job.getOutputData().getValue().isEmpty())
            ? null : job.getOutputData().getValue();
    }

    /**
     * Convenience method used to serialize a job provided as a domain concept in the format exposed
     * through the uniform HTTP API.
     *
     * @param job the job as defined in the domain
     * @return a string serialization using the JSON-based representation format defined for jobs
     * @throws JsonProcessingException if a runtime exception occurs during object serialization
     */
    public static String serialize(Job job) throws JsonProcessingException {
        JobJsonRepresentation representation = new JobJsonRepresentation(job);

        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(representation);
    }

    /**
     * Convenience method used to deserialize a representation in the format exposed through the
     * uniform HTTP API into a job provided as a domain concept.
     *
     * @param jobString a string that encode the representation of the job
     * @return the job as defined in the domain
     * @throws JsonProcessingException if a runtime exception occurs during object serialization
     */
    public static Job deserialize(String jobString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(jobString);

        JobJsonRepresentation representation = mapper.treeToValue(data, JobJsonRepresentation.class);

        return new Job(new Job.JobId(representation.getJobId()),
            new Job.JobName(representation.getJobName()),
            new Job.OriginalJobUri(representation.getOriginalJobUri()),
            new Job.JobType(representation.getJobType()),
            new Job.JobCredit(representation.getJobCredit()),
            new Job.InputData(representation.getInputData()),
            new Job.OutputData(representation.getOutputData()),
            new Job.JobStatus(Job.Status.valueOf(representation.getJobStatus())),
            new Job.ServiceProvider(representation.getServiceProvider())
        );
    }
}
