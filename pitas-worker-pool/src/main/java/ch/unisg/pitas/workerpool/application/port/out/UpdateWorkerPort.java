package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;

public interface UpdateWorkerPort {

    void updateWorker(Worker worker);

}
