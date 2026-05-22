package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class RetrieveWorkerByStatusAndTypeFromWorkerListQuery extends SelfValidating<RetrieveWorkerByStatusAndTypeFromWorkerListQuery> {

    @NotNull
    private final Worker.WorkerStatus workerStatus;

    @NotNull
    private final Worker.WorkerType workerType;

    public RetrieveWorkerByStatusAndTypeFromWorkerListQuery(Worker.WorkerStatus workerStatus, Worker.WorkerType workerType) {
        this.workerStatus = workerStatus;
        this.workerType = workerType;
        this.validateSelf();
    }
}
