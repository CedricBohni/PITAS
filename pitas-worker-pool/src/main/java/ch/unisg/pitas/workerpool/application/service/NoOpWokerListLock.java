package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.out.WorkerListLock;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import org.springframework.stereotype.Component;

@Component
public class NoOpWokerListLock implements WorkerListLock {

    @Override
    public void lockWorkerList(WorkerList.WorkerListName workerListName) {
        //do nothing
    }

    @Override
    public void releaseWorkerList(WorkerList.WorkerListName workerListName) {
        //do nothing
    }
}
