package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;

public class WorkerFinishedEvent {

    public Worker.WorkerId workerId;
    public Worker.OutputData outputData;
    public String schedulerId;

    public WorkerFinishedEvent(Worker.WorkerId workerId, Worker.OutputData outputData, String schedulerId) {
        this.workerId = workerId;
        this.outputData = outputData;
        this.schedulerId = schedulerId;
    }

}
