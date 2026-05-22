package ch.unisg.pitas.auctionhouse.application.port.in.workers;

import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry.WorkerIdentifier;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Event that notifies the auction house that an worker has been removed from this PITAS application.
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class WorkerRemovedEvent extends SelfValidating<WorkerRemovedEvent> {

    @NotNull
    WorkerIdentifier workerId;

    /**
     * Constructs an worker removed event.
     *
     * @param workerId the identifier of the worker that was removed from this PITAS application
     */
    public WorkerRemovedEvent(WorkerIdentifier workerId) {
        this.workerId = workerId;
        this.validateSelf();
    }
}
