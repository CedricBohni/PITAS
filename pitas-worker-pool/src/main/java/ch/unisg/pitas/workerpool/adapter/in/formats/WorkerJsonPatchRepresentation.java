package ch.unisg.pitas.workerpool.adapter.in.formats;

import ch.unisg.pitas.workerpool.domain.Worker;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * This class is used to process JSON Patch operations for workers: given a
 * <a href="http://jsonpatch.com/">JSON Patch</a> for updating the representational state of a worker,
 * this class provides methods for extracting various operations of interest for our domain (e.g.,
 * changing the status of a worker).
 */
public class WorkerJsonPatchRepresentation {
    public static final String MEDIA_TYPE = "application/json-patch+json";

    private final JsonNode patch;

    /**
     * Constructs the JSON Patch representation.
     *
     * @param patch a JSON Patch as JsonNode
     */
    public WorkerJsonPatchRepresentation(JsonNode patch) {
        this.patch = patch;
    }

    /**
     * Extracts the first worker status replaced in this patch.
     *
     * @return the first worker status changed in this patch or an empty {@link Optional} if none is
     * found
     */
    public Optional<Worker.Status> extractFirstWorkerStatusChange() {
        Optional<JsonNode> status = extractFirst(node ->
            isPatchReplaceOperation(node) && hasPath(node, "/workerStatus")
        );

        if (status.isPresent()) {
            String workerStatus = status.get().get("value").asText();
            return Optional.of(Worker.Status.valueOf(workerStatus));
        }

        return Optional.empty();
    }

    public Optional<Worker.InputData> extractFirstInputDataAddition() {
        Optional<JsonNode> input = extractFirst(node ->
            isPatchReplaceOperation(node) && hasPath(node, "/inputData")
        );

        return (input.isEmpty()) ? Optional.empty()
            : Optional.of(new Worker.InputData(input.get().get("value").asText()));
    }

    public Optional<String> extractFirstSchedulerIdAddition() {
        Optional<JsonNode> schedulerId = extractFirst(node ->
            isPatchReplaceOperation(node) && hasPath(node, "/schedulerId")
        );

        return (schedulerId.isEmpty()) ? Optional.empty()
            : Optional.of(schedulerId.get().get("value").asText());
    }

    public Optional<Worker.WorkerServiceOriginalURI> extractFirstWorkerServiceOriginalURI() {
        Optional<JsonNode> workerServiceOrininalURI = extractFirst(node ->
            (isPatchReplaceOperation(node) || isPatchAddOperation(node))
                && hasPath(node, "/workerServiceOriginalURI")
        );

        return (workerServiceOrininalURI.isEmpty()) ? Optional.empty()
            : Optional.of(new Worker.WorkerServiceOriginalURI(workerServiceOrininalURI.get().get("value").asText()));
    }


    private Optional<JsonNode> extractFirst(Predicate<? super JsonNode> predicate) {
        Stream<JsonNode> stream = StreamSupport.stream(patch.spliterator(), false);
        return stream.filter(predicate).findFirst();
    }

    private boolean isPatchAddOperation(JsonNode node) {
        return isPatchOperationOfType(node, "add");
    }

    private boolean isPatchReplaceOperation(JsonNode node) {
        return isPatchOperationOfType(node, "replace");
    }

    private boolean isPatchOperationOfType(JsonNode node, String operation) {
        return node.isObject() && node.get("op") != null
            && node.get("op").asText().equalsIgnoreCase(operation);
    }

    private boolean hasPath(JsonNode node, String path) {
        return node.isObject() && node.get("path") != null
            && node.get("path").asText().equalsIgnoreCase(path);
    }
}
