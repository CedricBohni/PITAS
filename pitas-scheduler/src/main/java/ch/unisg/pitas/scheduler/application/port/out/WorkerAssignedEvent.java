package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;

public class WorkerAssignedEvent {

    public Scheduler.SchedulerId schedulerId;

    public Scheduler.SchedulerWorkerId schedulerWorkerId;

    public Scheduler.SchedulerInputData schedulerInputData;

    public WorkerAssignedEvent(Scheduler.SchedulerId schedulerId, Scheduler.SchedulerWorkerId schedulerWorkerId, Scheduler.SchedulerInputData schedulerInputData) {
        this.schedulerId = schedulerId;
        this.schedulerWorkerId = schedulerWorkerId;
        this.schedulerInputData = schedulerInputData;
    }
}
