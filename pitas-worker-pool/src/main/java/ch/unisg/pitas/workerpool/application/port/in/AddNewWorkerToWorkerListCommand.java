package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = false)
@Value
public class AddNewWorkerToWorkerListCommand extends SelfValidating<AddNewWorkerToWorkerListCommand> {

    @NotNull
    private final Worker.WorkerName workerName;

    @NotNull
    private final Worker.WorkerType workerType;

    @NotNull
    private final Worker.WorkerServiceOriginalURI workerServiceOriginalURI;

    public AddNewWorkerToWorkerListCommand(Worker.WorkerName workerName,
                                           Worker.WorkerType workerType, Worker.WorkerServiceOriginalURI workerServiceOriginalURI) {
        this.workerName = workerName;
        this.workerType = workerType;
        this.workerServiceOriginalURI = workerServiceOriginalURI;

        this.validateSelf();
    }
}
