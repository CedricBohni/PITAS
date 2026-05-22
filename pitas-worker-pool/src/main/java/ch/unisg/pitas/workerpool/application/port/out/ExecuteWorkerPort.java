package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;

public interface ExecuteWorkerPort {

    void executeWorker(WorkerList workerList, Worker worker, String schedulerId);

}
