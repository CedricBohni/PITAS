package ch.unisg.pitas.workerpool.adapter.in.formats;

import ch.unisg.pitas.workerpool.domain.Worker;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;

/**
 * This class is used to expose and consume representations of workers through the HTTP interface. The
 * representations conform to the custom JSON-based media type "application/worker+json". The media type
 * is just an identifier and can be registered with
 * <a href="https://www.iana.org/assignments/media-types/">IANA</a> to promote interoperability.
 */
final public class WorkerJsonRepresentation {
    // The media type used for this worker representation format
    public static final String MEDIA_TYPE = "application/worker+json";

    // A worker identifier specific to our implementation (e.g., a UUID). This identifier is then used
    // to generate the worker's URI. URIs are standard uniform identifiers and use a universal syntax
    // that can be referenced (and dereferenced) independent of context. In our uniform HTTP API,
    // we identify workers via URIs and not implementation-specific identifiers.
    @Getter
    @Setter
    private String workerId;

    // A string that represents the worker's name
    @Getter
    private final String workerName;

    // A string that identifies the worker's type. This string could also be a URI (e.g., defined in some
    // Web ontology, as we shall see later in the course), but it's not constrained to be a URI.
    // The worker's type can be used to assign executors to workers, to decide what workers to bid for, etc.
    @Getter
    private final String workerType;

    // The worker's status: OPEN, ASSIGNED, RUNNING, or EXECUTED (see Worker.Status)
    @Getter
    @Setter
    private String workerStatus;

    // If this worker is a delegated worker (i.e., a shadow of another worker), this URI points to the
    // original worker. Because URIs are standard and uniform, we can just dereference this URI to
    // retrieve a representation of the original worker.
    @Getter
    @Setter
    private String originalWorkerUri;

    // The service provider who executes this worker. The service provider is a any string that identifies
    // a TAPAS group (e.g., tapas-group1). This identifier could also be a URI (if we have a good reason
    // for it), but it's not constrained to be a URI.
    @Getter
    @Setter
    private String workerServiceOriginalURI;

    // A string that provides domain-specific input data for this worker. In the context of this project,
    // we can parse and interpret the input data based on the worker's type.
    @Getter
    @Setter
    private String inputData;

    // A string that provides domain-specific output data for this worker. In the context of this project,
    // we can parse and interpret the output data based on the worker's type.
    @Getter
    @Setter
    private String outputData;

    /**
     * Instantiate a worker representation with a worker name and type.
     *
     * @param workerName string that represents the worker's name
     * @param workerType string that represents the worker's type
     */
    public WorkerJsonRepresentation(String workerName, String workerType) {
        this.workerName = workerName;
        this.workerType = workerType;


        this.inputData = null;
        this.outputData = null;
        this.workerStatus = null;
    }

    /**
     * Instantiate a worker representation from a domain concept.
     *
     * @param worker the worker
     */
    public WorkerJsonRepresentation(Worker worker) {
        this(worker.getWorkerName().getValue(), worker.getWorkerType().getValue());

        this.workerId = worker.getWorkerId().getValue();

        this.workerServiceOriginalURI = (worker.getWorkerServiceOriginalURI() == null || worker.getWorkerServiceOriginalURI().getValue().isEmpty())
            ? null : worker.getWorkerServiceOriginalURI().getValue();

        this.inputData = (worker.getInputData() == null || worker.getInputData().getValue().isEmpty())
            ? null : worker.getInputData().getValue();

        this.outputData = (worker.getOutputData() == null || worker.getOutputData().getValue().isEmpty())
            ? null : worker.getOutputData().getValue();

        this.workerStatus = worker.getWorkerStatus().getValue().name();
    }

    /**
     * Convenience method used to serialize a worker provided as a domain concept in the format exposed
     * through the uniform HTTP API.
     *
     * @param worker the worker as defined in the domain
     * @return a string serialization using the JSON-based representation format defined for workers
     * @throws JsonProcessingException if a runtime exception occurs during object serialization
     */
    public static String serialize(Worker worker) throws JsonProcessingException {
        WorkerJsonRepresentation representation = new WorkerJsonRepresentation(worker);

        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        return mapper.writeValueAsString(representation);
    }

    /**
     * Convenience method used to deserialize a representation in the format exposed through the
     * uniform HTTP API into a worker provided as a domain concept.
     *
     * @param workerString a string that encode the representation of the worker
     * @return the worker as defined in the domain
     * @throws JsonProcessingException if a runtime exception occurs during object serialization
     */
    public static Worker deserialize(String workerString) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode data = mapper.readTree(workerString);

        WorkerJsonRepresentation representation = mapper.treeToValue(data, WorkerJsonRepresentation.class);

        return new Worker(new Worker.WorkerId(representation.getWorkerId()),
            new Worker.WorkerName(representation.getWorkerName()),
            new Worker.WorkerType(representation.getWorkerType()),
            new Worker.InputData(representation.getInputData()),
            new Worker.OutputData(representation.getOutputData()),
            new Worker.WorkerServiceOriginalURI(representation.getWorkerServiceOriginalURI()),
            new Worker.WorkerStatus(Worker.Status.valueOf(representation.getWorkerStatus()))

        );
    }
}
