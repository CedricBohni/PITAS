package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.common.SelfValidating;
import ch.unisg.pitas.scheduler.domain.Scheduler;

public class FindWorkerForSchedulerQuery extends SelfValidating<FindWorkerForSchedulerQuery> {

    public Scheduler scheduler;

    public FindWorkerForSchedulerQuery(Scheduler scheduler) {
        this.scheduler = scheduler;
        this.validateSelf();
    }
}
