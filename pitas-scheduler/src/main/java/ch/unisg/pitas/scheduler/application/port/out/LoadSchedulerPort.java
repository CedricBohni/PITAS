package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;

public interface LoadSchedulerPort {

    Scheduler loadScheduler(Scheduler.SchedulerId schedulerId, SchedulerList.SchedulerListName schedulerListName) throws SchedulerNotFoundError;

}
