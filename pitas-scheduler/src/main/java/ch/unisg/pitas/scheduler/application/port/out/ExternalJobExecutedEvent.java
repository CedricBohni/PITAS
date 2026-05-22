package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import lombok.Getter;

@Getter
public class ExternalJobExecutedEvent {

    private final Scheduler.SchedulerJobLocation schedulerJobLocation;

    private final Scheduler.SchedulerOutputData schedulerOutputData;

    private final Scheduler.Callback callback;

    public ExternalJobExecutedEvent(Scheduler.SchedulerJobLocation schedulerJobLocation, Scheduler.SchedulerOutputData schedulerOutputData, Scheduler.Callback callback) {
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerOutputData = schedulerOutputData;
        this.callback = callback;

    }
}
