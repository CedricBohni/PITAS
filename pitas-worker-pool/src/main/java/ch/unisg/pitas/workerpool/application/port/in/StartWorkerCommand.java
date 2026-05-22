package ch.unisg.pitas.workerpool.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.workerpool.domain.Worker;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
public class StartWorkerCommand extends SelfValidating<StartWorkerCommand> {

    @NotNull
    private final Worker.WorkerId WorkerId;

    private final Worker.InputData inputData;

    private final String schedulerId;


    public StartWorkerCommand(Worker.WorkerId WorkerId, Worker.InputData inputData, String schedulerId) {
        this.WorkerId = WorkerId;
        this.inputData = inputData;
        this.schedulerId = schedulerId;

        this.validateSelf();
    }
}
