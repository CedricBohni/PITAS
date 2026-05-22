package ch.unisg.pitas.jobs.adapter.in.formats;

import ch.unisg.pitas.jobs.domain.Job;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * This class is used to process JSON Patch operations for jobs: given a
 * <a href="http://jsonpatch.com/">JSON Patch</a> for updating the representational state of a job,
 * this class provides methods for extracting various operations of interest for our domain (e.g.,
 * changing the status of a job).
 */
public class JobJsonPatchRepresentation {
    public static final String MEDIA_TYPE = "application/json-patch+json";

    private final JsonNode patch;

    /**
     * Constructs the JSON Patch representation.
     *
     * @param patch a JSON Patch as JsonNode
     */
    public JobJsonPatchRepresentation(JsonNode patch) {
        this.patch = patch;
    }

    /**
     * Extracts the first job status replaced in this patch.
     *
     * @return the first job status changed in this patch or an empty {@link Optional} if none is
     * found
     */
    public Optional<Job.Status> extractFirstJobStatusChange() {
        Optional<JsonNode> status = extractFirst(node ->
            isPatchReplaceOperation(node) && hasPath(node, "/jobStatus")
        );

        if (status.isPresent()) {
            String jobStatus = status.get().get("value").asText();
            return Optional.of(Job.Status.valueOf(jobStatus));
        }

        return Optional.empty();
    }

    /**
     * Extracts the first service provider added or replaced in this patch.
     *
     * @return the first service provider changed in this patch or an empty {@link Optional} if none
     * is found
     */
    public Optional<Job.ServiceProvider> extractFirstServiceProviderChange() {
        Optional<JsonNode> serviceProvider = extractFirst(node ->
            (isPatchReplaceOperation(node) || isPatchAddOperation(node))
                && hasPath(node, "/serviceProvider")
        );

        return (serviceProvider.isEmpty()) ? Optional.empty()
            : Optional.of(new Job.ServiceProvider(serviceProvider.get().get("value").asText()));
    }

    /**
     * Extracts the first output data addition in this patch.
     *
     * @return the output data added in this patch or an empty {@link Optional} if none is found
     */
    public Optional<Job.OutputData> extractFirstOutputDataAddition() {
        Optional<JsonNode> output = extractFirst(node ->
            isPatchAddOperation(node) && hasPath(node, "/outputData")
        );

        return (output.isEmpty()) ? Optional.empty()
            : Optional.of(new Job.OutputData(output.get().get("value").asText()));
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
