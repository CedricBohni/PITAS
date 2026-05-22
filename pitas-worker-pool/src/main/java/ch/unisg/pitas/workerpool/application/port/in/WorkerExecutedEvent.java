package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class WorkerExecutedEvent extends SelfValidating<WorkerExecutedEvent> {

    @NotNull
    private final Worker.WorkerId WorkerId;

    private final Worker.OutputData outputData;

    private final Worker.WorkerServiceOriginalURI originalURI;

    private final String schedulerId;

    public WorkerExecutedEvent(Worker.WorkerId WorkerId, Worker.OutputData outputData, Worker.WorkerServiceOriginalURI originalURI, String schedulerId) {
        this.WorkerId = WorkerId;
        this.outputData = outputData;
        this.originalURI = originalURI;
        this.schedulerId = schedulerId;

        this.validateSelf();
    }
}
