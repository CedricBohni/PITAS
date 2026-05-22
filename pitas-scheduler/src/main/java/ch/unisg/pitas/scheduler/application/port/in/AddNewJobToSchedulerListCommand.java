package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class AddNewJobToSchedulerListCommand extends SelfValidating<AddNewJobToSchedulerListCommand> {

    @NotNull
    private final Scheduler.SchedulerJobLocation schedulerJobLocation;

    @NotNull
    private final Scheduler.SchedulerType schedulerType;

    @Getter
    private final Scheduler.SchedulerInputData schedulerInputData;

    @Getter
    private final Scheduler.Callback callback;

    public AddNewJobToSchedulerListCommand(Scheduler.SchedulerJobLocation schedulerJobLocation, Scheduler.SchedulerType schedulerType, Scheduler.SchedulerInputData schedulerInputData, Scheduler.Callback callback) {
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerType = schedulerType;
        this.schedulerInputData = schedulerInputData;
        this.callback = callback;

        this.validateSelf();
    }
}
