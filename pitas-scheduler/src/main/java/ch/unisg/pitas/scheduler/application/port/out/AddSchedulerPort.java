package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.domain.Scheduler;

public interface AddSchedulerPort {

    void addScheduler(Scheduler scheduler);

}
