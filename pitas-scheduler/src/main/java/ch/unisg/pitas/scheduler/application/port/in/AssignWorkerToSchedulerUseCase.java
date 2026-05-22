package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;

public interface AssignWorkerToSchedulerUseCase {
    void assignWorker(SchedulerList schedulerList, AssignWorkerToSchedulerCommand query) throws SchedulerNotFoundError;
}
