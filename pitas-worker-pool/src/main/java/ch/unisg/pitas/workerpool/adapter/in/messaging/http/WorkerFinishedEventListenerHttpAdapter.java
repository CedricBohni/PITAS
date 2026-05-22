package ch.unisg.pitas.workerpool.adapter.in.messaging.http;

import ch.unisg.pitas.workerpool.application.port.in.WorkerFinishedEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerFinishedEventHandler;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Listener for worker executed events. A worker executed event corresponds to a JSON Patch that attempts
 * to change the worker's status to EXECUTED, and may also add an
 * output result.
 * <p>
 * See also {@link WorkerFinishedEvent}, {@link Worker}, and {@link WorkerEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class WorkerFinishedEventListenerHttpAdapter extends WorkerEventListener {

    private final WorkerFinishedEventHandler workerFinishedEventHandler;

    /**
     * Handles the worker executed event.
     *
     * @param workerId the identifier of the worker for which an event was received
     * @return true if the worker executed event was handled successfully, false otherwise
     */
    public boolean handleWorkerEvent(String workerId, JsonNode payload) throws WorkerNotFoundError {

        WorkerFinishedEvent workerFinishedEvent = new WorkerFinishedEvent(new Worker.WorkerId(workerId));

        return workerFinishedEventHandler.handleWorkerFinished(workerFinishedEvent);
    }
}
