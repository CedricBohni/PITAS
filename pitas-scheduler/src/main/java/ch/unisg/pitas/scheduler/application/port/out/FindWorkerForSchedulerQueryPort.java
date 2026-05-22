package ch.unisg.pitas.scheduler.application.port.out;

public interface FindWorkerForSchedulerQueryPort {

    void publishFindWorkerForSchedulerQuery(FindWorkerForSchedulerQuery query);

}
