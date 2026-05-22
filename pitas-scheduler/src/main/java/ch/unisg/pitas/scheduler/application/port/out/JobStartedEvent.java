package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;

public class JobStartedEvent {

    public Scheduler.SchedulerJobLocation schedulerJobLocation;

    public Scheduler.SchedulerWorkerId schedulerWorkerId;


    public JobStartedEvent(Scheduler.SchedulerJobLocation schedulerJobLocation, Scheduler.SchedulerWorkerId schedulerWorkerId) {
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerWorkerId = schedulerWorkerId;
    }
}

