package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class RetrieveWorkerFromWorkerListQuery extends SelfValidating<RetrieveWorkerFromWorkerListQuery> {

    @NotNull
    private final Worker.WorkerId workerId;

    public RetrieveWorkerFromWorkerListQuery(Worker.WorkerId workerId) {
        this.workerId = workerId;
        this.validateSelf();
    }
}
