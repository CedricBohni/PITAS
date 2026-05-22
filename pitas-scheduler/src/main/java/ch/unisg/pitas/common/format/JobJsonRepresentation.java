package ch.unisg.pitas.common.format;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;


final public class JobJsonRepresentation {
    public static final String MEDIA_TYPE = "application/json";

    @Getter
    private final String jobId;

    @Getter
    private final String jobLocation;

    // A string that represents the job's name
    @Getter
    private final String jobName;

    @Getter
    private final String jobType;

    // An Integer that identifies the job's credits. This string could also be a URI (e.g., defined in some
    // Web ontology, as we shall see later in the course), but it's not constrained to be a URI.
    // The job's credits can be used to set the maximum for a biding executors to jobs externally.
    @Getter
    private final Integer jobCredit;

    @Getter
    @Setter
    private String jobStatus;

    // If this job is a delegated job (i.e., a shadow of another job), this URI points to the
    // original job. Because URIs are standard and uniform, we can just dereference this URI to
    // retrieve a representation of the original job.
    @Getter
    @Setter
    private String originalJobUri;

    @Getter
    @Setter
    private String serviceProvider;

    @Getter
    @Setter
    private String inputData;

    @Getter
    @Setter
    private String outputData;

    /**
     * Instantiate a job representation with a job name and type for the AddNewJobToSchedulerListWebController.
     *
     * @param jobLocation string that represents the job's name
     * @param jobType     string that represents the job's type
     */
  /*  public JobJsonRepresentation(String jobLocation, String jobType) {
        this.jobName = null;
        this.jobLocation = jobLocation;
        this.jobType = jobType;
        this.jobCredit = null;
        this.originalJobUri = null;
        this.serviceProvider = null;

        this.jobStatus = null;
        this.inputData = null;
        this.outputData = null;
    }*/
    public JobJsonRepresentation(
        @JsonProperty("jobLocation") String jobLocation,
        @JsonProperty("jobType") String jobType
    ) {
        this.jobLocation = jobLocation;
        this.jobType = jobType;

        this.jobId = null;
        this.jobName = null;
        this.jobCredit = null;
        this.originalJobUri = null;
        this.serviceProvider = null;
        this.jobStatus = null;
        this.inputData = null;
        this.outputData = null;
    }

    public JobJsonRepresentation(String jobLocation, String jobId, String jobName, String jobType, int jobCredit, String inputData) {
        this.jobLocation = jobLocation;
        this.jobName = jobName;
        this.jobType = jobType;
        this.jobCredit = jobCredit;
        this.inputData = inputData;
        this.jobId = jobId;
    }

    public static JobJsonRepresentation deserialize(String jobString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(jobString);

        return mapper.treeToValue(data, JobJsonRepresentation.class);
    }

}
