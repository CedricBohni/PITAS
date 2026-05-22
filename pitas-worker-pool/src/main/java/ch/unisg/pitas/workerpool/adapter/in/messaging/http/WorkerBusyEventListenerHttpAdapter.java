package ch.unisg.pitas.workerpool.adapter.in.messaging.http;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonPatchRepresentation;
import ch.unisg.pitas.workerpool.application.port.in.WorkerBusyEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerBusyEventHandler;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Listener for worker started events. A worker started event corresponds to a JSON Patch that attempts
 * to change the worker's status to RUNNING.
 * <p>
 * See also {@link WorkerBusyEvent}, {@link Worker}, and {@link WorkerEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class WorkerBusyEventListenerHttpAdapter extends WorkerEventListener {

    private final WorkerBusyEventHandler workerBusyEventHandler;

    /**
     * Handles the worker started event.
     *
     * @param workerId the identifier of the worker for which an event was received
     * @return true if the worker started event was handled successfully, false otherwise
     */
    public boolean handleWorkerEvent(String workerId, JsonNode payload) throws WorkerNotFoundError {
        WorkerJsonPatchRepresentation representation = new WorkerJsonPatchRepresentation(payload);
        Optional<Worker.InputData> inputData = representation.extractFirstInputDataAddition();
        Optional<Worker.WorkerServiceOriginalURI> workerServiceOriginalURI = representation.extractFirstWorkerServiceOriginalURI();

        WorkerBusyEvent workerBusyEvent = new WorkerBusyEvent(new Worker.WorkerId(workerId), inputData.orElse(null), workerServiceOriginalURI.orElse(null));

        return workerBusyEventHandler.handleWorkerBusy(workerBusyEvent);
    }
}
