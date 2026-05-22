package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerId;
import ch.unisg.pitas.scheduler.domain.Scheduler.SchedulerWorkerId;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Value;

@Value
public class SchedulerUnassignedEvent extends SelfValidating<SchedulerUnassignedEvent> {

    @NotNull
    private final SchedulerId schedulerId;

    @Getter
    private final SchedulerWorkerId schedulerWorkerId;

    public SchedulerUnassignedEvent(SchedulerId schedulerId, SchedulerWorkerId schedulerWorkerId) {
        this.schedulerId = schedulerId;
        this.schedulerWorkerId = schedulerWorkerId;

        this.validateSelf();
    }


}
