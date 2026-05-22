package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;

public class JobExecutedEvent {

    public Scheduler.SchedulerJobLocation schedulerJobLocation;

    public Scheduler.SchedulerWorkerId schedulerWorkerId;

    public Scheduler.SchedulerOutputData schedulerOutputData;


    public JobExecutedEvent(Scheduler.SchedulerJobLocation schedulerJobLocation, Scheduler.SchedulerWorkerId schedulerWorkerId, Scheduler.SchedulerOutputData schedulerOutputData) {
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerWorkerId = schedulerWorkerId;
        this.schedulerOutputData = schedulerOutputData;
    }
}

