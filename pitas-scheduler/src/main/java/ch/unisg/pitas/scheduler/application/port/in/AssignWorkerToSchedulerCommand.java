package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerWorkerId;
import jakarta.validation.constraints.NotNull;
import lombok.Value;

@Value
public class AssignWorkerToSchedulerCommand extends SelfValidating<AssignWorkerToSchedulerCommand> {

    private final SchedulerWorkerId schedulerWorkerId;

    @NotNull
    private final Scheduler scheduler;

    public AssignWorkerToSchedulerCommand(Scheduler scheduler, SchedulerWorkerId schedulerWorkerId) {
        this.scheduler = scheduler;
        this.schedulerWorkerId = schedulerWorkerId;
        this.validateSelf();
    }
}
