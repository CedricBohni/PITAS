package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class WorkerFinishedEvent extends SelfValidating<WorkerFinishedEvent> {

    @NotNull
    private final Worker.WorkerId WorkerId;

    public WorkerFinishedEvent(Worker.WorkerId WorkerId) {
        this.WorkerId = WorkerId;

        this.validateSelf();
    }


}
