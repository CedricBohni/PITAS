package ch.unisg.pitas.workerpool.adapter.in.messaging.http;

import ch.unisg.pitas.workerpool.application.port.in.WorkerFreeEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerFreeEventHandler;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Listener for worker assigned events. A worker assigned event corresponds to a JSON Patch that attempts
 * to change the worker's status to ASSIGNED and may also add/replace a service provider (i.e., to what
 * group the worker was assigned). This implementation does not impose that a worker assigned event
 * includes the service provider (i.e., can be null).
 * <p>
 * See also {@link WorkerFreeEvent}, {@link Worker}, and {@link WorkerEventHttpDispatcher}.
 */
@Component
@RequiredArgsConstructor
public class WorkerFreeEventListenerHttpAdapter extends WorkerEventListener {

    private final WorkerFreeEventHandler workerFreeEventHandler;

    /**
     * Handles the worker assigned event.
     *
     * @param workerId the identifier of the worker for which an event was received
     * @return true if the worker assigned event was handled successfully, false otherwise
     */
    public boolean handleWorkerEvent(String workerId, JsonNode payload) throws WorkerNotFoundError {

        WorkerFreeEvent workerFreeEvent = new WorkerFreeEvent(new Worker.WorkerId(workerId));

        return workerFreeEventHandler.handleWorkerFree(workerFreeEvent);
    }
}
