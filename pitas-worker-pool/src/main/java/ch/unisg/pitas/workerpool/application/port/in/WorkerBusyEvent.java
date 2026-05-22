package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class WorkerBusyEvent extends SelfValidating<WorkerBusyEvent> {

    @NotNull
    private final Worker.WorkerId WorkerId;

    private final Worker.InputData inputData;

    private final Worker.WorkerServiceOriginalURI originalURI;

    public WorkerBusyEvent(Worker.WorkerId WorkerId, Worker.InputData inputData, Worker.WorkerServiceOriginalURI originalURI) {
        this.WorkerId = WorkerId;
        this.inputData = inputData;
        this.originalURI = originalURI;

        this.validateSelf();
    }
}
