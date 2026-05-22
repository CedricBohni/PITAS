package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;

public interface UpdateSchedulerPort {

    void updateScheduler(Scheduler scheduler);

}
