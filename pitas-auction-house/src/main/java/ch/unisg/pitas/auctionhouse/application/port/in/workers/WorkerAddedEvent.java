package ch.unisg.pitas.auctionhouse.application.port.in.workers;

import ch.unisg.pitas.auctionhouse.domain.AuctionedJob;
import ch.unisg.pitas.auctionhouse.domain.WorkerRegistry.WorkerIdentifier;
import ch.unisg.pitas.common.SelfValidating;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Event that notifies the auction house that an worker has been added to this PITAS application.
 */
@Value
@EqualsAndHashCode(callSuper = false)
public class WorkerAddedEvent extends SelfValidating<WorkerAddedEvent> {

    @NotNull
    WorkerIdentifier workerId;

    @NotNull
    AuctionedJob.JobType jobType;

    /**
     * Constructs an worker added event.
     *
     * @param workerId the identifier of the worker that was added to this PITAS application
     */
    public WorkerAddedEvent(WorkerIdentifier workerId, AuctionedJob.JobType jobType) {
        this.workerId = workerId;
        this.jobType = jobType;

        this.validateSelf();
    }
}
