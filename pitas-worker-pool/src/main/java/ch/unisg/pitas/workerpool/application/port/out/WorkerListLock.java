package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.WorkerList;

public interface WorkerListLock {

    void lockWorkerList(WorkerList.WorkerListName workerListName);

    void releaseWorkerList(WorkerList.WorkerListName workerListName);

}
