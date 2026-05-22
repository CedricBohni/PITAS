package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import lombok.Getter;

@Getter
public class StartAuctionEvent {

    public Scheduler.SchedulerJobLocation schedulerJobLocation;

    public Scheduler.SchedulerType schedulerType;


    public StartAuctionEvent(Scheduler.SchedulerJobLocation schedulerJobLocation, Scheduler.SchedulerType schedulerType) {
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerType = schedulerType;
    }
}

