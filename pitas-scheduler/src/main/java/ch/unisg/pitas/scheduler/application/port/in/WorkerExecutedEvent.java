package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerId;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerOutputData;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerWorkerId;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class WorkerExecutedEvent extends SelfValidating<WorkerExecutedEvent> {

    @NotNull
    private final SchedulerId schedulerId;

    @Getter
    private final SchedulerWorkerId schedulerWorkerId;

    @Getter
    private final SchedulerOutputData schedulerOutputData;

    public WorkerExecutedEvent(SchedulerId schedulerId, SchedulerWorkerId schedulerWorkerId, SchedulerOutputData schedulerOutputData) {
        this.schedulerId = schedulerId;
        this.schedulerWorkerId = schedulerWorkerId;
        this.schedulerOutputData = schedulerOutputData;

        this.validateSelf();
    }


}
