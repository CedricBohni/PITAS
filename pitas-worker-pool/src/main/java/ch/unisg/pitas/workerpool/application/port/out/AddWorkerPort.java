package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;

public interface AddWorkerPort {

    void addWorker(Worker worker);

}
