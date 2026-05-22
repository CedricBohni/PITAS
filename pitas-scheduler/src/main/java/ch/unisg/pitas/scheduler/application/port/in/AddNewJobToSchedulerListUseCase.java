package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;

public interface AddNewJobToSchedulerListUseCase {
    Scheduler.SchedulerId addNewJobToSchedulerList(SchedulerList schedulerList, AddNewJobToSchedulerListCommand command);
}
