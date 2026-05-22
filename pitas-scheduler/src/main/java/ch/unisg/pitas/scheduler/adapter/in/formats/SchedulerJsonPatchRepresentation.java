package ch.unisg.pitas.scheduler.adapter.in.formats;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * This class is used to process JSON Patch operations for scheduler: given a
 * <a href="http://jsonpatch.com/">JSON Patch</a> for updating the representational state of a scheduler,
 * this class provides methods for extracting various operations of interest for our domain (e.g.,
 * changing the status of a scheduler).
 */
public class SchedulerJsonPatchRepresentation {
    public static final String MEDIA_TYPE = "application/json-patch+json";

    private final JsonNode patch;

    /**
     * Constructs the JSON Patch representation.
     *
     * @param patch a JSON Patch as JsonNode
     */
    public SchedulerJsonPatchRepresentation(JsonNode patch) {
        this.patch = patch;
    }

    /**
     * Extracts the first scheduler status replaced in this patch.
     *
     * @return the first scheduler status changed in this patch or an empty {@link Optional} if none is
     * found
     */
    public Optional<Scheduler.Status> extractFirstSchedulerStatusChange() {
        Optional<JsonNode> status = extractFirst(node ->
            isPatchReplaceOperation(node) && hasPath(node, "/schedulerStatus")
        );

        if (status.isPresent()) {
            String schedulerStatus = status.get().get("value").asText();
            return Optional.of(Scheduler.Status.valueOf(schedulerStatus));
        }

        return Optional.empty();
    }

    /**
     * Extracts the first WorkerId addition in this patch.
     *
     * @return the workerID added in this patch or an empty {@link Optional} if none is found
     */
    public Optional<Scheduler.SchedulerWorkerId> extractFirstWorkerIdChange() {
        Optional<JsonNode> workerId = extractFirst(node ->
            (isPatchReplaceOperation(node) || isPatchAddOperation(node))
                && hasPath(node, "/workerId")
        );

        return (workerId.isEmpty()) ? Optional.empty()
            : Optional.of(new Scheduler.SchedulerWorkerId(workerId.get().get("value").asText()));
    }

    /**
     * Extracts the first output data addition in this patch.
     *
     * @return the output data added in this patch or an empty {@link Optional} if none is found
     */
    public Optional<Scheduler.SchedulerOutputData> extractFirstOutputDataAddition() {
        Optional<JsonNode> output = extractFirst(node ->
            isPatchAddOperation(node) && hasPath(node, "/outputData")
        );

        return (output.isEmpty()) ? Optional.empty()
            : Optional.of(new Scheduler.SchedulerOutputData(output.get().get("value").asText()));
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
