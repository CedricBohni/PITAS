package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;

public class WorkerStartedEvent {

    public Worker.WorkerId workerId;
    public String schedulerId;

    public WorkerStartedEvent(Worker.WorkerId workerId, String schedulerId) {
        this.workerId = workerId;
        this.schedulerId = schedulerId;
    }

}
