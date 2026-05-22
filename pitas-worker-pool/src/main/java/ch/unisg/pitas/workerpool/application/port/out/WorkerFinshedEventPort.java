package ch.unisg.pitas.workerpool.application.port.out;

public interface WorkerFinshedEventPort {

    void workerFinished(WorkerFinishedEvent event);

}
